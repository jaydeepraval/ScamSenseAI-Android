package com.app.scamsenseai.domain.usecase.trending

import com.app.scamsenseai.domain.model.ScamTrendCategory
import com.app.scamsenseai.domain.model.TrendingBriefing
import com.app.scamsenseai.domain.model.TrendingScam
import com.app.scamsenseai.domain.repository.TrendingRepository
import javax.inject.Inject

class GetTrendingScamsUseCase @Inject constructor(
    private val repository: TrendingRepository
) {

    fun filter(
        category: ScamTrendCategory,
        query: String
    ): List<TrendingScam> {
        return repository.filterScams(category, query)
    }

    suspend fun fetchAiBriefing(category: ScamTrendCategory): TrendingBriefing {
        return repository.fetchAiTrendingBriefing(category)
    }

    fun getOfflineBriefing(category: ScamTrendCategory): TrendingBriefing {
        return repository.getOfflineBriefing(category)
    }
}
