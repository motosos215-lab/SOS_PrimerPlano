package com.motosos.driver.domain.model

data class TripStats(
    val tripId: String? = null,
    val durationSeconds: Long = 0,
    val speedKmh: Double = 0.0,
    val distanceMeters: Double = 0.0,
    val gpsAccuracyMeters: Float? = null,
    val batteryPercent: Int = -1,
    val smartwatchConnected: Boolean = false,
    val riskScore: Int = 0,
)
