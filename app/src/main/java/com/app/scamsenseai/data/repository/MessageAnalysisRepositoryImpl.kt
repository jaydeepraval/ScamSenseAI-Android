
package com.app.scamsenseai.data.repository

import com.app.scamsenseai.data.remote.datasource.GeminiRemoteDataSource
import com.app.scamsenseai.domain.model.MessageAnalysis
import com.app.scamsenseai.domain.model.MessageRiskLevel
import com.app.scamsenseai.domain.repository.MessageAnalysisRepository
import javax.inject.Inject

class MessageAnalysisRepositoryImpl @Inject constructor(
    private val remoteDataSource: GeminiRemoteDataSource
) : MessageAnalysisRepository {

    override suspend fun analyzeMessage(
        message: String
    ): MessageAnalysis {

        val dto = remoteDataSource.analyzeMessage(message)

        require(dto.riskScore in 0..100) {
            "Invalid risk score received from AI"
        }

        require(dto.summary.isNotBlank()) {
            "AI returned an empty analysis"
        }

        val riskLevel = when (dto.riskScore) {
            in 0..29 -> MessageRiskLevel.SAFE
            in 30..69 -> MessageRiskLevel.SUSPICIOUS
            else -> MessageRiskLevel.HIGH_RISK
        }

        return MessageAnalysis(
            riskLevel = riskLevel,
            riskScore = dto.riskScore,
            summary = dto.summary,
            detectedIndicators = dto.detectedIndicators,
            recommendedAction = dto.recommendedAction
        )
    }
}
