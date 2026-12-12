
package com.app.scamsenseai.data.remote.ai

import com.app.scamsenseai.data.local.ai.dao.AIHealthDao
import com.app.scamsenseai.data.local.ai.entity.AIHealthErrorEntity
import com.app.scamsenseai.data.local.ai.entity.AIModelHealthEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AIHealthMonitor @Inject constructor(
    private val healthDao: AIHealthDao
) {

    private val monitorScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // ----------------------------------
    // Persistent Model Health
    // ----------------------------------

    val modelHealth: StateFlow<Map<String, ModelHealth>> =
        healthDao.observeModelHealth()
            .map { entities ->
                entities.associate { entity ->
                    entity.modelName to entity.toModelHealth()
                }
            }
            .stateIn(
                scope = monitorScope,
                started = SharingStarted.Eagerly,
                initialValue = emptyMap()
            )

    // ----------------------------------
    // Service Health
    // ----------------------------------

    private val _serviceHealth =
        MutableStateFlow(AIServiceHealth())

    val serviceHealth: StateFlow<AIServiceHealth> =
        combine(
            _serviceHealth,
            healthDao.observeRecentErrors()
        ) { service, errors ->

            service.copy(
                errorHistory = errors.map { entity ->
                    AIHealthError(
                        code = entity.code,
                        message = entity.message,
                        timestamp = entity.timestamp,
                        model = entity.model
                    )
                }
            )

        }.stateIn(
            scope = monitorScope,
            started = SharingStarted.Eagerly,
            initialValue = AIServiceHealth()
        )

    // ----------------------------------
    // Record Model Success
    // ----------------------------------

    suspend fun recordSuccess(
        model: String,
        latencyMs: Long
    ) {

        val previous = healthDao.getModelHealth(model)
            ?: AIModelHealthEntity(modelName = model)

        val newSuccessCount =
            previous.successfulRequests + 1

        val newAverage = (
                previous.averageLatencyMs.toDouble() *
                        previous.successfulRequests +
                        latencyMs
                ) / newSuccessCount

        val updated = previous.copy(
            totalRequests = previous.totalRequests + 1,
            successfulRequests = newSuccessCount,
            consecutiveFailures = 0,
            lastLatencyMs = latencyMs,
            averageLatencyMs = newAverage.toLong(),
            lastSuccessAt = System.currentTimeMillis(),
            lastErrorCode = null,
            isAvailable = true,
            lastCheckedAt = System.currentTimeMillis()
        )

        healthDao.upsertModelHealth(updated)
    }

    // ----------------------------------
    // Record Model Failure
    // ----------------------------------

    suspend fun recordFailure(
        model: String,
        latencyMs: Long,
        errorCode: String
    ) {

        val now = System.currentTimeMillis()

        val previous = healthDao.getModelHealth(model)
            ?: AIModelHealthEntity(modelName = model)

        val updated = previous.copy(
            totalRequests = previous.totalRequests + 1,
            failedRequests = previous.failedRequests + 1,
            consecutiveFailures =
                previous.consecutiveFailures + 1,
            lastLatencyMs = latencyMs,
            lastFailureAt = now,
            lastErrorCode = errorCode,
            isAvailable = false,
            lastCheckedAt = now
        )

        healthDao.upsertModelHealth(updated)

        healthDao.insertError(
            AIHealthErrorEntity(
                code = errorCode,
                message = "Gemini request failed: $errorCode",
                timestamp = now,
                model = model
            )
        )
    }

    // ----------------------------------
    // Health Check Started
    // ----------------------------------

    fun setHealthChecking() {
        _serviceHealth.value =
            _serviceHealth.value.copy(
                isChecking = true
            )
    }

    // ----------------------------------
    // Health Check Success
    // ----------------------------------

    suspend fun recordHealthSuccess(
        latencyMs: Long,
        model: String? = null
    ) {

        val now = System.currentTimeMillis()

        _serviceHealth.value =
            _serviceHealth.value.copy(
                isChecking = false,
                isAvailable = true,
                responseTimeMs = latencyMs,
                lastCheckedAt = now,
                lastSuccessAt = now,
                lastErrorCode = null,
                lastErrorMessage = null
            )

        if (model != null) {
            updateModelAvailability(
                model = model,
                isAvailable = true,
                latencyMs = latencyMs
            )
        }
    }

    // ----------------------------------
    // Health Check Failure
    // ----------------------------------

    suspend fun recordHealthFailure(
        latencyMs: Long,
        errorCode: String,
        errorMessage: String,
        model: String
    ) {

        val now = System.currentTimeMillis()

        _serviceHealth.value =
            _serviceHealth.value.copy(
                isChecking = false,
                isAvailable = false,
                responseTimeMs = latencyMs,
                lastCheckedAt = now,
                lastErrorCode = errorCode,
                lastErrorMessage = errorMessage.take(300)
            )

        updateModelAvailability(
            model = model,
            isAvailable = false,
            latencyMs = latencyMs,
            errorCode = errorCode
        )

        healthDao.insertError(
            AIHealthErrorEntity(
                code = errorCode,
                message = errorMessage.take(300),
                timestamp = now,
                model = model
            )
        )
    }

    // ----------------------------------
    // Update Model Availability
    // ----------------------------------

    suspend fun updateModelAvailability(
        model: String,
        isAvailable: Boolean,
        latencyMs: Long,
        errorCode: String? = null
    ) {

        val now = System.currentTimeMillis()

        val previous = healthDao.getModelHealth(model)
            ?: AIModelHealthEntity(modelName = model)

        val updated = previous.copy(
            isAvailable = isAvailable,
            lastCheckedAt = now,
            lastLatencyMs = latencyMs,
            lastErrorCode = if (isAvailable) {
                null
            } else {
                errorCode
            }
        )

        healthDao.upsertModelHealth(updated)
    }

    // ----------------------------------
// Aggregate Health Check Results
// ----------------------------------

    suspend fun recordHealthCheckResults(
        results: List<AIHealthCheckResult>
    ) {
        val now = System.currentTimeMillis()

        // Empty response handling
        if (results.isEmpty()) {
            _serviceHealth.value = _serviceHealth.value.copy(
                isChecking = false,
                isAvailable = false,
                lastCheckedAt = now,
                lastErrorCode = "EMPTY_HEALTH_RESULT",
                lastErrorMessage = "No Gemini model health results received."
            )
            return
        }

        // Update individual model availability
        results.forEach { result ->

            val model = result.modelName.ifBlank {
                "UNKNOWN_MODEL"
            }

            updateModelAvailability(
                model = model,
                isAvailable = result.isSuccess,
                latencyMs = result.latencyMs,
                errorCode = result.errorCode
            )

            // Save individual model failures
            if (!result.isSuccess) {
                healthDao.insertError(
                    AIHealthErrorEntity(
                        code = result.errorCode ?: "UNKNOWN",
                        message = (
                                result.errorMessage
                                    ?: "Gemini model health check failed."
                                ).take(300),
                        timestamp = now,
                        model = model
                    )
                )
            }
        }

        // Overall service is available if ANY model succeeds
        val successfulResult = results.firstOrNull {
            it.isSuccess
        }

        if (successfulResult != null) {

            _serviceHealth.value = _serviceHealth.value.copy(
                isChecking = false,
                isAvailable = true,
                responseTimeMs = successfulResult.latencyMs,
                lastCheckedAt = now,
                lastSuccessAt = now,
                lastErrorCode = null,
                lastErrorMessage = null
            )

        } else {

            val failedResult = results.first()

            _serviceHealth.value = _serviceHealth.value.copy(
                isChecking = false,
                isAvailable = false,
                responseTimeMs = failedResult.latencyMs,
                lastCheckedAt = now,
                lastErrorCode = failedResult.errorCode ?: "UNKNOWN",
                lastErrorMessage = (
                        failedResult.errorMessage
                            ?: "All Gemini models are unavailable."
                        ).take(300)
            )
        }
    }

    // ----------------------------------
// Clear Persistent Error History
// ----------------------------------

    suspend fun clearErrorHistory() {
        healthDao.clearErrorHistory()
    }
}

// ----------------------------------
// Entity -> Domain Mapper
// ----------------------------------

private fun AIModelHealthEntity.toModelHealth(): ModelHealth {

    return ModelHealth(
        modelName = modelName,
        totalRequests = totalRequests,
        successfulRequests = successfulRequests,
        failedRequests = failedRequests,
        consecutiveFailures = consecutiveFailures,
        lastLatencyMs = lastLatencyMs,
        averageLatencyMs = averageLatencyMs,
        lastSuccessAt = lastSuccessAt,
        lastFailureAt = lastFailureAt,
        lastErrorCode = lastErrorCode,
        isAvailable = isAvailable
    )
}


