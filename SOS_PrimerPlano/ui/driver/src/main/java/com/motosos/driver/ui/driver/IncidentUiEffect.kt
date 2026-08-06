package com.motosos.driver.ui.driver

sealed interface IncidentUiEffect {
    data object IncidentResolved : IncidentUiEffect
}
