package com.motosos.driver.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class ReportIncidentRequestDto(
    val type: String,
    val severity: String,
    val latitude: Double?,
    val longitude: Double?,
    val accuracyMeters: Float?,
    val occurredAt: Long,
)
