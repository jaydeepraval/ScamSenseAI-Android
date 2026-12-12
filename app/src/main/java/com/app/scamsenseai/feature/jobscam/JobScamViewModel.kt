package com.app.scamsenseai.feature.jobscam

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.scamsenseai.domain.model.JobAnalysis
import com.app.scamsenseai.domain.model.JobOfferInput
import com.app.scamsenseai.domain.model.ScanHistory
import com.app.scamsenseai.domain.usecase.history.SaveScanUseCase
import com.app.scamsenseai.domain.usecase.jobscam.AnalyzeJobOfferUseCase
import com.app.scamsenseai.domain.usecase.jobscam.JobScamHeuristicInspector
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class JobScamViewModel @Inject constructor(
    private val analyzeJobOfferUseCase: AnalyzeJobOfferUseCase,
    private val saveScanUseCase: SaveScanUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(JobScamUiState())
    val uiState = _uiState.asStateFlow()

    fun onJobDescriptionChange(text: String) {
        _uiState.update {
            it.copy(
                jobDescription = text,
                validationError = null,
                analysisError = null,
                analysisUnavailable = false
            )
        }
    }

    fun onCompanyNameChange(name: String) {
        _uiState.update {
            it.copy(companyName = name, validationError = null)
        }
    }

    fun onRecruiterContactChange(contact: String) {
        _uiState.update {
            it.copy(recruiterContact = contact, validationError = null)
        }
    }

    fun onJobUrlChange(url: String) {
        _uiState.update {
            it.copy(jobUrl = url, validationError = null)
        }
    }

    fun toggleOptionalFields() {
        _uiState.update {
            it.copy(showOptionalFields = !it.showOptionalFields)
        }
    }

    fun onPasteDescription(clipboardText: String) {
        val cleaned = clipboardText.trim()
        if (cleaned.isNotEmpty()) {
            onJobDescriptionChange(cleaned)
        }
    }

    fun onSelectSample(
        description: String,
        companyName: String,
        recruiterContact: String,
        jobUrl: String
    ) {
        _uiState.update {
            it.copy(
                jobDescription = description,
                companyName = companyName,
                recruiterContact = recruiterContact,
                jobUrl = jobUrl,
                showOptionalFields = companyName.isNotEmpty() || recruiterContact.isNotEmpty() || jobUrl.isNotEmpty(),
                validationError = null,
                analysisError = null,
                analysisUnavailable = false,
                analysis = null,
                historySaved = false,
                saveError = null
            )
        }
    }

    fun analyzeJobOffer() {
        val current = _uiState.value
        val input = JobOfferInput(
            jobDescription = current.jobDescription,
            companyName = current.companyName,
            recruiterContact = current.recruiterContact,
            jobUrl = current.jobUrl
        )

        val validated = try {
            JobScamHeuristicInspector.validateInput(input)
        } catch (exception: IllegalArgumentException) {
            _uiState.update {
                it.copy(validationError = exception.message ?: "Invalid job offer input")
            }
            return
        }

        if (current.isAnalyzing) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAnalyzing = true,
                    analysis = null,
                    validationError = null,
                    analysisError = null,
                    analysisUnavailable = false,
                    historySaved = false,
                    saveError = null
                )
            }

            try {
                val result = analyzeJobOfferUseCase(validated)

                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        analysis = result
                    )
                }

                saveResult(validated, result)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: IllegalArgumentException) {
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        validationError = exception.message ?: "Invalid job offer input"
                    )
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        analysis = null,
                        analysisUnavailable = true,
                        analysisError = exception.message?.takeIf { msg -> msg.isNotBlank() }
                            ?: "AI job scam analysis is unavailable. You can retry or run an offline heuristic check."
                    )
                }
            }
        }
    }

    fun analyzeJobOfferLocally() {
        val current = _uiState.value
        val input = JobOfferInput(
            jobDescription = current.jobDescription,
            companyName = current.companyName,
            recruiterContact = current.recruiterContact,
            jobUrl = current.jobUrl
        )

        val localResult = try {
            analyzeJobOfferUseCase.analyzeLocally(input)
        } catch (exception: IllegalArgumentException) {
            _uiState.update {
                it.copy(validationError = exception.message ?: "Invalid job offer input")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAnalyzing = false,
                    analysis = localResult,
                    validationError = null,
                    analysisError = null,
                    analysisUnavailable = false,
                    historySaved = false,
                    saveError = null
                )
            }
            saveResult(input, localResult)
        }
    }

    private suspend fun saveResult(input: JobOfferInput, result: JobAnalysis) {
        val previewContent = buildString {
            if (input.companyName.isNotBlank()) {
                append("[")
                append(input.companyName.trim())
                append("] ")
            }
            append(input.jobDescription.trim())
        }

        try {
            saveScanUseCase(
                ScanHistory(
                    scanType = "JOB",
                    scannedContent = previewContent,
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
                jobDescription = "",
                companyName = "",
                recruiterContact = "",
                jobUrl = "",
                analysis = null,
                validationError = null,
                analysisError = null,
                analysisUnavailable = false,
                historySaved = false,
                saveError = null
            )
        }
    }
}
