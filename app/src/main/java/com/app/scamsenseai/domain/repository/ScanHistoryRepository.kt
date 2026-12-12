package com.app.scamsenseai.domain.repository

import com.app.scamsenseai.domain.model.ScanHistory
import kotlinx.coroutines.flow.Flow

interface ScanHistoryRepository {
    suspend fun saveScan(
        scan: ScanHistory
    ): Long

    fun observeAllScans(): Flow<List<ScanHistory>>

    suspend fun getScanById(
        id: Long
    ): ScanHistory?

    suspend fun deleteScan(
        id: Long
    )

    suspend fun deleteAllScans()

    fun observeScanCount(): Flow<Int>
}