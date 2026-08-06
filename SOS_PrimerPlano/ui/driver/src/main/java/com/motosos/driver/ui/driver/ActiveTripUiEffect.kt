package com.motosos.driver.ui.driver

sealed interface ActiveTripUiEffect {
    data object NavigateToIncident : ActiveTripUiEffect
    data object TripFinalized : ActiveTripUiEffect
    data object NavigateToHistory : ActiveTripUiEffect
}
