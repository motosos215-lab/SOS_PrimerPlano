package com.motosos.driver.domain.sync

import com.motosos.driver.domain.offline.QueuedEventType

fun interface QueuedEventSender {
    suspend fun send(eventId: String, type: QueuedEventType, plainPayload: String): Boolean
}
