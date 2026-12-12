
package com.app.scamsenseai.data.remote.ai

data class ModelHealth(
    val modelName: String,
    val totalRequests: Int = 0,
    val successfulRequests: Int = 0,
    val failedRequests: Int = 0,
    val consecutiveFailures: Int = 0,
    val lastLatencyMs: Long? = null,
    val averageLatencyMs: Long = 0L,
    val lastSuccessAt: Long? = null,
    val lastFailureAt: Long? = null,
    val lastErrorCode: String? = null,
    val isAvailable: Boolean? = null
) {
    val status: String
        get() = when {
            isAvailable == false -> "UNAVAILABLE"
            totalRequests == 0 && isAvailable == null -> "UNKNOWN"
            consecutiveFailures >= 3 -> "DEGRADED"
            consecutiveFailures > 0 -> "DEGRADED"
            isAvailable == true -> "HEALTHY"
            successfulRequests > 0 -> "HEALTHY"
            else -> "UNKNOWN"
        }
}

// Actual Gemini service health state
data class AIServiceHealth(
    val isChecking: Boolean = false,
    val isAvailable: Boolean? = null,
    val responseTimeMs: Long? = null,
    val lastCheckedAt: Long? = null,
    val lastSuccessAt: Long? = null,
    val lastErrorCode: String? = null,
    val lastErrorMessage: String? = null,
    val errorHistory: List<AIHealthError> = emptyList()
)

data class AIHealthError(
    val code: String,
    val message: String,
    val timestamp: Long,
    val model: String
)

// Result of an actual Gemini health request
data class AIHealthCheckResult(
    val isSuccess: Boolean,
    val latencyMs: Long,
    val errorCode: String? = null,
    val errorMessage: String? = null,
    val modelName: String = ""
)
