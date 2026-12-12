package com.app.scamsenseai.domain.repository

import com.app.scamsenseai.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {

    val settingsFlow: Flow<AppSettings>

    suspend fun updateRealTimeProtection(enabled: Boolean)

    suspend fun updateCloudAiEngine(enabled: Boolean)

    suspend fun updateOfflineFallback(enabled: Boolean)

    suspend fun updateAutoSaveHistory(enabled: Boolean)

    suspend fun updateStrictLinkWarnings(enabled: Boolean)

    suspend fun resetToDefaults()
}
