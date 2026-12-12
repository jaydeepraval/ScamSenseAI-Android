package com.app.scamsenseai.feature.riskreport

import com.app.scamsenseai.domain.model.FraudPlaybook
import com.app.scamsenseai.domain.model.RiskIntelligenceReport
import com.app.scamsenseai.domain.model.ScanPortfolioSummary
import com.app.scamsenseai.domain.model.ThreatPosture
import com.app.scamsenseai.domain.usecase.riskreport.FraudPlaybookCatalog

data class RiskIntelligenceUiState(
    val query: String = "",
    val portfolio: ScanPortfolioSummary = ScanPortfolioSummary(
        totalScans = 0,
        safeCount = 0,
        suspiciousCount = 0,
        highRiskCount = 0,
        averageRiskScore = 0,
        messageScans = 0,
        urlScans = 0,
        jobScans = 0,
        posture = ThreatPosture.NO_DATA,
        recentHighRiskSummaries = emptyList()
    ),
    val playbooks: List<FraudPlaybook> = FraudPlaybookCatalog.playbooks,
    val expandedPlaybookId: String? = null,
    val isGenerating: Boolean = false,
    val report: RiskIntelligenceReport? = null,
    val validationError: String? = null,
    val aiUnavailable: Boolean = false,
    val aiError: String? = null
)
