package com.northfield.deadheadiq.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.deadheadiq.domain.TruckCostProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "deadhead_iq_prefs")

enum class ThemeModePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

data class UserPreferencesSnapshot(
    val activeQuarterId: String = "2026-Q4",
    val dynamicColorEnabled: Boolean = false,
    val themeMode: ThemeModePreference = ThemeModePreference.SYSTEM,
    val proPreviewEnabled: Boolean = false,
    val lastCloudSyncEpochMs: Long = 0L,
    val defaultTruckProfile: TruckCostProfile = TruckCostProfile(),
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val activeQuarter = stringPreferencesKey("active_quarter_id")
        val dynamicColor = booleanPreferencesKey("dynamic_color_enabled")
        val themeMode = stringPreferencesKey("theme_mode")
        val proPreview = booleanPreferencesKey("pro_preview_enabled")
        val lastSync = longPreferencesKey("last_cloud_sync_epoch_ms")
        val truckMpg = doublePreferencesKey("truck_mpg")
        val dieselPrice = doublePreferencesKey("diesel_price")
        val dailyOverhead = doublePreferencesKey("daily_overhead")
        val factoringPct = doublePreferencesKey("factoring_pct")
        val targetNetRpm = doublePreferencesKey("target_net_rpm")
        val truckName = stringPreferencesKey("truck_name")
    }

    val preferencesFlow: Flow<UserPreferencesSnapshot> = context.dataStore.data
        .map { prefs -> mapSnapshot(prefs) }
        .flowOn(Dispatchers.IO)

    suspend fun getSnapshot(): UserPreferencesSnapshot = withContext(Dispatchers.IO) {
        mapSnapshot(context.dataStore.data.first())
    }

    suspend fun setActiveQuarter(quarterId: String) = withContext(Dispatchers.IO) {
        context.dataStore.edit { it[Keys.activeQuarter] = quarterId }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.dataStore.edit { it[Keys.dynamicColor] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeModePreference) = withContext(Dispatchers.IO) {
        context.dataStore.edit { it[Keys.themeMode] = mode.name }
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.dataStore.edit { it[Keys.proPreview] = enabled }
    }

    suspend fun setLastCloudSyncEpochMs(epochMs: Long) = withContext(Dispatchers.IO) {
        context.dataStore.edit { it[Keys.lastSync] = epochMs }
    }

    suspend fun saveDefaultTruckProfile(profile: TruckCostProfile) = withContext(Dispatchers.IO) {
        context.dataStore.edit { prefs ->
            prefs[Keys.truckName] = profile.name
            prefs[Keys.truckMpg] = profile.mpg
            prefs[Keys.dieselPrice] = profile.avgDieselPrice
            prefs[Keys.dailyOverhead] = profile.fixedDailyOverhead
            prefs[Keys.factoringPct] = profile.factoringPct
            prefs[Keys.targetNetRpm] = profile.targetNetRpm
        }
    }

    private fun mapSnapshot(prefs: Preferences): UserPreferencesSnapshot {
        val defaultProfile = TruckCostProfile()
        val themeName = prefs[Keys.themeMode] ?: ThemeModePreference.SYSTEM.name
        val themeMode = ThemeModePreference.entries.firstOrNull { it.name == themeName }
            ?: ThemeModePreference.SYSTEM
        return UserPreferencesSnapshot(
            activeQuarterId = prefs[Keys.activeQuarter] ?: "2026-Q4",
            dynamicColorEnabled = prefs[Keys.dynamicColor] ?: false,
            themeMode = themeMode,
            proPreviewEnabled = prefs[Keys.proPreview] ?: false,
            lastCloudSyncEpochMs = prefs[Keys.lastSync] ?: 0L,
            defaultTruckProfile = TruckCostProfile(
                name = prefs[Keys.truckName] ?: defaultProfile.name,
                mpg = prefs[Keys.truckMpg] ?: defaultProfile.mpg,
                avgDieselPrice = prefs[Keys.dieselPrice] ?: defaultProfile.avgDieselPrice,
                fixedDailyOverhead = prefs[Keys.dailyOverhead] ?: defaultProfile.fixedDailyOverhead,
                factoringPct = prefs[Keys.factoringPct] ?: defaultProfile.factoringPct,
                targetNetRpm = prefs[Keys.targetNetRpm] ?: defaultProfile.targetNetRpm,
            ),
        )
    }
}
