package com.motosos.driver.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateTripRequestDto(
    val latitude: Double?,
    val longitude: Double?,
    val accuracyMeters: Float?,
    val startedAt: Long,
)
