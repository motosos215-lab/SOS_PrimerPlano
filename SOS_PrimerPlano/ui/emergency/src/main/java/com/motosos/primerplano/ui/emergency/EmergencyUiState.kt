package com.motosos.driver.ui.emergency

data class EmergencyUiState(
    val isLoading: Boolean = false,
    val isActive: Boolean = false,
    val emergencyId: String? = null,
    val errorMessage: String? = null,
)
