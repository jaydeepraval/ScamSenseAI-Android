package com.app.scamsenseai.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.app.scamsenseai.data.local.entity.ScanHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScan(
        scan: ScanHistoryEntity
    ): Long

    @Query(
        "SELECT * FROM scan_history ORDER BY scannedAt DESC"
    )
    fun observeAllScans(): Flow<List<ScanHistoryEntity>>

    @Query(
        "SELECT * FROM scan_history WHERE id = :scanId LIMIT 1"
    )
    suspend fun getScanById(
        scanId: Long
    ): ScanHistoryEntity?

    @Query(
        "DELETE FROM scan_history WHERE id = :scanId"
    )
    suspend fun deleteScan(
        scanId: Long
    )

    @Query("DELETE FROM scan_history")
    suspend fun deleteAllScans()

    @Query("SELECT COUNT(*) FROM scan_history")
    fun observeScanCount(): Flow<Int>
}