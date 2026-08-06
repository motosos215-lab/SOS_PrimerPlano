package com.motosos.driver.data.repository

import com.motosos.driver.core.security.crypto.CryptoManager
import com.motosos.driver.core.security.crypto.EncryptionResult
import com.motosos.driver.domain.offline.IdempotencyPolicy
import com.motosos.driver.domain.offline.QueuedEvent
import com.motosos.driver.domain.offline.QueuedEventType
import com.motosos.driver.domain.offline.QueuedStatus
import com.motosos.driver.domain.repository.OfflineQueueRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class OfflineQueueRepositoryImpl(
    private val cryptoManager: CryptoManager,
    private val clock: () -> Long = System::currentTimeMillis,
) : OfflineQueueRepository {

    private val events = MutableStateFlow<List<QueuedEvent>>(emptyList())

    override fun observePending(): Flow<List<QueuedEvent>> = events.asStateFlow()
        .map { list -> list.filter { it.status == QueuedStatus.Pending } }

    override fun observeAll(): Flow<List<QueuedEvent>> = events.asStateFlow()

    override suspend fun enqueue(
        eventId: String,
        type: QueuedEventType,
        plainPayload: String,
    ): QueuedEvent {
        val normalized = eventId.trim()
        require(normalized.isNotBlank()) { "El id del evento no puede estar vacio" }
        val existing = events.value.firstOrNull { it.eventId == normalized }
        if (!IdempotencyPolicy.shouldEnqueue(existing)) return existing
            ?: error("Evento duplicado sin referencia")
        val encrypted = encryptPayload(plainPayload)
        val queued = QueuedEvent(
            eventId = normalized,
            type = type,
            payload = encrypted,
            createdAt = clock(),
        )
        events.update { it + queued }
        return queued
    }

    override suspend fun markSending(eventId: String): QueuedEvent? {
        val current = events.value.firstOrNull { it.eventId == eventId } ?: return null
        if (current.status == QueuedStatus.Sent) return null
        val sending = current.copy(status = QueuedStatus.Sending)
        events.update { list -> list.map { if (it.eventId == eventId) sending else it } }
        return sending
    }

    override suspend fun markSent(eventId: String): Boolean {
        val current = events.value.firstOrNull { it.eventId == eventId } ?: return false
        val sent = current.copy(status = QueuedStatus.Sent, attempts = current.attempts + 1)
        events.update { list -> list.map { if (it.eventId == eventId) sent else it } }
        return true
    }

    override suspend fun markFailed(eventId: String): QueuedEvent? {
        val current = events.value.firstOrNull { it.eventId == eventId } ?: return null
        val failed = current.copy(status = QueuedStatus.Failed, attempts = current.attempts + 1)
        events.update { list -> list.map { if (it.eventId == eventId) failed else it } }
        return failed
    }

    override suspend fun remove(eventId: String): Boolean {
        val exists = events.value.any { it.eventId == eventId }
        if (!exists) return false
        events.update { list -> list.filterNot { it.eventId == eventId } }
        return true
    }

    override suspend fun payloadFor(eventId: String): String? {
        val event = events.value.firstOrNull { it.eventId == eventId } ?: return null
        return try {
            decryptPayload(event)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun clearSent(): Int {
        val sent = events.value.filter { it.status == QueuedStatus.Sent }
        events.update { list -> list.filterNot { it.status == QueuedStatus.Sent } }
        return sent.size
    }

    override fun size(): Int = events.value.size

    suspend fun decryptPayload(event: QueuedEvent): String {
        val separator = event.payload.indexOf(SEPARATOR)
        require(separator > 0) { "Payload cifrado invalido" }
        val result = EncryptionResult(
            cipherText = event.payload.substring(separator + SEPARATOR.length),
            initializationVector = event.payload.substring(0, separator),
        )
        return cryptoManager.decrypt(result)
    }

    private suspend fun encryptPayload(plainText: String): String {
        val result = cryptoManager.encrypt(plainText)
        return result.initializationVector + SEPARATOR + result.cipherText
    }

    private companion object {
        const val SEPARATOR = "."
    }
}
