package com.motosos.driver.ui.monitor

import com.motosos.driver.core.permissions.PermissionStatus
import com.motosos.driver.domain.model.MonitorAlert
import com.motosos.driver.domain.model.MonitorAlertStatus
import com.motosos.driver.domain.model.MonitorLink

enum class MonitorRegistrationStep {
    Welcome,
    EnterCode,
    ReviewPermissions,
    ConfirmLink,
}

data class MonitorHomeUiState(
    val link: MonitorLink? = null,
    val step: MonitorRegistrationStep = MonitorRegistrationStep.Welcome,
    val inviteCode: String = "",
    val codeError: String? = null,
    val isSubmitting: Boolean = false,
    val notificationStatus: PermissionStatus = PermissionStatus.NotRequired,
    val alerts: List<MonitorAlert> = emptyList(),
    val incidentLog: List<com.motosos.driver.domain.model.MonitorLogEntry> = emptyList(),
    val incidentDistanceMeters: Double? = null,
    val dismissedIncidentId: String? = null,
) {
    val activeAlert: MonitorAlert?
        get() = alerts.firstOrNull { it.status == MonitorAlertStatus.New }

    val openIncident: MonitorAlert?
        get() = alerts.lastOrNull {
            it.status == MonitorAlertStatus.Acknowledged && it.id != dismissedIncidentId
        }
}
