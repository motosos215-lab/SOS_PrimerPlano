package com.motosos.driver.domain.audit

enum class AuditAction {
    AccountCreated,
    ProfileUpdated,
    ContactAdded,
    InvitationSent,
    DeviceLinked,
    TripStarted,
    IncidentCreated,
    AlertCancelled,
    ReceiptConfirmed,
    CaseClosed,
    PlanChanged,
}

data class AuditLogEntry(
    val id: String,
    val action: AuditAction,
    val entityId: String? = null,
    val actorId: String? = null,
    val timestamp: Long,
    val details: String? = null,
)
