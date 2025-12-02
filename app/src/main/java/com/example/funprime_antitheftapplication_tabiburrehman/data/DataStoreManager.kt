package com.example.funprime_antitheftapplication_tabiburrehman.data


import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreManager @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {

    //Keys for our settings
    companion object {
        private val KEY_POCKET_ENABLED = booleanPreferencesKey("pocket_enabled")
        private val KEY_CHARGER_ENABLED = booleanPreferencesKey("charger_enabled")
        private val KEY_MOTION_ENABLED = booleanPreferencesKey("motion_enabled")
    }

    // --- Reads (Flows) ---

    val isPocketEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_POCKET_ENABLED] ?: false
    }

    val isChargerEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_CHARGER_ENABLED] ?: false
    }

    val isMotionEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_MOTION_ENABLED] ?: false
    }

    // --- Writes (Suspending functions) ---

    suspend fun setPocketEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_POCKET_ENABLED] = enabled
        }
    }

    suspend fun setChargerEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_CHARGER_ENABLED] = enabled
        }
    }

    suspend fun setMotionEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_MOTION_ENABLED] = enabled
        }
    }

    // Called when Alarm triggers (lock screen) to reset UI switches
    suspend fun setAllServicesDisabled() {
        dataStore.edit { preferences ->
            preferences[KEY_POCKET_ENABLED] = false
            preferences[KEY_CHARGER_ENABLED] = false
            preferences[KEY_MOTION_ENABLED] = false
        }
    }

    // Helper to reset specific service by name (optional usage)
    suspend fun setServiceRunning(serviceName: String, isRunning: Boolean) {
        // Logic can be expanded here if you need string-based lookup
        if (serviceName == "ALL" && !isRunning) setAllServicesDisabled()
    }
}