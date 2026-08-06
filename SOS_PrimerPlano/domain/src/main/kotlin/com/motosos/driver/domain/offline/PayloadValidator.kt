package com.motosos.driver.domain.offline

sealed interface PayloadValidationResult {
    data object Valid : PayloadValidationResult
    data class Invalid(val reasons: List<String>) : PayloadValidationResult
}

object PayloadValidator {
    private val requiredFields: Map<QueuedEventType, List<String>> = mapOf(
        QueuedEventType.TripStarted to listOf("tripId", "startedAt"),
        QueuedEventType.LocationUpdate to listOf("tripId", "lat", "lng"),
        QueuedEventType.IncidentCreated to listOf("incidentId", "type", "severity", "timestamp"),
        QueuedEventType.FinalizeTrip to listOf("tripId", "finishedAt"),
        QueuedEventType.ReceiptConfirmed to listOf("incidentId", "confirmedBy", "confirmedAt"),
        QueuedEventType.CaseClosed to listOf("incidentId", "closedBy", "closedAt"),
        QueuedEventType.AlertCancelled to listOf("incidentId", "cancelledAt"),
    )

    fun validate(type: QueuedEventType, fields: Map<String, Any?>): PayloadValidationResult {
        val required = requiredFields[type].orEmpty()
        val missing = required.filter { key -> !fields.containsKey(key) || fields[key] == null }
        return if (missing.isEmpty()) {
            PayloadValidationResult.Valid
        } else {
            PayloadValidationResult.Invalid(missing.map { "Falta el campo '$it'" })
        }
    }

    fun requiresValidation(type: QueuedEventType): Boolean =
        requiredFields.containsKey(type)
}
