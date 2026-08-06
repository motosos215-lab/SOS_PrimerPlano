package com.motosos.driver.ui.emergency

sealed interface EmergencyUiEffect {
    data class ShowMessage(val message: String) : EmergencyUiEffect
}
