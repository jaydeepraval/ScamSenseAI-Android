package com.app.scamsenseai.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.scamsenseai.data.remote.ai.AIHealthMonitor
import com.app.scamsenseai.domain.repository.ScanHistoryRepository
import com.app.scamsenseai.domain.usecase.history.DeleteAllScansUseCase
import com.app.scamsenseai.domain.usecase.settings.ObserveSettingsUseCase
import com.app.scamsenseai.domain.usecase.settings.UpdateSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val observeSettingsUseCase: ObserveSettingsUseCase,
    private val updateSettingsUseCase: UpdateSettingsUseCase,
    private val scanHistoryRepository: ScanHistoryRepository,
    private val deleteAllScansUseCase: DeleteAllScansUseCase,
    private val aiHealthMonitor: AIHealthMonitor
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        observeState()
    }

    private fun observeState() {
        viewModelScope.launch {
            combine(
                observeSettingsUseCase(),
                scanHistoryRepository.observeScanCount(),
                aiHealthMonitor.serviceHealth
            ) { settings, scanCount, serviceHealth ->
                val statusLabel = when {
                    serviceHealth.isChecking -> "CHECKING"
                    serviceHealth.isAvailable == true -> "ONLINE"
                    serviceHealth.isAvailable == false -> "UNAVAILABLE"
                    else -> "NOT CHECKED"
                }

                Triple(settings, scanCount, serviceHealth to statusLabel)
            }.collect { (settings, scanCount, healthPair) ->
                val (serviceHealth, statusLabel) = healthPair
                _uiState.update { current ->
                    current.copy(
                        settings = settings,
                        savedScanCount = scanCount,
                        aiErrorCount = serviceHealth.errorHistory.size,
                        aiStatusLabel = statusLabel,
                        aiStatusAvailable = serviceHealth.isAvailable
                    )
                }
            }
        }
    }

    fun onRealTimeProtectionChange(enabled: Boolean) {
        viewModelScope.launch {
            updateSettingsUseCase.setRealTimeProtection(enabled)
        }
    }

    fun onCloudAiEngineChange(enabled: Boolean) {
        viewModelScope.launch {
            updateSettingsUseCase.setCloudAiEngine(enabled)
        }
    }

    fun onOfflineFallbackChange(enabled: Boolean) {
        viewModelScope.launch {
            updateSettingsUseCase.setOfflineFallback(enabled)
        }
    }

    fun onAutoSaveHistoryChange(enabled: Boolean) {
        viewModelScope.launch {
            updateSettingsUseCase.setAutoSaveHistory(enabled)
        }
    }

    fun onStrictLinkWarningsChange(enabled: Boolean) {
        viewModelScope.launch {
            updateSettingsUseCase.setStrictLinkWarnings(enabled)
        }
    }

    fun onShowClearHistoryDialog() {
        _uiState.update { it.copy(showClearHistoryDialog = true) }
    }

    fun onDismissClearHistoryDialog() {
        _uiState.update { it.copy(showClearHistoryDialog = false) }
    }

    fun onConfirmClearHistory() {
        viewModelScope.launch {
            try {
                deleteAllScansUseCase()
                _uiState.update {
                    it.copy(
                        showClearHistoryDialog = false,
                        statusMessage = "All scan history deleted."
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        showClearHistoryDialog = false,
                        statusMessage = "Unable to clear scan history."
                    )
                }
            }
        }
    }

    fun onShowClearAiLogsDialog() {
        _uiState.update { it.copy(showClearAiLogsDialog = true) }
    }

    fun onDismissClearAiLogsDialog() {
        _uiState.update { it.copy(showClearAiLogsDialog = false) }
    }

    fun onConfirmClearAiLogs() {
        viewModelScope.launch {
            try {
                aiHealthMonitor.clearErrorHistory()
                _uiState.update {
                    it.copy(
                        showClearAiLogsDialog = false,
                        statusMessage = "AI error logs cleared."
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        showClearAiLogsDialog = false,
                        statusMessage = "Unable to clear AI error logs."
                    )
                }
            }
        }
    }

    fun onShowResetSettingsDialog() {
        _uiState.update { it.copy(showResetSettingsDialog = true) }
    }

    fun onDismissResetSettingsDialog() {
        _uiState.update { it.copy(showResetSettingsDialog = false) }
    }

    fun onConfirmResetSettings() {
        viewModelScope.launch {
            try {
                updateSettingsUseCase.resetToDefaults()
                _uiState.update {
                    it.copy(
                        showResetSettingsDialog = false,
                        statusMessage = "Settings restored to defaults."
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        showResetSettingsDialog = false,
                        statusMessage = "Unable to reset settings."
                    )
                }
            }
        }
    }

    fun dismissStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
