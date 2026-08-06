package com.motosos.driver.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class EmergencyRequestDto(
    val latitude: Double?,
    val longitude: Double?,
    val accuracyMeters: Float?,
)
