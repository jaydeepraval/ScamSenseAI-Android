package com.app.scamsenseai.data.repository

import com.app.scamsenseai.data.remote.datasource.GeminiRemoteDataSource
import com.app.scamsenseai.domain.model.JobAnalysis
import com.app.scamsenseai.domain.model.JobOfferInput
import com.app.scamsenseai.domain.model.JobRiskLevel
import com.app.scamsenseai.domain.repository.JobAnalysisRepository
import com.app.scamsenseai.domain.usecase.jobscam.JobScamHeuristicInspector
import javax.inject.Inject

class JobAnalysisRepositoryImpl @Inject constructor(
    private val remoteDataSource: GeminiRemoteDataSource
) : JobAnalysisRepository {

    override suspend fun analyzeJobOffer(input: JobOfferInput): JobAnalysis {
        val inspection = JobScamHeuristicInspector.inspect(input)

        val dto = remoteDataSource.analyzeJobOffer(
            jobText = inspection.cleanedInput.jobDescription,
            companyName = inspection.cleanedInput.companyName,
            recruiterContact = inspection.cleanedInput.recruiterContact,
            jobUrl = inspection.cleanedInput.jobUrl,
            technicalSignals = inspection.technicalSignals
        )

        require(dto.riskScore in 0..100) {
            "Invalid risk score received from AI"
        }

        require(dto.summary.isNotBlank()) {
            "AI returned an empty job scam analysis"
        }

        val combinedScore = maxOf(dto.riskScore, inspection.criticalFloorScore)
            .coerceIn(0, 100)

        val riskLevel = scoreToRiskLevel(combinedScore)

        val mergedIndicators = (dto.detectedIndicators.orEmpty() + inspection.heuristicIndicators)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        val verificationSteps = dto.verificationSteps
            .orEmpty()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { inspection.heuristicVerificationSteps }

        return JobAnalysis(
            companyName = inspection.cleanedInput.companyName,
            riskLevel = riskLevel,
            riskScore = combinedScore,
            scamType = dto.scamType?.takeIf { it.isNotBlank() }
                ?: inspection.heuristicScamType,
            summary = dto.summary.trim(),
            detectedIndicators = mergedIndicators,
            redFlagChecks = inspection.redFlagChecks,
            verificationSteps = verificationSteps,
            recommendedAction = dto.recommendedAction?.takeIf { it.isNotBlank() }
                ?: inspection.heuristicRecommendation,
            isOfflineHeuristicOnly = false
        )
    }

    override fun analyzeJobOfferLocally(input: JobOfferInput): JobAnalysis {
        val inspection = JobScamHeuristicInspector.inspect(input)
        val riskLevel = scoreToRiskLevel(inspection.heuristicScore)

        return JobAnalysis(
            companyName = inspection.cleanedInput.companyName,
            riskLevel = riskLevel,
            riskScore = inspection.heuristicScore,
            scamType = inspection.heuristicScamType,
            summary = inspection.heuristicSummary,
            detectedIndicators = inspection.heuristicIndicators,
            redFlagChecks = inspection.redFlagChecks,
            verificationSteps = inspection.heuristicVerificationSteps,
            recommendedAction = inspection.heuristicRecommendation,
            isOfflineHeuristicOnly = true
        )
    }

    private fun scoreToRiskLevel(score: Int): JobRiskLevel {
        return when (score) {
            in 0..29 -> JobRiskLevel.SAFE
            in 30..69 -> JobRiskLevel.SUSPICIOUS
            else -> JobRiskLevel.HIGH_RISK
        }
    }
}
