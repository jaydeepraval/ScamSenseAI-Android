package com.app.scamsenseai.domain.repository

import com.app.scamsenseai.domain.model.JobAnalysis
import com.app.scamsenseai.domain.model.JobOfferInput

interface JobAnalysisRepository {

    suspend fun analyzeJobOffer(input: JobOfferInput): JobAnalysis

    fun analyzeJobOfferLocally(input: JobOfferInput): JobAnalysis
}
