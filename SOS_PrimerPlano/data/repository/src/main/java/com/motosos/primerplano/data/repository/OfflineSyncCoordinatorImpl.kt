package com.motosos.driver.data.repository

import com.motosos.driver.domain.offline.QueuedEvent
import com.motosos.driver.domain.offline.QueuedStatus
import com.motosos.driver.domain.repository.OfflineQueueRepository
import com.motosos.driver.domain.sync.OfflineSyncCoordinator
import com.motosos.driver.domain.sync.QueuedEventSender
import com.motosos.driver.domain.sync.RetryPolicy
import com.motosos.driver.domain.sync.SyncResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first

class OfflineSyncCoordinatorImpl(
    private val queue: OfflineQueueRepository,
    private val sender: QueuedEventSender,
    private val retryPolicy: RetryPolicy = RetryPolicy(),
    private val initialNetworkAvailable: Boolean = true,
) : OfflineSyncCoordinator {

    private val networkAvailable = MutableStateFlow(initialNetworkAvailable)

    override fun observeNetworkAvailable(): Flow<Boolean> = networkAvailable.asStateFlow()

    override fun setNetworkAvailable(available: Boolean) {
        networkAvailable.value = available
    }

    override suspend fun syncNow(): SyncResult {
        if (!networkAvailable.value) {
            return SyncResult(skipped = queue.observePending().first().size)
        }
        var sent = 0
        var failed = 0
        var skipped = 0
        for (event in queue.observeAll().first()) {
            when (event.status) {
                QueuedStatus.Pending -> {
                    if (deliver(event)) sent++ else failed++
                }

                QueuedStatus.Failed -> {
                    if (retryPolicy.canRetry(event.attempts)) {
                        if (deliver(event)) sent++ else failed++
                    } else {
                        skipped++
                    }
                }

                QueuedStatus.Sending,
                QueuedStatus.Sent,
                -> skipped++
            }
        }
        return SyncResult(sent = sent, failed = failed, skipped = skipped)
    }

    private suspend fun deliver(event: QueuedEvent): Boolean {
        if (queue.markSending(event.eventId) == null) return false
        val payload = queue.payloadFor(event.eventId)
        if (payload == null) {
            queue.markFailed(event.eventId)
            return false
        }
        return if (sender.send(event.eventId, event.type, payload)) {
            queue.markSent(event.eventId)
        } else {
            queue.markFailed(event.eventId)
            false
        }
    }
}
