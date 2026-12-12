
package com.app.scamsenseai.domain.usecase.history

import com.app.scamsenseai.domain.model.ScanHistory
import com.app.scamsenseai.domain.repository.ScanHistoryRepository
import javax.inject.Inject

class SaveScanUseCase @Inject constructor(
    private val repository: ScanHistoryRepository
) {
    suspend operator fun invoke(
        scan: ScanHistory
    ): Long {
        require(scan.riskScore in 0..100) {
            "Risk score must be between 0 and 100"
        }

        return repository.saveScan(scan)
    }
}
