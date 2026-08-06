package com.motosos.driver.ui.monitor

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.motosos.driver.core.permissions.AndroidPermission
import com.motosos.driver.core.permissions.MonitorRequirements
import com.motosos.driver.core.permissions.PermissionStatus
import com.motosos.driver.ui.permissions.rememberPermissionRequestCoordinator

@Composable
fun MonitorHomeRoute() {
    val context = LocalContext.current
    val coordinator = rememberPermissionRequestCoordinator()
    val statuses by coordinator.statuses.collectAsStateWithLifecycle()
    val requirements = MonitorRequirements.alerting

    LaunchedEffect(requirements) {
        coordinator.refresh(requirements.map { it.permission })
    }

    MonitorHomeScreen(
        state = MonitorHomeUiState(
            notificationStatus = statuses[AndroidPermission.Notifications] ?: PermissionStatus.NotRequired,
        ),
        onRequestNotifications = {
            coordinator.request(listOf(AndroidPermission.Notifications))
        },
        onOpenSettings = {
            context.startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null),
                ),
            )
        },
        onEnterInviteCode = {},
    )
}
