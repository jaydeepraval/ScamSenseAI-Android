package com.app.scamsenseai.domain.model

enum class ThreatPosture {
    NO_DATA,
    LOW_EXPOSURE,
    MODERATE_EXPOSURE,
    HIGH_EXPOSURE
}

data class ScanPortfolioSummary(
    val totalScans: Int,
    val safeCount: Int,
    val suspiciousCount: Int,
    val highRiskCount: Int,
    val averageRiskScore: Int,
    val messageScans: Int,
    val urlScans: Int,
    val jobScans: Int,
    val posture: ThreatPosture,
    val recentHighRiskSummaries: List<String>
)

data class FraudPlaybook(
    val id: String,
    val title: String,
    val category: String,
    val severityLabel: String,
    val shortDescription: String,
    val tacticBreakdown: String,
    val redFlagIndicators: List<String>,
    val protectionSteps: List<String>,
    val emergencyAction: String
)

data class RiskIntelligenceReport(
    val topic: String,
    val threatCategory: String,
    val riskImpactLevel: String,
    val summary: String,
    val tacticBreakdown: String,
    val keyIndicators: List<String>,
    val protectionSteps: List<String>,
    val emergencyAction: String,
    val isOfflineFallback: Boolean = false,
    val generatedAt: Long = System.currentTimeMillis()
)
