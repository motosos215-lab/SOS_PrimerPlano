package com.motosos.driver.ui.monitor

import com.motosos.driver.core.permissions.PermissionStatus

data class MonitorHomeUiState(
    val linkedDriverName: String? = null,
    val pushReady: Boolean = false,
    val activeIncidentCount: Int = 0,
    val notificationStatus: PermissionStatus = PermissionStatus.NotRequired,
)
