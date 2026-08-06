package com.motosos.driver.ui.monitor

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.motosos.driver.core.permissions.AndroidPermission
import com.motosos.driver.core.permissions.MonitorRequirements
import com.motosos.driver.core.permissions.PermissionStatus
import com.motosos.driver.domain.model.MonitorAlert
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

    val notifiedAlertIds = remember { mutableSetOf<String>() }
    val activeAlert = uiState.activeAlert
    LaunchedEffect(activeAlert?.id) {
        val alert = activeAlert ?: return@LaunchedEffect
        if (notifiedAlertIds.add(alert.id)) {
            MonitorAlertNotifier.notify(context, alert)
        }
    }

    val openIncident = uiState.openIncident
    LaunchedEffect(openIncident?.id) {
        openIncident ?: return@LaunchedEffect
        viewModel.observeIncident(openIncident.id)
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is MonitorHomeUiEffect.ViewLocation -> {
                    val alert = effect.alert
                    val lat = alert.latitude ?: return@collect
                    val lng = alert.longitude ?: return@collect
                    context.startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("geo:0,0?q=$lat,$lng"),
                        ),
                    )
                }

                is MonitorHomeUiEffect.CallDriver -> {
                    context.startActivity(
                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:${effect.phone}")),
                    )
                }

                is MonitorHomeUiEffect.ShareLocation -> {
                    val alert = effect.alert
                    val lat = alert.latitude ?: return@collect
                    val lng = alert.longitude ?: return@collect
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Ubicacion del conductor: https://maps.google.com/?q=$lat,$lng")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Compartir ubicacion"))
                }

                is MonitorHomeUiEffect.SendMessage -> {
                    context.startActivity(
                        Intent(Intent.ACTION_SENDTO, Uri.parse("sms:${effect.phone}")),
                    )
                }
            }
        }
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
        onAcknowledgeAlert = viewModel::onAcknowledgeAlert,
        onViewLocation = viewModel::onViewLocation,
        onCallDriver = viewModel::onCallDriver,
        onShareLocation = viewModel::onShareLocation,
        onSendMessage = viewModel::onSendMessage,
        onCloseIncident = viewModel::onCloseIncident,
        onBackToDashboard = viewModel::onBackToDashboard,
    )
}

object MonitorAlertNotifier {

    private const val CHANNEL_ID = "monitor_alerts"
    private const val NOTIFICATION_ID = 2001

    fun notify(context: Context, alert: MonitorAlert) {
        createChannel(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Alerta critica de ${alert.driverName}")
            .setContentText("${alert.type.name} - ${alert.severity.name}")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (ignored: SecurityException) {
        }
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(CHANNEL_ID, "Alertas del monitor", NotificationManager.IMPORTANCE_HIGH)
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
    }
}
