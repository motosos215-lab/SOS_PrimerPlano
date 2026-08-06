package com.motosos.driver.domain.model

enum class IncidentType {
    PossibleAccident,
    ManualSos,
}

enum class IncidentSeverity {
    Low,
    Medium,
    Critical,
}

enum class IncidentStatus {
    Detected,
    Confirmed,
    Cancelled,
}

enum class UserResponse {
    None,
    ImOk,
    NeedHelp,
}

data class Incident(
    val id: String,
    val tripId: String,
    val type: IncidentType,
    val severity: IncidentSeverity,
    val location: Location?,
    val occurredAt: Long,
    val status: IncidentStatus = IncidentStatus.Detected,
    val userResponse: UserResponse = UserResponse.None,
)
