package com.app.scamsenseai.feature.ai_health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.scamsenseai.data.remote.ai.AIHealthMonitor
import com.app.scamsenseai.data.remote.ai.AIHealthRepository
import com.app.scamsenseai.data.remote.ai.AIServiceHealth
import com.app.scamsenseai.data.remote.ai.GeminiModelConfig
import com.app.scamsenseai.data.remote.ai.ModelHealth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AIHealthViewModel @Inject constructor(
    private val healthMonitor: AIHealthMonitor,
    private val healthRepository: AIHealthRepository
) : ViewModel() {

    val modelHealth: StateFlow<Map<String, ModelHealth>> =
        healthMonitor.modelHealth

    val serviceHealth: StateFlow<AIServiceHealth> =
        healthMonitor.serviceHealth

    fun refreshHealth() {

        if (serviceHealth.value.isChecking) return

        viewModelScope.launch {

            healthMonitor.setHealthChecking()

            try {

                val results = healthRepository.checkHealth()

                healthMonitor.recordHealthCheckResults(results)

            } catch (exception: CancellationException) {

                throw exception

            } catch (exception: Exception) {

                healthMonitor.recordHealthFailure(
                    latencyMs = 0L,
                    errorCode = "HEALTH_CHECK_ERROR",
                    errorMessage = exception.message
                        ?: "Unexpected health check error",
                    model = GeminiModelConfig.PRIMARY_MODEL
                )
            }
        }
    }

    fun clearErrorHistory() {
        viewModelScope.launch {
            healthMonitor.clearErrorHistory()
        }
    }
}