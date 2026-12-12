package com.app.scamsenseai.domain.usecase.history

import com.app.scamsenseai.domain.model.MessageAnalysis
import com.app.scamsenseai.domain.repository.MessageAnalysisRepository
import javax.inject.Inject

class AnalyzeMessageUseCase @Inject constructor(
    private val repository: MessageAnalysisRepository
) {

    suspend operator fun invoke(
        message: String
    ): MessageAnalysis {

        val cleanedMessage = message.trim()

        require(cleanedMessage.isNotEmpty()) {
            "Please enter a message to analyze"
        }

        require(cleanedMessage.length <= 10000) {
            "Message cannot exceed 10,000 characters"
        }

        return repository.analyzeMessage(cleanedMessage)
    }
}
