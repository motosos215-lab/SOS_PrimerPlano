package com.motosos.driver.domain.usecase

import com.motosos.driver.domain.sync.OfflineSyncCoordinator
import com.motosos.driver.domain.sync.SyncResult

class SyncPendingEventsUseCase(
    private val coordinator: OfflineSyncCoordinator,
) {
    suspend operator fun invoke(): SyncResult = coordinator.syncNow()
}
