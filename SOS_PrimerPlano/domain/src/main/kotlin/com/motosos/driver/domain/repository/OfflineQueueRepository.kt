package com.motosos.driver.domain.repository

import com.motosos.driver.domain.offline.QueuedEvent
import com.motosos.driver.domain.offline.QueuedEventType
import kotlinx.coroutines.flow.Flow

interface OfflineQueueRepository {
    fun observePending(): Flow<List<QueuedEvent>>

    fun observeAll(): Flow<List<QueuedEvent>>

    suspend fun enqueue(
        eventId: String,
        type: QueuedEventType,
        plainPayload: String,
    ): QueuedEvent

    suspend fun markSending(eventId: String): QueuedEvent?

    suspend fun markSent(eventId: String): Boolean

    suspend fun markFailed(eventId: String): QueuedEvent?

    suspend fun remove(eventId: String): Boolean

    suspend fun payloadFor(eventId: String): String?

    suspend fun clearSent(): Int

    fun size(): Int
}
