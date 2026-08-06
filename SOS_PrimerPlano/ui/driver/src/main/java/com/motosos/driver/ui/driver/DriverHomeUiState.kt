package com.motosos.driver.ui.driver

import com.motosos.driver.domain.trip.TripReadiness

data class DriverHomeUiState(
    val accountStatus: String = "Cuenta activa",
    val planStatus: String = "Plan pendiente de sincronizar",
    val readiness: TripReadiness? = null,
    val isStartingTrip: Boolean = false,
    val hasActiveTrip: Boolean = false,
)
