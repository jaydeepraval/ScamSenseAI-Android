package com.app.scamsenseai.domain.usecase.settings

import com.app.scamsenseai.domain.model.AppSettings
import com.app.scamsenseai.domain.repository.SettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveSettingsUseCase @Inject constructor(
    private val repository: SettingsRepository
) {
    operator fun invoke(): Flow<AppSettings> = repository.settingsFlow
}
