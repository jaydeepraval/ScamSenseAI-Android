package com.app.scamsenseai.domain.model

enum class JobRiskLevel {
    SAFE,
    SUSPICIOUS,
    HIGH_RISK
}

enum class JobCheckStatus {
    PASS,
    WARNING,
    DANGER
}

data class JobOfferInput(
    val jobDescription: String,
    val companyName: String = "",
    val recruiterContact: String = "",
    val jobUrl: String = ""
)

data class JobRedFlagCheck(
    val title: String,
    val detail: String,
    val status: JobCheckStatus
)

data class JobAnalysis(
    val companyName: String,
    val riskLevel: JobRiskLevel,
    val riskScore: Int,
    val scamType: String,
    val summary: String,
    val detectedIndicators: List<String>,
    val redFlagChecks: List<JobRedFlagCheck>,
    val verificationSteps: List<String>,
    val recommendedAction: String,
    val isOfflineHeuristicOnly: Boolean = false,
    val analyzedAt: Long = System.currentTimeMillis()
)
