
package com.app.scamsenseai.data.local.ai.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.app.scamsenseai.data.local.ai.entity.AIHealthErrorEntity
import com.app.scamsenseai.data.local.ai.entity.AIModelHealthEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AIHealthDao {

    // -----------------------------
    // Error History
    // -----------------------------

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertError(error: AIHealthErrorEntity)

    @Query("""
        SELECT * FROM ai_health_errors
        ORDER BY timestamp DESC
        LIMIT 50
    """)
    fun observeRecentErrors(): Flow<List<AIHealthErrorEntity>>

    @Query("""
        SELECT * FROM ai_health_errors
        ORDER BY timestamp DESC
    """)
    suspend fun getAllErrors(): List<AIHealthErrorEntity>

    @Query("DELETE FROM ai_health_errors WHERE timestamp < :cutoff")
    suspend fun deleteErrorsOlderThan(cutoff: Long)

    @Query("DELETE FROM ai_health_errors")
    suspend fun clearErrorHistory()


    // -----------------------------
    // Model Health
    // -----------------------------

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertModelHealth(
        model: AIModelHealthEntity
    )

    @Query("SELECT * FROM ai_model_health")
    fun observeModelHealth(): Flow<List<AIModelHealthEntity>>

    @Query("SELECT * FROM ai_model_health WHERE modelName = :modelName LIMIT 1")
    suspend fun getModelHealth(
        modelName: String
    ): AIModelHealthEntity?
}
