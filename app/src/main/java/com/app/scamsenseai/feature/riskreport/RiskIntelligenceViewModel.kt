package com.app.scamsenseai.feature.riskreport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.scamsenseai.domain.usecase.history.ObserveScanHistoryUseCase
import com.app.scamsenseai.domain.usecase.riskreport.GenerateRiskIntelligenceUseCase
import com.app.scamsenseai.domain.usecase.riskreport.RiskPortfolioCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class RiskIntelligenceViewModel @Inject constructor(
    private val observeScanHistoryUseCase: ObserveScanHistoryUseCase,
    private val generateRiskIntelligenceUseCase: GenerateRiskIntelligenceUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RiskIntelligenceUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observePortfolio()
    }

    private fun observePortfolio() {
        viewModelScope.launch {
            observeScanHistoryUseCase()
                .catch { throwable ->
                    if (throwable is CancellationException) throw throwable
                }
                .collect { scans ->
                    val summary = RiskPortfolioCalculator.summarize(scans)
                    _uiState.update { it.copy(portfolio = summary) }
                }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update {
            it.copy(
                query = query,
                validationError = null,
                aiUnavailable = false,
                aiError = null
            )
        }
    }

    fun onSelectTopic(topicQuery: String) {
        _uiState.update {
            it.copy(
                query = topicQuery,
                validationError = null,
                aiUnavailable = false,
                aiError = null
            )
        }
        analyzeQuery()
    }

    fun togglePlaybookExpanded(playbookId: String) {
        _uiState.update {
            it.copy(
                expandedPlaybookId = if (it.expandedPlaybookId == playbookId) null else playbookId
            )
        }
    }

    fun analyzePortfolioTrends() {
        val trendPrompt = "Analyze my recent scan history trends and summarize my main fraud risks and protection priorities."
        _uiState.update {
            it.copy(
                query = trendPrompt,
                validationError = null,
                aiUnavailable = false,
                aiError = null
            )
        }
        analyzeQuery()
    }

    fun analyzeQuery() {
        val current = _uiState.value
        val cleaned = current.query.trim()

        if (cleaned.isEmpty()) {
            _uiState.update {
                it.copy(validationError = "Please enter a fraud indicator, tactic, or question.")
            }
            return
        }

        if (cleaned.length > 2000) {
            _uiState.update {
                it.copy(validationError = "Question cannot exceed 2,000 characters.")
            }
            return
        }

        if (current.isGenerating) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isGenerating = true,
                    report = null,
                    validationError = null,
                    aiUnavailable = false,
                    aiError = null
                )
            }

            try {
                val report = generateRiskIntelligenceUseCase(
                    query = cleaned,
                    portfolio = _uiState.value.portfolio
                )

                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        report = report
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: IllegalArgumentException) {
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        validationError = exception.message ?: "Invalid question"
                    )
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        report = null,
                        aiUnavailable = true,
                        aiError = exception.message?.takeIf { msg -> msg.isNotBlank() }
                            ?: "AI Risk Intelligence is currently unavailable. You can retry or view the offline guide."
                    )
                }
            }
        }
    }

    fun generateOfflineReport() {
        val current = _uiState.value
        val report = generateRiskIntelligenceUseCase.generateLocally(
            query = current.query,
            portfolio = current.portfolio
        )
        _uiState.update {
            it.copy(
                isGenerating = false,
                report = report,
                aiUnavailable = false,
                aiError = null,
                validationError = null
            )
        }
    }

    fun clearReport() {
        _uiState.update {
            it.copy(
                query = "",
                report = null,
                validationError = null,
                aiUnavailable = false,
                aiError = null
            )
        }
    }
}
