
package com.app.scamsenseai.domain.usecase.history

import com.app.scamsenseai.domain.repository.ScanHistoryRepository
import javax.inject.Inject

class DeleteAllScansUseCase @Inject constructor(
    private val repository: ScanHistoryRepository
) {
    suspend operator fun invoke() {
        repository.deleteAllScans()
    }
}
