package com.app.scamsenseai.data.repository


import com.app.scamsenseai.data.local.dao.ScanHistoryDao
import com.app.scamsenseai.data.mapper.toDomain
import com.app.scamsenseai.data.mapper.toEntity
import com.app.scamsenseai.domain.model.ScanHistory
import com.app.scamsenseai.domain.repository.ScanHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ScanHistoryRepositoryImpl @Inject constructor(
    private val scanHistoryDao: ScanHistoryDao
) : ScanHistoryRepository {

    override suspend fun saveScan(
        scan: ScanHistory
    ): Long {
        return scanHistoryDao.insertScan(
            scan.toEntity()
        )
    }

    override fun observeAllScans(): Flow<List<ScanHistory>> {
        return scanHistoryDao.observeAllScans()
            .map { entities ->
                entities.map { it.toDomain() }
            }
    }

    override suspend fun getScanById(
        id: Long
    ): ScanHistory? {
        return scanHistoryDao.getScanById(id)?.toDomain()
    }

    override suspend fun deleteScan(id: Long) {
        scanHistoryDao.deleteScan(id)
    }

    override suspend fun deleteAllScans() {
        scanHistoryDao.deleteAllScans()
    }

    override fun observeScanCount(): Flow<Int> {
        return scanHistoryDao.observeScanCount()
    }
}
