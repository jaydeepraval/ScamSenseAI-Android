package com.app.scamsenseai.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.scamsenseai.domain.model.ScanHistory
import com.app.scamsenseai.domain.usecase.history.DeleteAllScansUseCase
import com.app.scamsenseai.domain.usecase.history.DeleteScanUseCase
import com.app.scamsenseai.domain.usecase.history.HistoryRiskFilter
import com.app.scamsenseai.domain.usecase.history.HistoryScanFilterSort
import com.app.scamsenseai.domain.usecase.history.HistorySortOption
import com.app.scamsenseai.domain.usecase.history.HistoryTypeFilter
import com.app.scamsenseai.domain.usecase.history.ObserveScanHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val observeScanHistory: ObserveScanHistoryUseCase,
    private val deleteScan: DeleteScanUseCase,
    private val deleteAllScans: DeleteAllScansUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        observeHistory()
    }

    private fun observeHistory() {
        viewModelScope.launch {
            observeScanHistory()
                .onStart {
                    _uiState.update {
                        it.copy(
                            isLoading = true,
                            errorMessage = null
                        )
                    }
                }
                .catch { throwable ->
                    if (throwable is CancellationException) throw throwable

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message
                                ?: "Unable to load scan history"
                        )
                    }
                }
                .collect { scans ->
                    _uiState.update { current ->
                        current.copy(
                            scans = scans,
                            filteredScans = applyFilters(
                                scans = scans,
                                state = current
                            ),
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { current ->
            val updated = current.copy(searchQuery = query)
            updated.copy(
                filteredScans = applyFilters(updated.scans, updated)
            )
        }
    }

    fun onTypeFilterSelected(typeFilter: HistoryTypeFilter) {
        _uiState.update { current ->
            val updated = current.copy(typeFilter = typeFilter)
            updated.copy(
                filteredScans = applyFilters(updated.scans, updated)
            )
        }
    }

    fun onRiskFilterSelected(riskFilter: HistoryRiskFilter) {
        _uiState.update { current ->
            val updated = current.copy(riskFilter = riskFilter)
            updated.copy(
                filteredScans = applyFilters(updated.scans, updated)
            )
        }
    }

    fun onSortOptionSelected(sortOption: HistorySortOption) {
        _uiState.update { current ->
            val updated = current.copy(sortOption = sortOption)
            updated.copy(
                filteredScans = applyFilters(updated.scans, updated)
            )
        }
    }

    fun onResetFiltersAndSort() {
        _uiState.update { current ->
            val updated = current.copy(
                searchQuery = "",
                typeFilter = HistoryTypeFilter.ALL,
                riskFilter = HistoryRiskFilter.ALL,
                sortOption = HistorySortOption.NEWEST_FIRST
            )
            updated.copy(
                filteredScans = applyFilters(updated.scans, updated)
            )
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun onDeleteScan(id: Long) {
        viewModelScope.launch {
            try {
                deleteScan(id)
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception

                _uiState.update {
                    it.copy(errorMessage = "Unable to delete scan")
                }
            }
        }
    }

    fun onShowDeleteAllDialog() {
        _uiState.update {
            it.copy(showDeleteAllDialog = true)
        }
    }

    fun onDismissDeleteAllDialog() {
        _uiState.update {
            it.copy(showDeleteAllDialog = false)
        }
    }

    fun onDeleteAllScans() {
        viewModelScope.launch {
            try {
                deleteAllScans()
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception

                _uiState.update {
                    it.copy(errorMessage = "Unable to clear scan history")
                }
            } finally {
                _uiState.update {
                    it.copy(showDeleteAllDialog = false)
                }
            }
        }
    }

    private fun applyFilters(
        scans: List<ScanHistory>,
        state: HistoryUiState
    ): List<ScanHistory> {
        return HistoryScanFilterSort.apply(
            scans = scans,
            searchQuery = state.searchQuery,
            typeFilter = state.typeFilter,
            riskFilter = state.riskFilter,
            sortOption = state.sortOption
        )
    }
}
