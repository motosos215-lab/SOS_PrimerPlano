package com.motosos.driver.ui.monitor

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.motosos.driver.core.permissions.AndroidPermission
import com.motosos.driver.core.permissions.MonitorRequirements
import com.motosos.driver.core.permissions.PermissionStatus
import com.motosos.driver.ui.permissions.rememberPermissionRequestCoordinator

@Composable
fun MonitorHomeRoute(
    viewModel: MonitorHomeViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val coordinator = rememberPermissionRequestCoordinator()
    val statuses by coordinator.statuses.collectAsStateWithLifecycle()
    val requirements = MonitorRequirements.alerting

    LaunchedEffect(requirements) {
        coordinator.refresh(requirements.map { it.permission })
    }

    LaunchedEffect(statuses[AndroidPermission.Notifications]) {
        viewModel.onNotificationStatus(
            statuses[AndroidPermission.Notifications] ?: PermissionStatus.NotRequired,
        )
    }

    MonitorHomeScreen(
        state = uiState,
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
        onContinueFromWelcome = viewModel::onContinueFromWelcome,
        onInviteCodeChange = viewModel::onInviteCodeChange,
        onSubmitCode = viewModel::onSubmitCode,
        onAcceptPermissionsAndContinue = viewModel::onAcceptPermissionsAndContinue,
        onConfirmLink = viewModel::onConfirmLink,
        onRevokeLink = viewModel::onRevokeLink,
    )
}
