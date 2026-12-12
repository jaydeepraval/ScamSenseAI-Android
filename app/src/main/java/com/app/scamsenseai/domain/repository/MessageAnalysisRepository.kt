
package com.app.scamsenseai.domain.repository

import com.app.scamsenseai.domain.model.MessageAnalysis

interface MessageAnalysisRepository {

    suspend fun analyzeMessage(
        message: String
    ): MessageAnalysis
}
