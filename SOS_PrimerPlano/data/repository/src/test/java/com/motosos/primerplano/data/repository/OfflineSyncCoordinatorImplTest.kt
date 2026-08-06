package com.motosos.driver.data.repository

import com.motosos.driver.core.security.crypto.CryptoManager
import com.motosos.driver.core.security.crypto.EncryptionResult
import com.motosos.driver.domain.offline.QueuedEventType
import com.motosos.driver.domain.offline.QueuedStatus
import com.motosos.driver.domain.sync.QueuedEventSender
import com.motosos.driver.domain.sync.RetryPolicy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineSyncCoordinatorImplTest {

    @Test
    fun `sync while offline skips events without sending`() = runTest {
        var sends = 0
        val harness = harness(networkAvailable = false, onSend = { sends++; true })
        harness.queue.enqueue("evt-1", QueuedEventType.TripStarted, "{}")

        val result = harness.coordinator.syncNow()

        assertEquals(1, result.skipped)
        assertEquals(0, sends)
        val event = harness.queue.observeAll().first().first()
        assertEquals(QueuedStatus.Pending, event.status)
    }

    @Test
    fun `sync sends pending events and marks them sent`() = runTest {
        val sentIds = mutableListOf<String>()
        val harness = harness(onSend = { sentIds += it.eventId; true })
        harness.queue.enqueue("evt-1", QueuedEventType.TripStarted, "{}")
        harness.queue.enqueue("evt-2", QueuedEventType.TripStarted, "{}")

        val result = harness.coordinator.syncNow()

        assertEquals(2, result.sent)
        assertEquals(0, result.failed)
        assertEquals(listOf("evt-1", "evt-2"), sentIds)
        val statuses = harness.queue.observeAll().first().map { it.status }
        assertTrue(statuses.all { it == QueuedStatus.Sent })
    }

    @Test
    fun `failed send marks event as failed and increments attempts`() = runTest {
        val harness = harness(onSend = { false })
        harness.queue.enqueue("evt-1", QueuedEventType.TripStarted, "{}")

        val result = harness.coordinator.syncNow()

        assertEquals(1, result.failed)
        val event = harness.queue.observeAll().first().first()
        assertEquals(QueuedStatus.Failed, event.status)
        assertEquals(1, event.attempts)
    }

    @Test
    fun `retry succeeds after a failure`() = runTest {
        var failFirst = true
        val harness = harness(
            onSend = {
                val shouldFail = failFirst
                failFirst = false
                !shouldFail
            },
        )
        harness.queue.enqueue("evt-1", QueuedEventType.TripStarted, "{}")

        harness.coordinator.syncNow()
        val result = harness.coordinator.syncNow()

        assertEquals(1, result.sent)
        val event = harness.queue.observeAll().first().first()
        assertEquals(QueuedStatus.Sent, event.status)
        assertEquals(2, event.attempts)
    }

    @Test
    fun `event is skipped once max attempts is reached`() = runTest {
        val harness = harness(onSend = { false }, retryPolicy = RetryPolicy(maxAttempts = 2))
        harness.queue.enqueue("evt-1", QueuedEventType.TripStarted, "{}")

        val first = harness.coordinator.syncNow()
        val second = harness.coordinator.syncNow()
        val third = harness.coordinator.syncNow()

        assertEquals(1, first.failed)
        assertEquals(1, second.failed)
        assertEquals(1, third.skipped)
        val event = harness.queue.observeAll().first().first()
        assertEquals(QueuedStatus.Failed, event.status)
        assertEquals(2, event.attempts)
    }

    @Test
    fun `retry policy rejects invalid configs`() {
        try {
            RetryPolicy(maxAttempts = 0)
            org.junit.Assert.fail("deberia lanzar IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(true)
        }
        try {
            RetryPolicy(backoffMillis = -1L)
            org.junit.Assert.fail("deberia lanzar IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(true)
        }
    }

    @Test
    fun `network availability is observable and mutable`() = runTest {
        val harness = harness()

        assertTrue(harness.coordinator.observeNetworkAvailable().first())

        harness.coordinator.setNetworkAvailable(false)
        assertFalse(harness.coordinator.observeNetworkAvailable().first())

        harness.coordinator.setNetworkAvailable(true)
        assertTrue(harness.coordinator.observeNetworkAvailable().first())
    }

    private fun harness(
        networkAvailable: Boolean = true,
        retryPolicy: RetryPolicy = RetryPolicy(),
        onSend: (com.motosos.driver.domain.offline.QueuedEvent) -> Boolean = { true },
    ): Harness {
        val queue = OfflineQueueRepositoryImpl(FakeCryptoManager())
        val coordinator = OfflineSyncCoordinatorImpl(
            queue = queue,
            sender = QueuedEventSender { onSend(it) },
            retryPolicy = retryPolicy,
            initialNetworkAvailable = networkAvailable,
        )
        return Harness(queue = queue, coordinator = coordinator)
    }

    private class Harness(
        val queue: OfflineQueueRepositoryImpl,
        val coordinator: OfflineSyncCoordinatorImpl,
    )

    private class FakeCryptoManager : CryptoManager {
        override suspend fun encrypt(plainText: String): EncryptionResult =
            EncryptionResult(cipherText = plainText.reversed(), initializationVector = "iv-1")

        override suspend fun decrypt(result: EncryptionResult): String =
            result.cipherText.reversed()
    }
}
