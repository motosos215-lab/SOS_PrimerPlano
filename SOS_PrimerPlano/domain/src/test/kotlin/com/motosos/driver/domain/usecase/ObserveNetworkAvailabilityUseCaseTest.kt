package com.motosos.driver.domain.usecase

import com.motosos.driver.domain.sync.OfflineSyncCoordinator
import com.motosos.driver.domain.sync.SyncResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveNetworkAvailabilityUseCaseTest {

    @Test
    fun `exposes the coordinator network state`() = runTest {
        val coordinator = FakeOfflineSyncCoordinator(networkAvailable = false)
        val useCase = ObserveNetworkAvailabilityUseCase(coordinator)

        assertEquals(false, useCase().first())

        coordinator.setNetworkAvailable(true)
        assertEquals(true, useCase().first())
    }

    private class FakeOfflineSyncCoordinator(
        networkAvailable: Boolean,
    ) : OfflineSyncCoordinator {
        private val network = MutableStateFlow(networkAvailable)

        override fun observeNetworkAvailable(): Flow<Boolean> = network

        override fun setNetworkAvailable(available: Boolean) {
            network.value = available
        }

        override suspend fun syncNow(): SyncResult = SyncResult()
    }
}
