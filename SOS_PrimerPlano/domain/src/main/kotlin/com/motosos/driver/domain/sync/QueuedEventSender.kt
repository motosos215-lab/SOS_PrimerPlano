package com.motosos.driver.domain.sync

import com.motosos.driver.domain.offline.QueuedEvent

fun interface QueuedEventSender {
    suspend fun send(event: QueuedEvent): Boolean
}
