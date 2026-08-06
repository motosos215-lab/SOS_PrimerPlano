package com.motosos.driver.domain.model

enum class MonitorAlertStatus {
    New,
    Acknowledged,
    Closed,
}

data class MonitorAlert(
    val id: String,
    val tripId: String,
    val type: IncidentType,
    val severity: IncidentSeverity,
    val occurredAt: Long,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracyMeters: Float? = null,
    val driverName: String,
    val driverPhone: String? = null,
    val driverResponse: UserResponse = UserResponse.None,
    val status: MonitorAlertStatus = MonitorAlertStatus.New,
)
