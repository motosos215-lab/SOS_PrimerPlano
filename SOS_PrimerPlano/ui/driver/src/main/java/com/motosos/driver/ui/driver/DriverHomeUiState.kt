package com.motosos.driver.ui.driver

data class DriverHomeUiState(
    val accountStatus: String = "Cuenta activa",
    val planStatus: String = "Plan pendiente de sincronizar",
    val permissionsReady: Boolean = false,
    val smartwatchConnected: Boolean = false,
    val primaryContactConfigured: Boolean = false,
    val isStartingTrip: Boolean = false,
)
