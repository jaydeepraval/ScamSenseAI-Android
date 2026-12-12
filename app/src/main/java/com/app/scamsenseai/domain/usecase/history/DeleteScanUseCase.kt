
package com.app.scamsenseai.domain.usecase.history

import com.app.scamsenseai.domain.repository.ScanHistoryRepository
import javax.inject.Inject

class DeleteScanUseCase @Inject constructor(
    private val repository: ScanHistoryRepository
) {
    suspend operator fun invoke(id: Long) {
        repository.deleteScan(id)
    }
}
