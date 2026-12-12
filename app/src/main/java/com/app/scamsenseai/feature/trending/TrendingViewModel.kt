package com.app.scamsenseai.feature.trending

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.scamsenseai.domain.model.ScamTrendCategory
import com.app.scamsenseai.domain.usecase.trending.GetTrendingScamsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TrendingViewModel @Inject constructor(
    private val getTrendingScamsUseCase: GetTrendingScamsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrendingUiState())
    val uiState = _uiState.asStateFlow()

    fun onCategorySelected(category: ScamTrendCategory) {
        _uiState.update { state ->
            val filtered = getTrendingScamsUseCase.filter(category, state.searchQuery)
            state.copy(
                selectedCategory = category,
                scams = filtered,
                expandedScamId = filtered.firstOrNull()?.id,
                briefing = getTrendingScamsUseCase.getOfflineBriefing(category),
                aiBriefingError = null
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            val filtered = getTrendingScamsUseCase.filter(state.selectedCategory, query)
            state.copy(
                searchQuery = query,
                scams = filtered
            )
        }
    }

    fun onToggleExpand(scamId: String) {
        _uiState.update { state ->
            state.copy(
                expandedScamId = if (state.expandedScamId == scamId) null else scamId
            )
        }
    }

    fun onSampleCopied(scamId: String) {
        _uiState.update { it.copy(copiedScamId = scamId) }
    }

    fun refreshAiBriefing() {
        val current = _uiState.value
        if (current.isRefreshingAi) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRefreshingAi = true,
                    aiBriefingError = null
                )
            }

            try {
                val aiBriefing = getTrendingScamsUseCase.fetchAiBriefing(current.selectedCategory)
                _uiState.update {
                    it.copy(
                        isRefreshingAi = false,
                        briefing = aiBriefing,
                        aiBriefingError = null
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isRefreshingAi = false,
                        briefing = getTrendingScamsUseCase.getOfflineBriefing(current.selectedCategory),
                        aiBriefingError = exception.message?.takeIf { msg -> msg.isNotBlank() }
                            ?: "Live AI briefing unavailable; showing offline threat summary."
                    )
                }
            }
        }
    }
}
