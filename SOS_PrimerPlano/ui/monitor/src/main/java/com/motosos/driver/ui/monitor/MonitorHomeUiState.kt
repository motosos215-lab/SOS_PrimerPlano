package com.motosos.driver.ui.monitor

data class MonitorHomeUiState(
    val linkedDriverName: String? = null,
    val pushReady: Boolean = false,
    val activeIncidentCount: Int = 0,
)
