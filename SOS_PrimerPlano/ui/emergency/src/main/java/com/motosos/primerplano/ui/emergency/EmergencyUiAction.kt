package com.motosos.driver.ui.emergency

sealed interface EmergencyUiAction {
    data object Activate : EmergencyUiAction
    data object Cancel : EmergencyUiAction
}
