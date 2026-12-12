package com.app.scamsenseai.feature.jobscam

import com.app.scamsenseai.domain.model.JobAnalysis

data class JobScamUiState(
    val jobDescription: String = "",
    val companyName: String = "",
    val recruiterContact: String = "",
    val jobUrl: String = "",
    val showOptionalFields: Boolean = false,
    val isAnalyzing: Boolean = false,
    val analysis: JobAnalysis? = null,
    val validationError: String? = null,
    val analysisError: String? = null,
    val analysisUnavailable: Boolean = false,
    val historySaved: Boolean = false,
    val saveError: String? = null
)
