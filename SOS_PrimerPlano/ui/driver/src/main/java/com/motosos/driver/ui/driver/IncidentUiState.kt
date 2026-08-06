package com.motosos.driver.ui.driver

import com.motosos.driver.domain.model.Incident

data class IncidentUiState(
    val incident: Incident? = null,
    val countdownSeconds: Int = 0,
    val isResolving: Boolean = false,
)
