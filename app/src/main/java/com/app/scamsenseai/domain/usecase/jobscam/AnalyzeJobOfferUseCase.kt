package com.app.scamsenseai.domain.usecase.jobscam

import com.app.scamsenseai.domain.model.JobAnalysis
import com.app.scamsenseai.domain.model.JobOfferInput
import com.app.scamsenseai.domain.repository.JobAnalysisRepository
import javax.inject.Inject

class AnalyzeJobOfferUseCase @Inject constructor(
    private val repository: JobAnalysisRepository
) {

    suspend operator fun invoke(input: JobOfferInput): JobAnalysis {
        val validated = JobScamHeuristicInspector.validateInput(input)
        return repository.analyzeJobOffer(validated)
    }

    fun analyzeLocally(input: JobOfferInput): JobAnalysis {
        val validated = JobScamHeuristicInspector.validateInput(input)
        return repository.analyzeJobOfferLocally(validated)
    }
}
