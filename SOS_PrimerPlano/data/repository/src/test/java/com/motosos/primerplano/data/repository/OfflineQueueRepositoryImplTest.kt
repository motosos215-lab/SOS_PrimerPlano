package com.motosos.driver.data.repository

import com.motosos.driver.core.security.crypto.CryptoManager
import com.motosos.driver.core.security.crypto.EncryptionResult
import com.motosos.driver.domain.offline.QueuedEventType
import com.motosos.driver.domain.offline.QueuedStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineQueueRepositoryImplTest {

    @Test
    fun `enqueue encrypts the payload`() = runTest {
        val repo = OfflineQueueRepositoryImpl(FakeCryptoManager())

        val queued = repo.enqueue("evt-1", QueuedEventType.TripStarted, "payload-sensible")

        assertTrue(queued.payload != "payload-sensible")
        assertEquals(1, repo.size())
    }

    @Test
    fun `enqueue is idempotent by event id`() = runTest {
        val repo = OfflineQueueRepositoryImpl(FakeCryptoManager())

        val first = repo.enqueue("evt-1", QueuedEventType.TripStarted, "a")
        val second = repo.enqueue("evt-1", QueuedEventType.TripStarted, "b")

        assertEquals(first.eventId, second.eventId)
        assertEquals(1, repo.size())
        assertEquals(first.payload, second.payload)
    }

    @Test
    fun `enqueue rejects blank event ids`() = runTest {
        val repo = OfflineQueueRepositoryImpl(FakeCryptoManager())

        try {
            repo.enqueue("  ", QueuedEventType.TripStarted, "a")
            org.junit.Assert.fail("deberia lanzar IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(true)
        }
    }

    @Test
    fun `markSending transitions pending to sending`() = runTest {
        val repo = OfflineQueueRepositoryImpl(FakeCryptoManager())
        repo.enqueue("evt-1", QueuedEventType.LocationUpdate, "{}")

        val sending = repo.markSending("evt-1")

        assertNotNull(sending)
        assertEquals(QueuedStatus.Sending, sending?.status)
    }

    @Test
    fun `markSending returns null for sent events`() = runTest {
        val repo = OfflineQueueRepositoryImpl(FakeCryptoManager())
        repo.enqueue("evt-1", QueuedEventType.LocationUpdate, "{}")
        repo.markSent("evt-1")

        assertNull(repo.markSending("evt-1"))
    }

    @Test
    fun `markSent sets status and increments attempts`() = runTest {
        val repo = OfflineQueueRepositoryImpl(FakeCryptoManager())
        repo.enqueue("evt-1", QueuedEventType.LocationUpdate, "{}")

        assertTrue(repo.markSent("evt-1"))

        val sent = repo.observeAll().first().first()
        assertEquals(QueuedStatus.Sent, sent.status)
        assertEquals(1, sent.attempts)
    }

    @Test
    fun `markFailed sets failed and increments attempts`() = runTest {
        val repo = OfflineQueueRepositoryImpl(FakeCryptoManager())
        repo.enqueue("evt-1", QueuedEventType.LocationUpdate, "{}")

        val failed = repo.markFailed("evt-1")

        assertEquals(QueuedStatus.Failed, failed?.status)
        assertEquals(1, failed?.attempts)
    }

    @Test
    fun `observePending only exposes pending events`() = runTest {
        val repo = OfflineQueueRepositoryImpl(FakeCryptoManager())
        repo.enqueue("evt-1", QueuedEventType.LocationUpdate, "{}")
        repo.enqueue("evt-2", QueuedEventType.TripStarted, "{}")
        repo.markSent("evt-1")

        val pending = repo.observePending().first()

        assertEquals(listOf("evt-2"), pending.map { it.eventId })
    }

    @Test
    fun `remove deletes the event`() = runTest {
        val repo = OfflineQueueRepositoryImpl(FakeCryptoManager())
        repo.enqueue("evt-1", QueuedEventType.LocationUpdate, "{}")

        assertTrue(repo.remove("evt-1"))
        assertFalse(repo.remove("evt-1"))
        assertEquals(0, repo.size())
    }

    @Test
    fun `clearSent removes only sent events`() = runTest {
        val repo = OfflineQueueRepositoryImpl(FakeCryptoManager())
        repo.enqueue("evt-1", QueuedEventType.LocationUpdate, "{}")
        repo.enqueue("evt-2", QueuedEventType.TripStarted, "{}")
        repo.markSent("evt-1")

        val cleared = repo.clearSent()

        assertEquals(1, cleared)
        assertEquals(listOf("evt-2"), repo.observeAll().first().map { it.eventId })
    }

    @Test
    fun `payload decrypts back to the original`() = runTest {
        val repo = OfflineQueueRepositoryImpl(FakeCryptoManager())
        val queued = repo.enqueue("evt-1", QueuedEventType.IncidentCreated, "lat=19.4,lng=-99.1")

        assertEquals("lat=19.4,lng=-99.1", repo.decryptPayload(queued))
    }

    private class FakeCryptoManager : CryptoManager {
        override suspend fun encrypt(plainText: String): EncryptionResult =
            EncryptionResult(cipherText = plainText.reversed(), initializationVector = "iv-1")

        override suspend fun decrypt(result: EncryptionResult): String =
            result.cipherText.reversed()
    }
}
