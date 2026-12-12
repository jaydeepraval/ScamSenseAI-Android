package com.app.scamsenseai.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.app.scamsenseai.data.local.preferences.SettingsDataStoreMapper
import com.app.scamsenseai.data.local.preferences.SettingsPreferenceKeys
import com.app.scamsenseai.domain.model.AppSettings
import com.app.scamsenseai.domain.repository.SettingsRepository
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    override val settingsFlow: Flow<AppSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            SettingsDataStoreMapper.map(preferences)
        }

    override suspend fun updateRealTimeProtection(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[SettingsPreferenceKeys.REAL_TIME_PROTECTION] = enabled
        }
    }

    override suspend fun updateCloudAiEngine(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[SettingsPreferenceKeys.CLOUD_AI_ENGINE] = enabled
        }
    }

    override suspend fun updateOfflineFallback(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[SettingsPreferenceKeys.OFFLINE_FALLBACK] = enabled
        }
    }

    override suspend fun updateAutoSaveHistory(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[SettingsPreferenceKeys.AUTO_SAVE_HISTORY] = enabled
        }
    }

    override suspend fun updateStrictLinkWarnings(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[SettingsPreferenceKeys.STRICT_LINK_WARNINGS] = enabled
        }
    }

    override suspend fun resetToDefaults() {
        dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
