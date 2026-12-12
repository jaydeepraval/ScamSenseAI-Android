package com.app.scamsenseai.domain.model

data class AppSettings(
    val realTimeProtectionEnabled: Boolean = true,
    val cloudAiEngineEnabled: Boolean = true,
    val offlineFallbackEnabled: Boolean = true,
    val autoSaveHistoryEnabled: Boolean = true,
    val strictLinkWarningsEnabled: Boolean = true
)
