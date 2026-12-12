package com.app.scamsenseai.feature.urlscanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.scamsenseai.domain.model.ScanHistory
import com.app.scamsenseai.domain.model.UrlAnalysis
import com.app.scamsenseai.domain.usecase.history.SaveScanUseCase
import com.app.scamsenseai.domain.usecase.urlscanner.AnalyzeUrlUseCase
import com.app.scamsenseai.domain.usecase.urlscanner.UrlHeuristicInspector
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class UrlScannerViewModel @Inject constructor(
    private val analyzeUrlUseCase: AnalyzeUrlUseCase,
    private val saveScanUseCase: SaveScanUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(UrlScannerUiState())
    val uiState = _uiState.asStateFlow()

    fun onUrlChange(url: String) {
        _uiState.update {
            it.copy(
                urlInput = url,
                validationError = null,
                scanError = null,
                analysisUnavailable = false
            )
        }
    }

    fun onPasteUrl(clipboardText: String) {
        val cleaned = clipboardText.trim()
        if (cleaned.isNotEmpty()) {
            onUrlChange(cleaned)
        }
    }

    fun onSelectSampleUrl(sampleUrl: String) {
        _uiState.update {
            it.copy(
                urlInput = sampleUrl,
                validationError = null,
                scanError = null,
                analysisUnavailable = false,
                analysis = null,
                historySaved = false,
                saveError = null
            )
        }
    }

    fun scanUrl() {
        val rawInput = _uiState.value.urlInput.trim()

        val inspection = try {
            UrlHeuristicInspector.inspect(rawInput)
        } catch (exception: IllegalArgumentException) {
            _uiState.update {
                it.copy(
                    validationError = exception.message ?: "Please enter a valid URL"
                )
            }
            return
        }

        if (_uiState.value.isScanning) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isScanning = true,
                    analysis = null,
                    validationError = null,
                    scanError = null,
                    analysisUnavailable = false,
                    historySaved = false,
                    saveError = null
                )
            }

            try {
                val result = analyzeUrlUseCase(inspection.originalUrl)

                _uiState.update {
                    it.copy(
                        isScanning = false,
                        analysis = result
                    )
                }

                saveResult(result)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: IllegalArgumentException) {
                _uiState.update {
                    it.copy(
                        isScanning = false,
                        validationError = exception.message ?: "Invalid URL"
                    )
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isScanning = false,
                        analysis = null,
                        analysisUnavailable = true,
                        scanError = exception.message?.takeIf { msg -> msg.isNotBlank() }
                            ?: "AI URL analysis is currently unavailable. You can retry or run an offline heuristic check."
                    )
                }
            }
        }
    }

    fun scanUrlLocally() {
        val rawInput = _uiState.value.urlInput.trim()

        val localResult = try {
            analyzeUrlUseCase.analyzeLocally(rawInput)
        } catch (exception: IllegalArgumentException) {
            _uiState.update {
                it.copy(
                    validationError = exception.message ?: "Please enter a valid URL"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isScanning = false,
                    analysis = localResult,
                    validationError = null,
                    scanError = null,
                    analysisUnavailable = false,
                    historySaved = false,
                    saveError = null
                )
            }
            saveResult(localResult)
        }
    }

    private suspend fun saveResult(result: UrlAnalysis) {
        try {
            saveScanUseCase(
                ScanHistory(
                    scanType = "URL",
                    scannedContent = result.normalizedUrl,
                    riskScore = result.riskScore,
                    riskLevel = result.riskLevel.name,
                    analysisSummary = result.summary,
                    scannedAt = result.analyzedAt
                )
            )
            _uiState.update {
                it.copy(historySaved = true)
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            _uiState.update {
                it.copy(
                    historySaved = false,
                    saveError = "Could not save scan to history."
                )
            }
        }
    }

    fun clearResult() {
        _uiState.update {
            it.copy(
                urlInput = "",
                analysis = null,
                validationError = null,
                scanError = null,
                analysisUnavailable = false,
                historySaved = false,
                saveError = null
            )
        }
    }
}
