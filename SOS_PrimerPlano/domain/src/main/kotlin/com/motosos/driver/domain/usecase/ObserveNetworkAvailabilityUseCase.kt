package com.motosos.driver.domain.usecase

import com.motosos.driver.domain.sync.OfflineSyncCoordinator
import kotlinx.coroutines.flow.Flow

class ObserveNetworkAvailabilityUseCase(
    private val coordinator: OfflineSyncCoordinator,
) {
    operator fun invoke(): Flow<Boolean> = coordinator.observeNetworkAvailable()
}
