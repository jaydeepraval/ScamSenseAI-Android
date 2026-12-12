package com.app.scamsenseai.domain.model

enum class UrlRiskLevel {
    SAFE,
    SUSPICIOUS,
    HIGH_RISK
}

enum class UrlCheckStatus {
    PASS,
    WARNING,
    DANGER
}

data class UrlSecurityCheck(
    val title: String,
    val detail: String,
    val status: UrlCheckStatus
)

data class UrlAnalysis(
    val originalUrl: String,
    val normalizedUrl: String,
    val domain: String,
    val isHttps: Boolean,
    val riskLevel: UrlRiskLevel,
    val riskScore: Int,
    val category: String,
    val summary: String,
    val detectedIndicators: List<String>,
    val technicalChecks: List<UrlSecurityCheck>,
    val recommendedAction: String,
    val isOfflineHeuristicOnly: Boolean = false,
    val analyzedAt: Long = System.currentTimeMillis()
)
