package com.app.scamsenseai.domain.model

enum class ScamTrendCategory(val label: String) {
    ALL("All"),
    PAYMENT_UPI("UPI & Payment"),
    PHISHING_LINKS("Phishing Links"),
    JOB_SCAMS("Fake Jobs"),
    IMPERSONATION("Impersonation"),
    MALWARE("Malware / APK")
}

enum class ScamSeverity(val label: String) {
    CRITICAL("CRITICAL"),
    HIGH("HIGH RISK"),
    ELEVATED("ELEVATED")
}

enum class RelatedScanner {
    MESSAGE,
    URL,
    JOB
}

data class TrendingScam(
    val id: String,
    val title: String,
    val category: ScamTrendCategory,
    val severity: ScamSeverity,
    val targetChannel: String,
    val surgeBadge: String,
    val summary: String,
    val redFlags: List<String>,
    val howToVerify: List<String>,
    val sampleExample: String,
    val relatedScanner: RelatedScanner
)

data class TrendingBriefing(
    val headline: String,
    val keyTakeaway: String,
    val emergingPatterns: List<String>,
    val isAiGenerated: Boolean,
    val generatedAt: Long = System.currentTimeMillis()
)
