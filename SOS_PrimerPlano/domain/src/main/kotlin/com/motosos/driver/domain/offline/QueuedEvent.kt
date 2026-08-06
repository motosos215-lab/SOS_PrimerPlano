package com.motosos.driver.domain.offline

enum class QueuedEventType {
    TripStarted,
    LocationUpdate,
    IncidentCreated,
    FinalizeTrip,
    ReceiptConfirmed,
    CaseClosed,
    AlertCancelled,
}

enum class QueuedStatus {
    Pending,
    Sending,
    Sent,
    Failed,
}

data class QueuedEvent(
    val eventId: String,
    val type: QueuedEventType,
    val payload: String,
    val createdAt: Long,
    val attempts: Int = 0,
    val status: QueuedStatus = QueuedStatus.Pending,
)
