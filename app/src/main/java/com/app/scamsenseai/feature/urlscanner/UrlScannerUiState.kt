package com.app.scamsenseai.feature.urlscanner

import com.app.scamsenseai.domain.model.UrlAnalysis

data class UrlScannerUiState(
    val urlInput: String = "",
    val isScanning: Boolean = false,
    val analysis: UrlAnalysis? = null,
    val validationError: String? = null,
    val scanError: String? = null,
    val analysisUnavailable: Boolean = false,
    val historySaved: Boolean = false,
    val saveError: String? = null
)
