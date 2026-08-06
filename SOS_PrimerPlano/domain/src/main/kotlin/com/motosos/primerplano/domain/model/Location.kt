package com.motosos.driver.domain.model

data class Location(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float?,
)
