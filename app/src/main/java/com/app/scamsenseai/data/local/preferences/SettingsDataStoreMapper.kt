package com.app.scamsenseai.data.local.preferences

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.app.scamsenseai.domain.model.AppSettings

object SettingsPreferenceKeys {
    val REAL_TIME_PROTECTION = booleanPreferencesKey("real_time_protection_enabled")
    val CLOUD_AI_ENGINE = booleanPreferencesKey("cloud_ai_engine_enabled")
    val OFFLINE_FALLBACK = booleanPreferencesKey("offline_fallback_enabled")
    val AUTO_SAVE_HISTORY = booleanPreferencesKey("auto_save_history_enabled")
    val STRICT_LINK_WARNINGS = booleanPreferencesKey("strict_link_warnings_enabled")
}

object SettingsDataStoreMapper {
    fun map(preferences: Preferences): AppSettings {
        return AppSettings(
            realTimeProtectionEnabled = preferences[SettingsPreferenceKeys.REAL_TIME_PROTECTION] ?: true,
            cloudAiEngineEnabled = preferences[SettingsPreferenceKeys.CLOUD_AI_ENGINE] ?: true,
            offlineFallbackEnabled = preferences[SettingsPreferenceKeys.OFFLINE_FALLBACK] ?: true,
            autoSaveHistoryEnabled = preferences[SettingsPreferenceKeys.AUTO_SAVE_HISTORY] ?: true,
            strictLinkWarningsEnabled = preferences[SettingsPreferenceKeys.STRICT_LINK_WARNINGS] ?: true
        )
    }
}
