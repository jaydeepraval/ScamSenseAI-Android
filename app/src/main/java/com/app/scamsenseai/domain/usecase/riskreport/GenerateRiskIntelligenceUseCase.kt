package com.app.scamsenseai.domain.usecase.riskreport

import com.app.scamsenseai.domain.model.RiskIntelligenceReport
import com.app.scamsenseai.domain.model.ScanPortfolioSummary
import com.app.scamsenseai.domain.repository.RiskIntelligenceRepository
import javax.inject.Inject

class GenerateRiskIntelligenceUseCase @Inject constructor(
    private val repository: RiskIntelligenceRepository
) {

    suspend operator fun invoke(
        query: String,
        portfolio: ScanPortfolioSummary
    ): RiskIntelligenceReport {
        val cleaned = query.trim()
        require(cleaned.isNotEmpty()) {
            "Please enter a scam indicator, tactic, or question to analyze"
        }
        require(cleaned.length <= 2000) {
            "Question cannot exceed 2,000 characters"
        }
        return repository.explainFraudTopic(cleaned, portfolio)
    }

    fun generateLocally(
        query: String,
        portfolio: ScanPortfolioSummary
    ): RiskIntelligenceReport {
        val cleaned = query.trim().ifEmpty { "My scan history trends" }
        return repository.explainFraudTopicLocally(cleaned, portfolio)
    }
}
