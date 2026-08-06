package com.motosos.driver.domain.usecase

import com.motosos.driver.domain.sync.OfflineSyncCoordinator
import com.motosos.driver.domain.sync.SyncResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SyncPendingEventsUseCaseTest {

    @Test
    fun `delegates sync to the coordinator`() = runTest {
        val coordinator = FakeOfflineSyncCoordinator(SyncResult(sent = 3, failed = 1, skipped = 2))
        val useCase = SyncPendingEventsUseCase(coordinator)

        val result = useCase()

        assertEquals(3, result.sent)
        assertEquals(1, result.failed)
        assertEquals(2, result.skipped)
        assertEquals(1, coordinator.syncCalls)
    }

    private class FakeOfflineSyncCoordinator(
        private val result: SyncResult,
    ) : OfflineSyncCoordinator {
        private val network = MutableStateFlow(true)
        var syncCalls = 0

        override fun observeNetworkAvailable(): Flow<Boolean> = network

        override fun setNetworkAvailable(available: Boolean) {
            network.value = available
        }

        override suspend fun syncNow(): SyncResult {
            syncCalls++
            return result
        }
    }
}
