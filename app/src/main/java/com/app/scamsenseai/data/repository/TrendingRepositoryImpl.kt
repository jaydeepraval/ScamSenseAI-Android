package com.app.scamsenseai.data.repository

import com.app.scamsenseai.data.remote.datasource.GeminiRemoteDataSource
import com.app.scamsenseai.domain.model.ScamTrendCategory
import com.app.scamsenseai.domain.model.TrendingBriefing
import com.app.scamsenseai.domain.model.TrendingScam
import com.app.scamsenseai.domain.repository.TrendingRepository
import com.app.scamsenseai.domain.usecase.trending.TrendingScamCatalog
import javax.inject.Inject

class TrendingRepositoryImpl @Inject constructor(
    private val remoteDataSource: GeminiRemoteDataSource
) : TrendingRepository {

    override fun getTrendingScams(): List<TrendingScam> {
        return TrendingScamCatalog.scams
    }

    override fun filterScams(
        category: ScamTrendCategory,
        query: String
    ): List<TrendingScam> {
        return TrendingScamCatalog.filter(category, query)
    }

    override suspend fun fetchAiTrendingBriefing(
        category: ScamTrendCategory
    ): TrendingBriefing {
        val dto = remoteDataSource.generateTrendingBriefing(category.label)

        require(dto.headline.isNotBlank() && dto.keyTakeaway.isNotBlank()) {
            "AI returned an incomplete trending briefing"
        }

        val fallback = TrendingScamCatalog.buildOfflineBriefing(category)
        val patterns = dto.emergingPatterns
            .orEmpty()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { fallback.emergingPatterns }

        return TrendingBriefing(
            headline = dto.headline.trim(),
            keyTakeaway = dto.keyTakeaway.trim(),
            emergingPatterns = patterns,
            isAiGenerated = true
        )
    }

    override fun getOfflineBriefing(
        category: ScamTrendCategory
    ): TrendingBriefing {
        return TrendingScamCatalog.buildOfflineBriefing(category)
    }
}
