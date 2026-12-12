package com.app.scamsenseai.domain.repository

import com.app.scamsenseai.domain.model.RiskIntelligenceReport
import com.app.scamsenseai.domain.model.ScanPortfolioSummary

interface RiskIntelligenceRepository {

    suspend fun explainFraudTopic(
        query: String,
        portfolio: ScanPortfolioSummary
    ): RiskIntelligenceReport

    fun explainFraudTopicLocally(
        query: String,
        portfolio: ScanPortfolioSummary
    ): RiskIntelligenceReport
}
