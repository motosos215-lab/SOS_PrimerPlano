package com.motosos.driver.ui.driver

import androidx.compose.runtime.Composable

@Composable
fun DriverHomeRoute() {
    DriverHomeScreen(
        state = DriverHomeUiState(),
        onStartTrip = {},
        onManualSos = {},
    )
}
