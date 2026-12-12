package com.app.scamsenseai.data.repository

import com.app.scamsenseai.data.remote.datasource.GeminiRemoteDataSource
import com.app.scamsenseai.domain.model.UrlAnalysis
import com.app.scamsenseai.domain.model.UrlRiskLevel
import com.app.scamsenseai.domain.repository.UrlAnalysisRepository
import com.app.scamsenseai.domain.usecase.urlscanner.UrlHeuristicInspector
import javax.inject.Inject

class UrlAnalysisRepositoryImpl @Inject constructor(
    private val remoteDataSource: GeminiRemoteDataSource
) : UrlAnalysisRepository {

    override suspend fun analyzeUrl(url: String): UrlAnalysis {
        val inspection = UrlHeuristicInspector.inspect(url)

        val dto = remoteDataSource.analyzeUrl(
            url = inspection.normalizedUrl,
            domain = inspection.domain,
            isHttps = inspection.isHttps,
            technicalSignals = inspection.technicalSignals
        )

        require(dto.riskScore in 0..100) {
            "Invalid risk score received from AI"
        }

        require(dto.summary.isNotBlank()) {
            "AI returned an empty website analysis"
        }

        val combinedScore = maxOf(dto.riskScore, inspection.criticalFloorScore)
            .coerceIn(0, 100)

        val riskLevel = scoreToRiskLevel(combinedScore)

        val mergedIndicators = (dto.detectedIndicators.orEmpty() + inspection.heuristicIndicators)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        return UrlAnalysis(
            originalUrl = inspection.originalUrl,
            normalizedUrl = inspection.normalizedUrl,
            domain = inspection.domain,
            isHttps = inspection.isHttps,
            riskLevel = riskLevel,
            riskScore = combinedScore,
            category = dto.category?.takeIf { it.isNotBlank() }
                ?: inspection.heuristicCategory,
            summary = dto.summary.trim(),
            detectedIndicators = mergedIndicators,
            technicalChecks = inspection.technicalChecks,
            recommendedAction = dto.recommendedAction?.takeIf { it.isNotBlank() }
                ?: inspection.heuristicRecommendation,
            isOfflineHeuristicOnly = false
        )
    }

    override fun analyzeUrlLocally(url: String): UrlAnalysis {
        val inspection = UrlHeuristicInspector.inspect(url)
        val riskLevel = scoreToRiskLevel(inspection.heuristicScore)

        return UrlAnalysis(
            originalUrl = inspection.originalUrl,
            normalizedUrl = inspection.normalizedUrl,
            domain = inspection.domain,
            isHttps = inspection.isHttps,
            riskLevel = riskLevel,
            riskScore = inspection.heuristicScore,
            category = inspection.heuristicCategory,
            summary = inspection.heuristicSummary,
            detectedIndicators = inspection.heuristicIndicators,
            technicalChecks = inspection.technicalChecks,
            recommendedAction = inspection.heuristicRecommendation,
            isOfflineHeuristicOnly = true
        )
    }

    private fun scoreToRiskLevel(score: Int): UrlRiskLevel {
        return when (score) {
            in 0..29 -> UrlRiskLevel.SAFE
            in 30..69 -> UrlRiskLevel.SUSPICIOUS
            else -> UrlRiskLevel.HIGH_RISK
        }
    }
}
