package com.app.scamsenseai.domain.repository

import com.app.scamsenseai.domain.model.ScamTrendCategory
import com.app.scamsenseai.domain.model.TrendingBriefing
import com.app.scamsenseai.domain.model.TrendingScam

interface TrendingRepository {

    fun getTrendingScams(): List<TrendingScam>

    fun filterScams(
        category: ScamTrendCategory,
        query: String
    ): List<TrendingScam>

    suspend fun fetchAiTrendingBriefing(
        category: ScamTrendCategory
    ): TrendingBriefing

    fun getOfflineBriefing(
        category: ScamTrendCategory
    ): TrendingBriefing
}
