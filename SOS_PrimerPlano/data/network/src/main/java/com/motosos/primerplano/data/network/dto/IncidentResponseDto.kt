package com.motosos.driver.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class IncidentResponseDto(
    val id: String,
    val tripId: String,
    val type: String,
    val severity: String,
    val status: String,
    val response: String = "none",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracyMeters: Float? = null,
    val occurredAt: Long,
)
