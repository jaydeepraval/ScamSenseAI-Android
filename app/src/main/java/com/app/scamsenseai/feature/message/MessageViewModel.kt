
package com.app.scamsenseai.feature.message

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.scamsenseai.domain.model.ScanHistory
import com.app.scamsenseai.domain.usecase.history.AnalyzeMessageUseCase
import com.app.scamsenseai.domain.usecase.history.SaveScanUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class MessageViewModel @Inject constructor(
    private val analyzeMessageUseCase: AnalyzeMessageUseCase,
    private val saveScanUseCase: SaveScanUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MessageUiState()
    )

    val uiState = _uiState.asStateFlow()

    fun onMessageChange(message: String) {
        _uiState.update {
            it.copy(
                message = message,
                error = null
            )
        }
    }

    fun analyzeMessage() {

        val message = _uiState.value.message.trim()

        if (message.isEmpty()) {
            _uiState.update {
                it.copy(error = "Please enter a message")
            }
            return
        }

        if (message.length > 10000) {
            _uiState.update {
                it.copy(
                    error = "Message cannot exceed 10,000 characters"
                )
            }
            return
        }

        if (_uiState.value.isAnalyzing) return

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isAnalyzing = true,
                    analysis = null,
                    error = null,
                    historySaved = false,
                    saveError = null
                )
            }

            try {

                val result = analyzeMessageUseCase(message)

                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        analysis = result
                    )
                }

                saveResult(message, result)

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {

                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        analysis = null,
                        analysisUnavailable = false,
                        error = "Scam analysis is temporarily unavailable. Please try again."
                    )
                }
            }
        }
    }

    private suspend fun saveResult(
        message: String,
        result: com.app.scamsenseai.domain.model.MessageAnalysis
    ) {
        try {

            saveScanUseCase(
                ScanHistory(
                    scanType = "MESSAGE",
                    scannedContent = message,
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

        } catch (exception: Exception) {

            _uiState.update {
                it.copy(
                    isAnalyzing = false,
                    analysis = null,
                    analysisUnavailable = false,
                    error = "Scam analysis is temporarily unavailable. Please try again."
                )
            }
        }
    }

    fun clearResult() {
        _uiState.update {
            it.copy(
                analysis = null,
                error = null,
                saveError = null,
                historySaved = false,
                analysisUnavailable = false
            )
        }
    }
}
