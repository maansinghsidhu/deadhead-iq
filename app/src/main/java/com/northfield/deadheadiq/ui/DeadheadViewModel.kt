package com.northfield.deadheadiq.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.deadheadiq.data.ai.RateConAiExtractor
import com.northfield.deadheadiq.data.billing.AppTier
import com.northfield.deadheadiq.data.billing.BillingProductOffer
import com.northfield.deadheadiq.data.billing.EntitlementRepository
import com.northfield.deadheadiq.data.billing.PlayBillingEntitlementRepository
import com.northfield.deadheadiq.data.export.DispatchExporter
import com.northfield.deadheadiq.data.local.DeadheadDatabase
import com.northfield.deadheadiq.data.local.IftaFuelStopEntity
import com.northfield.deadheadiq.data.local.LoadQuoteEntity
import com.northfield.deadheadiq.data.preferences.ThemeModePreference
import com.northfield.deadheadiq.data.preferences.UserPreferencesRepository
import com.northfield.deadheadiq.data.preferences.UserPreferencesSnapshot
import com.northfield.deadheadiq.data.sync.CloudAuthState
import com.northfield.deadheadiq.data.sync.CloudSyncRepository
import com.northfield.deadheadiq.domain.ExtractedDispatchDocument
import com.northfield.deadheadiq.domain.IftaQuarterSummary
import com.northfield.deadheadiq.domain.IftaStateTripEntry
import com.northfield.deadheadiq.domain.IftaTaxEngine
import com.northfield.deadheadiq.domain.LaneProfitSummary
import com.northfield.deadheadiq.domain.LoadCalculationResult
import com.northfield.deadheadiq.domain.RpmCalculator
import com.northfield.deadheadiq.domain.TruckCostProfile
import com.northfield.deadheadiq.ui.screens.DispatchFormState
import com.northfield.deadheadiq.widget.DeadheadWidgetUpdater
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

enum class DispatchTab(val route: String, val label: String) {
    DISPATCH("dispatch", "Dispatch"),
    IFTA("ifta", "IFTA"),
    LOADS("loads", "Loads"),
    SETTINGS("settings", "Truck & Pro"),
}

class DeadheadViewModel(application: Application) : AndroidViewModel(application) {
    private val db = DeadheadDatabase.getInstance(application)
    private val dao = db.deadheadDao()
    val preferencesRepository = UserPreferencesRepository(application)
    val entitlementRepository: EntitlementRepository = PlayBillingEntitlementRepository(
        application,
        preferencesRepository,
    )
    private val aiExtractor = RateConAiExtractor(application)
    private val exporter = DispatchExporter(application)
    private val cloudSyncRepository = CloudSyncRepository(application, dao, preferencesRepository)

    val preferences: StateFlow<UserPreferencesSnapshot> = preferencesRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferencesSnapshot())

    val tier: StateFlow<AppTier> = entitlementRepository.tier
    val billingOffers: StateFlow<List<BillingProductOffer>> = entitlementRepository.offers
    val isProPreviewEnabled: StateFlow<Boolean> = entitlementRepository.isProPreviewEnabled
    val billingStatusMessage: StateFlow<String?> = entitlementRepository.statusMessage
    val cloudAuthState: StateFlow<CloudAuthState> = cloudSyncRepository.authState

    val loadQuotes: StateFlow<List<LoadQuoteEntity>> = dao.observeLoadQuotes()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val allFuelStops: StateFlow<List<IftaFuelStopEntity>> = dao.observeAllFuelStops()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _selectedTab = MutableStateFlow(DispatchTab.DISPATCH)
    val selectedTab: StateFlow<DispatchTab> = _selectedTab.asStateFlow()

    private val _dispatchForm = MutableStateFlow(DispatchFormState())
    val dispatchForm: StateFlow<DispatchFormState> = _dispatchForm.asStateFlow()

    private val _showFuelDialog = MutableStateFlow(false)
    val showFuelDialog: StateFlow<Boolean> = _showFuelDialog.asStateFlow()

    private val _aiStatusMessage = MutableStateFlow<String?>(null)
    val aiStatusMessage: StateFlow<String?> = _aiStatusMessage.asStateFlow()

    private val _isAiExtracting = MutableStateFlow(false)
    val isAiExtracting: StateFlow<Boolean> = _isAiExtracting.asStateFlow()

    private val _lastExportFile = MutableStateFlow<File?>(null)
    val lastExportFile: StateFlow<File?> = _lastExportFile.asStateFlow()

    private val _exportStatusMessage = MutableStateFlow<String?>(null)
    val exportStatusMessage: StateFlow<String?> = _exportStatusMessage.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val calculationResult: StateFlow<LoadCalculationResult> = combine(_dispatchForm, preferences) { form, _ ->
        RpmCalculator.calculate(form.toInput())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, RpmCalculator.calculate(DispatchFormState().toInput()))

    val activeQuarterFuelStops: StateFlow<List<IftaFuelStopEntity>> = combine(allFuelStops, preferences) { stops, prefs ->
        stops.filter { it.quarterId == prefs.activeQuarterId }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val iftaSummary: StateFlow<IftaQuarterSummary> = combine(activeQuarterFuelStops, preferences) { stops, prefs ->
        IftaTaxEngine.calculateQuarterSummary(
            quarterId = prefs.activeQuarterId,
            mpg = prefs.defaultTruckProfile.mpg,
            trips = stops.map {
                IftaStateTripEntry(it.stateCode, it.milesDriven, it.fuelGallonsPurchased, it.customTaxRatePerGallon)
            },
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, IftaTaxEngine.calculateQuarterSummary("2026-Q4", 6.8, emptyList()))

    val rolling7DayAllInRpm: StateFlow<Double> = combine(loadQuotes, calculationResult) { quotes, current ->
        val sevenDaysAgo = System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000)
        val recent = quotes.filter { it.createdAtEpochMs >= sevenDaysAgo }
        if (recent.isEmpty()) {
            current.effectiveAllInRpm
        } else {
            val totalGross = recent.sumOf { it.grossLinehaul }
            val totalMiles = recent.sumOf { it.loadedMiles + it.deadheadMiles }
            if (totalMiles > 0.0) totalGross / totalMiles else current.effectiveAllInRpm
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    val laneRankings: StateFlow<List<LaneProfitSummary>> = combine(loadQuotes, preferences) { quotes, _ ->
        quotes
            .groupBy { "${it.origin.ifBlank { "Origin" }} -> ${it.destination.ifBlank { "Dest" }}" }
            .map { (lane, items) ->
                val totalNet = items.sumOf { it.netProfit }
                val avgRpm = items.map { it.effectiveAllInRpm }.average()
                val avgDh = items.map {
                    val tot = it.loadedMiles + it.deadheadMiles
                    if (tot > 0.0) (it.deadheadMiles / tot) * 100.0 else 0.0
                }.average()
                LaneProfitSummary(lane, items.size, avgRpm, totalNet / items.size, avgDh, totalNet)
            }
            .sortedByDescending { it.avgAllInRpm }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        entitlementRepository.start()
        cloudSyncRepository.refreshAuthState()
        viewModelScope.launch {
            val profile = preferencesRepository.getSnapshot().defaultTruckProfile
            _dispatchForm.value = _dispatchForm.value.copy(
                mpgText = profile.mpg.toString(),
                dieselPriceText = profile.avgDieselPrice.toString(),
                dailyOverheadText = profile.fixedDailyOverhead.toString(),
                factoringPctText = profile.factoringPct.toString(),
                targetNetRpm = profile.targetNetRpm,
            )
            refreshWidget()
        }
    }

    fun selectTab(tab: DispatchTab) {
        _selectedTab.value = tab
    }

    fun handleDeepLink(
        destinationRoute: String?,
        openFuelDialog: Boolean,
    ) {
        DispatchTab.entries.firstOrNull { it.route == destinationRoute }?.let { _selectedTab.value = it }
        if (openFuelDialog) {
            _selectedTab.value = DispatchTab.IFTA
            _showFuelDialog.value = true
        }
    }

    fun updateDispatchForm(updated: DispatchFormState) {
        _dispatchForm.value = updated
    }

    fun saveCurrentLoadQuote() {
        viewModelScope.launch {
            val input = _dispatchForm.value.toInput()
            val result = RpmCalculator.calculate(input)
            val now = System.currentTimeMillis()
            val entity = LoadQuoteEntity(
                id = UUID.randomUUID().toString(),
                origin = input.origin.trim(),
                destination = input.destination.trim(),
                brokerName = input.brokerName.trim(),
                loadedMiles = input.loadedMiles,
                deadheadMiles = input.deadheadMiles,
                grossLinehaul = input.grossLinehaul,
                mpg = input.mpg,
                avgDieselPrice = input.avgDieselPrice,
                fixedDailyOverhead = input.fixedDailyOverhead,
                tripDays = input.tripDays,
                factoringPct = input.factoringPct,
                lumperAndTolls = input.lumperAndTolls,
                targetNetRpm = input.targetNetRpm,
                netProfit = result.netProfit,
                effectiveAllInRpm = result.effectiveAllInRpm,
                breakEvenCpm = result.breakEvenCpm,
                profitGrade = result.profitGrade.badge,
                createdAtEpochMs = now,
                updatedAtEpochMs = now,
            )
            dao.upsertLoadQuote(entity)
            _snackbarMessage.value = "Saved ${entity.origin} -> ${entity.destination} (${result.profitGrade.badge})"
            refreshWidget()
        }
    }

    fun loadQuoteIntoForm(quote: LoadQuoteEntity) {
        _dispatchForm.value = DispatchFormState(
            origin = quote.origin,
            destination = quote.destination,
            brokerName = quote.brokerName,
            loadedMilesText = quote.loadedMiles.toInt().toString(),
            deadheadMilesText = quote.deadheadMiles.toInt().toString(),
            grossLinehaulText = quote.grossLinehaul.toInt().toString(),
            mpgText = quote.mpg.toString(),
            dieselPriceText = quote.avgDieselPrice.toString(),
            dailyOverheadText = quote.fixedDailyOverhead.toString(),
            tripDaysText = quote.tripDays.toString(),
            factoringPctText = quote.factoringPct.toString(),
            lumperTollsText = quote.lumperAndTolls.toString(),
            targetNetRpm = quote.targetNetRpm,
        )
        _selectedTab.value = DispatchTab.DISPATCH
    }

    fun deleteLoadQuote(id: String) {
        viewModelScope.launch {
            dao.deleteLoadQuote(id)
            refreshWidget()
        }
    }

    fun setFuelDialogVisible(visible: Boolean) {
        _showFuelDialog.value = visible
    }

    fun logFuelStop(
        stateCode: String,
        miles: Double,
        gallons: Double,
        pricePerGal: Double,
        station: String,
    ) {
        viewModelScope.launch {
            val entity = IftaFuelStopEntity(
                id = UUID.randomUUID().toString(),
                quarterId = preferences.value.activeQuarterId,
                stateCode = stateCode.uppercase(),
                milesDriven = miles,
                fuelGallonsPurchased = gallons,
                pricePerGallon = pricePerGal,
                stationName = station,
                customTaxRatePerGallon = null,
                loggedAtEpochMs = System.currentTimeMillis(),
            )
            dao.upsertFuelStop(entity)
            _showFuelDialog.value = false
            _snackbarMessage.value = "Logged ${entity.stateCode} stop (${miles.toInt()} mi, $gallons gal)"
            refreshWidget()
        }
    }

    fun deleteFuelStop(id: String) {
        viewModelScope.launch {
            dao.deleteFuelStop(id)
            refreshWidget()
        }
    }

    fun selectActiveQuarter(quarterId: String) {
        viewModelScope.launch { preferencesRepository.setActiveQuarter(quarterId) }
    }

    fun exportQuarterReport(asPdf: Boolean) {
        viewModelScope.launch {
            val summary = iftaSummary.value
            val file = if (asPdf) {
                exporter.writeAccountantPdfFile(summary, loadQuotes.value)
            } else {
                exporter.writeIftaCsvFile(summary)
            }
            _lastExportFile.value = file
            _exportStatusMessage.value = if (asPdf) {
                "Exported Accountant PDF: ${file.name}"
            } else {
                "Exported ${file.name} (${summary.rows.size} states)"
            }
        }
    }

    fun extractDocumentWithAi(
        uri: Uri,
        mimeTypeHint: String?,
    ) {
        viewModelScope.launch {
            _isAiExtracting.value = true
            _aiStatusMessage.value = "Analyzing document with Gemini 2.5 Flash..."
            val result = aiExtractor.extractFromUri(uri, mimeTypeHint)
            _isAiExtracting.value = false
            result.onSuccess { applyExtractedDocument(it) }
                .onFailure { _aiStatusMessage.value = it.message ?: "Unable to parse document." }
        }
    }

    private fun applyExtractedDocument(extracted: ExtractedDispatchDocument) {
        if (extracted.documentType == "FUEL_RECEIPT") {
            val state = extracted.fuelStateCode.ifBlank { "TX" }
            logFuelStop(state, 0.0, extracted.fuelGallons, extracted.fuelPricePerGallon, "AI Receipt Import")
            _aiStatusMessage.value = "Imported ${extracted.fuelGallons} gal in $state (${extracted.sourceMode})."
            return
        }
        val current = _dispatchForm.value
        _dispatchForm.value = current.copy(
            origin = extracted.origin.ifBlank { current.origin },
            destination = extracted.destination.ifBlank { current.destination },
            brokerName = extracted.brokerName.ifBlank { current.brokerName },
            loadedMilesText = positiveIntText(extracted.loadedMiles, current.loadedMilesText),
            deadheadMilesText = positiveIntText(extracted.deadheadMiles, current.deadheadMilesText),
            grossLinehaulText = positiveIntText(extracted.grossLinehaul, current.grossLinehaulText),
        )
        _aiStatusMessage.value = "Extracted ${extracted.origin} -> ${extracted.destination} (${extracted.sourceMode})."
    }

    private fun positiveIntText(
        value: Double,
        fallback: String,
    ): String {
        return if (value > 0) value.toInt().toString() else fallback
    }

    fun saveDefaultTruckProfile(profile: TruckCostProfile) {
        viewModelScope.launch {
            preferencesRepository.saveDefaultTruckProfile(profile)
            _dispatchForm.value = _dispatchForm.value.copy(
                mpgText = profile.mpg.toString(),
                dieselPriceText = profile.avgDieselPrice.toString(),
                dailyOverheadText = profile.fixedDailyOverhead.toString(),
                factoringPctText = profile.factoringPct.toString(),
                targetNetRpm = profile.targetNetRpm,
            )
            _snackbarMessage.value = "Updated default rig CPM profile"
            refreshWidget()
        }
    }

    fun updateThemePreferences(
        mode: ThemeModePreference? = null,
        dynamicColor: Boolean? = null,
    ) {
        viewModelScope.launch {
            if (mode != null) preferencesRepository.setThemeMode(mode)
            if (dynamicColor != null) preferencesRepository.setDynamicColorEnabled(dynamicColor)
        }
    }

    fun handleCloudAction(
        action: String,
        activityContext: Context? = null,
    ) {
        viewModelScope.launch {
            when (action) {
                "SIGN_IN" -> if (activityContext != null) cloudSyncRepository.signInWithGoogle(activityContext)
                "SYNC" -> cloudSyncRepository.syncRecordsToFirestore()
                "SIGN_OUT" -> cloudSyncRepository.signOut()
            }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    private fun refreshWidget() {
        viewModelScope.launch {
            val res = calculationResult.value
            DeadheadWidgetUpdater.updateWidgetSnapshot(
                context = getApplication(),
                rollingAllInRpm = rolling7DayAllInRpm.value.takeIf { it > 0.0 } ?: res.effectiveAllInRpm,
                breakEvenCpm = res.breakEvenCpm,
                gradeBadge = res.profitGrade.badge,
            )
        }
    }
}
