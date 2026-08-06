package com.motosos.driver.ui.driver

sealed interface DriverHomeUiEffect {
    data object StartTrip : DriverHomeUiEffect
    data object NavigateToPermissions : DriverHomeUiEffect
    data object NavigateToActiveTrip : DriverHomeUiEffect
    data object NavigateToHistory : DriverHomeUiEffect
}
