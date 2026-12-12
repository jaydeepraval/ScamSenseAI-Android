
package com.app.scamsenseai.domain.model

enum class MessageRiskLevel {
    SAFE,
    SUSPICIOUS,
    HIGH_RISK
}

data class MessageAnalysis(
    val riskLevel: MessageRiskLevel,
    val riskScore: Int,
    val summary: String,
    val detectedIndicators: List<String>,
    val recommendedAction: String,
    val analyzedAt: Long = System.currentTimeMillis()
)
