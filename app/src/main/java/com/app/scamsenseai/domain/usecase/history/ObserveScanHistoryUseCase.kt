
package com.app.scamsenseai.domain.usecase.history

import com.app.scamsenseai.domain.model.ScanHistory
import com.app.scamsenseai.domain.repository.ScanHistoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveScanHistoryUseCase @Inject constructor(
    private val repository: ScanHistoryRepository
) {
    operator fun invoke(): Flow<List<ScanHistory>> {
        return repository.observeAllScans()
    }
}
