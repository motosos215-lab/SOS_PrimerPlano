package com.motosos.driver.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class TripStartedPayload(
    val tripId: String,
    val startedAt: Long,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracyMeters: Float? = null,
)

@Serializable
data class IncidentCreatedPayload(
    val incidentId: String,
    val tripId: String,
    val type: String,
    val severity: String,
    val timestamp: Long,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracyMeters: Float? = null,
)
