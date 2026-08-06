package com.motosos.driver.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class EmergencyResponseDto(
    val id: String,
    val status: String,
)
