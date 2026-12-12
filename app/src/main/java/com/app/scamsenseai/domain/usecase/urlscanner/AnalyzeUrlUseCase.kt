package com.app.scamsenseai.domain.usecase.urlscanner

import com.app.scamsenseai.domain.model.UrlAnalysis
import com.app.scamsenseai.domain.repository.UrlAnalysisRepository
import javax.inject.Inject

class AnalyzeUrlUseCase @Inject constructor(
    private val repository: UrlAnalysisRepository
) {

    suspend operator fun invoke(url: String): UrlAnalysis {
        val validated = UrlHeuristicInspector.validateInput(url)
        return repository.analyzeUrl(validated)
    }

    fun analyzeLocally(url: String): UrlAnalysis {
        val validated = UrlHeuristicInspector.validateInput(url)
        return repository.analyzeUrlLocally(validated)
    }
}
