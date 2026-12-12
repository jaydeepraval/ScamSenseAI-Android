package com.app.scamsenseai.domain.usecase.settings

import com.app.scamsenseai.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateSettingsUseCase @Inject constructor(
    private val repository: SettingsRepository
) {
    suspend fun setRealTimeProtection(enabled: Boolean) =
        repository.updateRealTimeProtection(enabled)

    suspend fun setCloudAiEngine(enabled: Boolean) =
        repository.updateCloudAiEngine(enabled)

    suspend fun setOfflineFallback(enabled: Boolean) =
        repository.updateOfflineFallback(enabled)

    suspend fun setAutoSaveHistory(enabled: Boolean) =
        repository.updateAutoSaveHistory(enabled)

    suspend fun setStrictLinkWarnings(enabled: Boolean) =
        repository.updateStrictLinkWarnings(enabled)

    suspend fun resetToDefaults() =
        repository.resetToDefaults()
}
