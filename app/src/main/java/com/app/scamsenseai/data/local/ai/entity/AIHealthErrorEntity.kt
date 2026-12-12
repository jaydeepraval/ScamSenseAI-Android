
package com.app.scamsenseai.data.local.ai.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ai_health_errors")
data class AIHealthErrorEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val code: String,

    val message: String,

    val timestamp: Long,

    val model: String
)
