package com.motosos.driver.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class FinalizeTripRequestDto(
    val latitude: Double?,
    val longitude: Double?,
    val accuracyMeters: Float?,
    val distanceMeters: Double,
    val durationSeconds: Long,
    val finishedAt: Long,
)
