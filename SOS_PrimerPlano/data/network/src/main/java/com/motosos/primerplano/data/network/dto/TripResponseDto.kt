package com.motosos.driver.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class TripResponseDto(
    val id: String,
    val status: String,
    val startedAt: Long,
    val finishedAt: Long? = null,
    val distanceMeters: Double = 0.0,
)
