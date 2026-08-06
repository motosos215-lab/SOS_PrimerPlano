package com.motosos.driver.ui.monitor

import com.motosos.driver.core.permissions.PermissionStatus
import com.motosos.driver.domain.model.MonitorAlert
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
) {
    val activeAlert: MonitorAlert?
        get() = alerts.firstOrNull { it.status == com.motosos.driver.domain.model.MonitorAlertStatus.New }
}
