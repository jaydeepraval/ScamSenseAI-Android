package com.app.scamsenseai.feature.history

import com.app.scamsenseai.domain.model.ScanHistory
import com.app.scamsenseai.domain.usecase.history.HistoryRiskFilter
import com.app.scamsenseai.domain.usecase.history.HistorySortOption
import com.app.scamsenseai.domain.usecase.history.HistoryTypeFilter

data class HistoryUiState(
    val scans: List<ScanHistory> = emptyList(),
    val filteredScans: List<ScanHistory> = emptyList(),
    val searchQuery: String = "",
    val typeFilter: HistoryTypeFilter = HistoryTypeFilter.ALL,
    val riskFilter: HistoryRiskFilter = HistoryRiskFilter.ALL,
    val sortOption: HistorySortOption = HistorySortOption.NEWEST_FIRST,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val showDeleteAllDialog: Boolean = false
) {
    val hasActiveFilters: Boolean
        get() = typeFilter != HistoryTypeFilter.ALL || riskFilter != HistoryRiskFilter.ALL

    val hasCustomSort: Boolean
        get() = sortOption != HistorySortOption.NEWEST_FIRST
}
