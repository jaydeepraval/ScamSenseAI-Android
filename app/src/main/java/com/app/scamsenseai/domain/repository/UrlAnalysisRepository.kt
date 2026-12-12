package com.app.scamsenseai.domain.repository

import com.app.scamsenseai.domain.model.UrlAnalysis

interface UrlAnalysisRepository {

    suspend fun analyzeUrl(url: String): UrlAnalysis

    fun analyzeUrlLocally(url: String): UrlAnalysis
}
