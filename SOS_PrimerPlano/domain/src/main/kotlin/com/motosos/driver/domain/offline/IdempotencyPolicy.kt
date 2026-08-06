package com.motosos.driver.domain.offline

object IdempotencyPolicy {
    fun shouldEnqueue(existing: QueuedEvent?): Boolean = existing == null

    fun wasAlreadyProcessed(existing: QueuedEvent?): Boolean =
        existing?.status == QueuedStatus.Sent

    fun hasPendingAttempt(existing: QueuedEvent?): Boolean =
        existing?.status == QueuedStatus.Pending ||
            existing?.status == QueuedStatus.Sending ||
            existing?.status == QueuedStatus.Failed
}
