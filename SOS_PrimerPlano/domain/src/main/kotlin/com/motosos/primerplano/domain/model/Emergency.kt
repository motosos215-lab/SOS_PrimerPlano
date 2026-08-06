package com.motosos.driver.domain.model

data class Emergency(
    val id: String,
    val status: EmergencyStatus,
    val location: Location?,
)

enum class EmergencyStatus {
    Idle,
    Active,
    Cancelled,
}
