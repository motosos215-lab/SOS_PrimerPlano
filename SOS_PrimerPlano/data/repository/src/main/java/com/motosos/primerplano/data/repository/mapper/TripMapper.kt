package com.motosos.driver.data.repository.mapper

import com.motosos.driver.data.network.dto.CreateTripRequestDto
import com.motosos.driver.data.network.dto.FinalizeTripRequestDto
import com.motosos.driver.data.network.dto.IncidentResponseDto
import com.motosos.driver.data.network.dto.ReportIncidentRequestDto
import com.motosos.driver.data.network.dto.ResolveIncidentRequestDto
import com.motosos.driver.data.network.dto.TripResponseDto
import com.motosos.driver.domain.model.Incident
import com.motosos.driver.domain.model.IncidentSeverity
import com.motosos.driver.domain.model.IncidentStatus
import com.motosos.driver.domain.model.IncidentType
import com.motosos.driver.domain.model.Location
import com.motosos.driver.domain.model.Trip
import com.motosos.driver.domain.model.TripStatus
import com.motosos.driver.domain.model.UserResponse

fun Location?.toCreateTripRequest(startedAt: Long) = CreateTripRequestDto(
    latitude = this?.latitude,
    longitude = this?.longitude,
    accuracyMeters = this?.accuracyMeters,
    startedAt = startedAt,
)

fun Location?.toFinalizeTripRequest(
    distanceMeters: Double,
    durationSeconds: Long,
    finishedAt: Long,
) = FinalizeTripRequestDto(
    latitude = this?.latitude,
    longitude = this?.longitude,
    accuracyMeters = this?.accuracyMeters,
    distanceMeters = distanceMeters,
    durationSeconds = durationSeconds,
    finishedAt = finishedAt,
)

fun Location?.toReportIncidentRequest(
    type: IncidentType,
    severity: IncidentSeverity,
    occurredAt: Long,
) = ReportIncidentRequestDto(
    type = type.toApiString(),
    severity = severity.toApiString(),
    latitude = this?.latitude,
    longitude = this?.longitude,
    accuracyMeters = this?.accuracyMeters,
    occurredAt = occurredAt,
)

fun UserResponse.toResolveIncidentRequest() = ResolveIncidentRequestDto(
    response = when (this) {
        UserResponse.ImOk -> "im_ok"
        UserResponse.NeedHelp -> "need_help"
        UserResponse.None -> "none"
    },
)

fun TripResponseDto.toDomain() = Trip(
    id = id,
    startedAt = startedAt,
    finishedAt = finishedAt,
    distanceMeters = distanceMeters,
    status = if (status.lowercase() == "active") TripStatus.Active else TripStatus.Finished,
)

fun IncidentResponseDto.toDomain() = Incident(
    id = id,
    tripId = tripId,
    type = when (type.lowercase()) {
        "manual_sos" -> IncidentType.ManualSos
        else -> IncidentType.PossibleAccident
    },
    severity = when (severity.lowercase()) {
        "critical" -> IncidentSeverity.Critical
        "medium" -> IncidentSeverity.Medium
        else -> IncidentSeverity.Low
    },
    location = Location(latitude = latitude ?: 0.0, longitude = longitude ?: 0.0, accuracyMeters = accuracyMeters)
        .takeIf { latitude != null && longitude != null },
    occurredAt = occurredAt,
    status = when (status.lowercase()) {
        "confirmed" -> IncidentStatus.Confirmed
        "cancelled" -> IncidentStatus.Cancelled
        else -> IncidentStatus.Detected
    },
    userResponse = when (response.lowercase()) {
        "im_ok" -> UserResponse.ImOk
        "need_help" -> UserResponse.NeedHelp
        else -> UserResponse.None
    },
)

fun IncidentType.toApiString(): String = when (this) {
    IncidentType.PossibleAccident -> "possible_accident"
    IncidentType.ManualSos -> "manual_sos"
}

fun IncidentSeverity.toApiString(): String = when (this) {
    IncidentSeverity.Low -> "low"
    IncidentSeverity.Medium -> "medium"
    IncidentSeverity.Critical -> "critical"
}
