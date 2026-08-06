package com.motosos.driver.domain.model

enum class TripStatus {
    Active,
    Finished,
}

data class Trip(
    val id: String,
    val startedAt: Long,
    val finishedAt: Long? = null,
    val distanceMeters: Double = 0.0,
    val status: TripStatus = TripStatus.Active,
)
