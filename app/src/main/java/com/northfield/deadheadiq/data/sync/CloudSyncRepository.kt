package com.northfield.deadheadiq.data.sync

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.deadheadiq.BuildConfig
import com.northfield.deadheadiq.data.local.DeadheadDao
import com.northfield.deadheadiq.data.local.IftaFuelStopEntity
import com.northfield.deadheadiq.data.local.LoadQuoteEntity
import com.northfield.deadheadiq.data.local.TruckProfileEntity
import com.northfield.deadheadiq.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAuthState(
    val isFirebaseAvailable: Boolean = false,
    val isSignedIn: Boolean = false,
    val userEmail: String? = null,
    val userId: String? = null,
    val statusMessage: String? = null,
)

class CloudSyncRepository(
    private val context: Context,
    private val dao: DeadheadDao,
    private val preferencesRepository: UserPreferencesRepository,
) {
    private val _authState = MutableStateFlow(CloudAuthState())
    val authState: StateFlow<CloudAuthState> = _authState.asStateFlow()

    fun refreshAuthState() {
        val available = FirebaseApp.getApps(context).isNotEmpty()
        if (!available) {
            _authState.value = CloudAuthState(
                isFirebaseAvailable = false,
                statusMessage = "Offline mode active (Firebase sync activates when provisioned).",
            )
            return
        }
        val auth = tenantAuth()
        val user = auth?.currentUser
        _authState.value = CloudAuthState(
            isFirebaseAvailable = true,
            isSignedIn = user != null,
            userEmail = user?.email,
            userId = user?.uid,
        )
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<CloudAuthState> {
        val available = FirebaseApp.getApps(context).isNotEmpty()
        if (!available) {
            val state = CloudAuthState(
                isFirebaseAvailable = false,
                statusMessage = "Cloud sync requires Firebase configuration; local storage remains active.",
            )
            _authState.value = state
            return Result.failure(IllegalStateException(state.statusMessage))
        }

        val webClientIdRes = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        if (webClientIdRes == 0) {
            val msg = "Google OAuth Web Client ID not configured in google-services.json yet; local mode remains active."
            _authState.value = _authState.value.copy(statusMessage = msg)
            return Result.failure(IllegalStateException(msg))
        }

        return runCatching {
            val webClientId = context.getString(webClientIdRes)
            val credentialManager = CredentialManager.create(activityContext)
            val googleOption = GetGoogleIdOption.Builder()
                .setServerClientId(webClientId)
                .setFilterByAuthorizedAccounts(false)
                .setAutoSelectEnabled(false)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build()
            val result = credentialManager.getCredential(activityContext, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleToken = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleToken.idToken, null)
                val auth = requireNotNull(tenantAuth())
                auth.signInWithCredential(firebaseCred).await()
                val user = auth.currentUser
                val newState = CloudAuthState(
                    isFirebaseAvailable = true,
                    isSignedIn = user != null,
                    userEmail = user?.email,
                    userId = user?.uid,
                    statusMessage = "Signed in as ${user?.email ?: "driver"}.",
                )
                _authState.value = newState
                newState
            } else {
                error("Unexpected credential type returned by Credential Manager.")
            }
        }.onFailure { err ->
            _authState.value = _authState.value.copy(
                statusMessage = err.message ?: "Google Sign-In cancelled.",
            )
        }
    }

    suspend fun signOut() {
        tenantAuth()?.signOut()
        refreshAuthState()
    }

    suspend fun syncRecordsToFirestore(): Result<Int> = withContext(Dispatchers.IO) {
        val auth = tenantAuth()
        val user = auth?.currentUser
            ?: return@withContext Result.failure(IllegalStateException("Sign in to sync records across devices."))

        val db = namedFirestore()
            ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable in offline build."))

        runCatching {
            val quotes = dao.getAllLoadQuotes()
            val stops = dao.getAllFuelStops()
            val profiles = dao.getAllTruckProfiles()

            val userRoot = db.collection("users").document(user.uid).collection("records")

            quotes.forEach { quote ->
                userRoot.document("load_quotes").collection("items").document(quote.id)
                    .set(quote.toFirestoreMap()).await()
            }
            stops.forEach { stop ->
                userRoot.document("fuel_stops").collection("items").document(stop.id)
                    .set(stop.toFirestoreMap()).await()
            }
            profiles.forEach { profile ->
                userRoot.document("truck_profiles").collection("items").document(profile.id)
                    .set(profile.toFirestoreMap()).await()
            }

            val now = System.currentTimeMillis()
            preferencesRepository.setLastCloudSyncEpochMs(now)
            val totalSynced = quotes.size + stops.size + profiles.size
            _authState.value = _authState.value.copy(
                statusMessage = "Synced $totalSynced dispatch records to tenant cloud DB.",
            )
            totalSynced
        }
    }

    private fun tenantAuth(): FirebaseAuth? {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        return FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }

    private fun namedFirestore(): FirebaseFirestore? {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        return FirebaseFirestore.getInstance(
            FirebaseApp.getInstance(),
            BuildConfig.FIRESTORE_DATABASE_ID,
        )
    }

    private fun LoadQuoteEntity.toFirestoreMap(): Map<String, Any> = mapOf(
        "id" to id,
        "origin" to origin,
        "destination" to destination,
        "brokerName" to brokerName,
        "loadedMiles" to loadedMiles,
        "deadheadMiles" to deadheadMiles,
        "grossLinehaul" to grossLinehaul,
        "mpg" to mpg,
        "avgDieselPrice" to avgDieselPrice,
        "fixedDailyOverhead" to fixedDailyOverhead,
        "tripDays" to tripDays,
        "factoringPct" to factoringPct,
        "lumperAndTolls" to lumperAndTolls,
        "targetNetRpm" to targetNetRpm,
        "netProfit" to netProfit,
        "effectiveAllInRpm" to effectiveAllInRpm,
        "breakEvenCpm" to breakEvenCpm,
        "profitGrade" to profitGrade,
        "createdAtEpochMs" to createdAtEpochMs,
        "updatedAtEpochMs" to updatedAtEpochMs,
    )

    private fun IftaFuelStopEntity.toFirestoreMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "quarterId" to quarterId,
        "stateCode" to stateCode,
        "milesDriven" to milesDriven,
        "fuelGallonsPurchased" to fuelGallonsPurchased,
        "pricePerGallon" to pricePerGallon,
        "stationName" to stationName,
        "customTaxRatePerGallon" to customTaxRatePerGallon,
        "loggedAtEpochMs" to loggedAtEpochMs,
    )

    private fun TruckProfileEntity.toFirestoreMap(): Map<String, Any> = mapOf(
        "id" to id,
        "name" to name,
        "mpg" to mpg,
        "avgDieselPrice" to avgDieselPrice,
        "fixedDailyOverhead" to fixedDailyOverhead,
        "factoringPct" to factoringPct,
        "targetNetRpm" to targetNetRpm,
        "isDefault" to isDefault,
        "updatedAtEpochMs" to updatedAtEpochMs,
    )
}
