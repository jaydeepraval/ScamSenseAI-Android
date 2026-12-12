
package com.app.scamsenseai.feature.message

import com.app.scamsenseai.domain.model.MessageAnalysis

data class MessageUiState(
    val message: String = "",
    val isAnalyzing: Boolean = false,
    val analysis: MessageAnalysis? = null,
    val error: String? = null,
    val historySaved: Boolean = false,
    val saveError: String? = null,
    val analysisUnavailable: Boolean = false

)
