package com.app.scamsenseai.data.repository

import com.app.scamsenseai.data.remote.datasource.GeminiRemoteDataSource
import com.app.scamsenseai.domain.model.RiskIntelligenceReport
import com.app.scamsenseai.domain.model.ScanPortfolioSummary
import com.app.scamsenseai.domain.repository.RiskIntelligenceRepository
import com.app.scamsenseai.domain.usecase.riskreport.FraudPlaybookCatalog
import com.app.scamsenseai.domain.usecase.riskreport.RiskPortfolioCalculator
import javax.inject.Inject

class RiskIntelligenceRepositoryImpl @Inject constructor(
    private val remoteDataSource: GeminiRemoteDataSource
) : RiskIntelligenceRepository {

    override suspend fun explainFraudTopic(
        query: String,
        portfolio: ScanPortfolioSummary
    ): RiskIntelligenceReport {
        val portfolioContext = RiskPortfolioCalculator.formatPortfolioContext(portfolio)
        val dto = remoteDataSource.generateRiskIntelligence(
            query = query,
            portfolioContext = portfolioContext
        )

        require(dto.summary.isNotBlank()) {
            "AI returned an empty risk intelligence summary"
        }

        val fallback = FraudPlaybookCatalog.buildOfflineReport(query, portfolio)

        return RiskIntelligenceReport(
            topic = dto.topic?.takeIf { it.isNotBlank() } ?: query.take(80),
            threatCategory = dto.threatCategory?.takeIf { it.isNotBlank() }
                ?: fallback.threatCategory,
            riskImpactLevel = dto.riskImpactLevel?.takeIf { it.isNotBlank() }
                ?: fallback.riskImpactLevel,
            summary = dto.summary.trim(),
            tacticBreakdown = dto.tacticBreakdown?.takeIf { it.isNotBlank() }
                ?: fallback.tacticBreakdown,
            keyIndicators = dto.keyIndicators
                .orEmpty()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .ifEmpty { fallback.keyIndicators },
            protectionSteps = dto.protectionSteps
                .orEmpty()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .ifEmpty { fallback.protectionSteps },
            emergencyAction = dto.emergencyAction?.takeIf { it.isNotBlank() }
                ?: fallback.emergencyAction,
            isOfflineFallback = false
        )
    }

    override fun explainFraudTopicLocally(
        query: String,
        portfolio: ScanPortfolioSummary
    ): RiskIntelligenceReport {
        return FraudPlaybookCatalog.buildOfflineReport(query, portfolio)
    }
}
