
package com.app.scamsenseai.data.local.ai.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ai_model_health")
data class AIModelHealthEntity(

    @PrimaryKey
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

    val lastCheckedAt: Long? = null,

    val isAvailable: Boolean? = null
)
