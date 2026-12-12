
package com.app.scamsenseai.data.local.ai.mapper

import com.app.scamsenseai.data.local.ai.entity.AIHealthErrorEntity
import com.app.scamsenseai.data.local.ai.entity.AIModelHealthEntity
import com.app.scamsenseai.data.remote.ai.AIHealthError
import com.app.scamsenseai.data.remote.ai.ModelHealth

fun AIHealthErrorEntity.toDomain(): AIHealthError {
    return AIHealthError(
        code = code,
        message = message,
        timestamp = timestamp,
        model = model
    )
}

fun AIHealthError.toEntity(): AIHealthErrorEntity {
    return AIHealthErrorEntity(
        code = code,
        message = message,
        timestamp = timestamp,
        model = model
    )
}

fun AIModelHealthEntity.toDomain(): ModelHealth {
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
        lastErrorCode = lastErrorCode
    )
}

fun ModelHealth.toEntity(
    isAvailable: Boolean? = null,
    lastCheckedAt: Long? = null
): AIModelHealthEntity {
    return AIModelHealthEntity(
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
        lastCheckedAt = lastCheckedAt,
        isAvailable = isAvailable
    )
}
