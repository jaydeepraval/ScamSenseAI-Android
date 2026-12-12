package com.app.scamsenseai.feature.trending

import com.app.scamsenseai.domain.model.ScamTrendCategory
import com.app.scamsenseai.domain.model.TrendingBriefing
import com.app.scamsenseai.domain.model.TrendingScam
import com.app.scamsenseai.domain.usecase.trending.TrendingScamCatalog

data class TrendingUiState(
    val selectedCategory: ScamTrendCategory = ScamTrendCategory.ALL,
    val searchQuery: String = "",
    val scams: List<TrendingScam> = TrendingScamCatalog.scams,
    val expandedScamId: String? = TrendingScamCatalog.scams.firstOrNull()?.id,
    val briefing: TrendingBriefing = TrendingScamCatalog.buildOfflineBriefing(ScamTrendCategory.ALL),
    val isRefreshingAi: Boolean = false,
    val aiBriefingError: String? = null,
    val copiedScamId: String? = null
)
