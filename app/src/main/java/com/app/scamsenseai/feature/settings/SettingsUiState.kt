package com.app.scamsenseai.feature.settings

import com.app.scamsenseai.domain.model.AppSettings

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val savedScanCount: Int = 0,
    val aiErrorCount: Int = 0,
    val aiStatusLabel: String = "NOT CHECKED",
    val aiStatusAvailable: Boolean? = null,
    val showClearHistoryDialog: Boolean = false,
    val showClearAiLogsDialog: Boolean = false,
    val showResetSettingsDialog: Boolean = false,
    val statusMessage: String? = null
)
