package com.motosos.driver.ui.monitor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.motosos.driver.core.permissions.AndroidPermission
import com.motosos.driver.core.permissions.PermissionStatus
import com.motosos.driver.ui.permissions.description
import com.motosos.driver.ui.permissions.label
import com.motosos.driver.ui.permissions.title

@Composable
fun MonitorHomeScreen(
    state: MonitorHomeUiState,
    onRequestNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onEnterInviteCode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = "MotoSOS Monitor", style = MaterialTheme.typography.headlineMedium)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Conductor vinculado", style = MaterialTheme.typography.titleMedium)
                Text(text = state.linkedDriverName ?: "Sin vincular", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Alertas criticas", style = MaterialTheme.typography.titleMedium)
                Text(text = "Incidentes activos: ${state.activeIncidentCount}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = if (state.pushReady) "Push listo" else "Push pendiente",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        NotificationPermissionCard(
            status = state.notificationStatus,
            onRequest = onRequestNotifications,
            onOpenSettings = onOpenSettings,
        )
        Button(onClick = onEnterInviteCode, modifier = Modifier.fillMaxWidth()) {
            Text("Ingresar codigo de invitacion")
        }
    }
}

@Composable
private fun NotificationPermissionCard(
    status: PermissionStatus,
    onRequest: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = AndroidPermission.Notifications.title(), style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = AndroidPermission.Notifications.description(), style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Estado: ${status.label()}", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))
            if (status != PermissionStatus.Granted && status != PermissionStatus.NotRequired) {
                OutlinedButton(onClick = onRequest, modifier = Modifier.fillMaxWidth()) {
                    Text("Otorgar notificaciones")
                }
            }
            if (status == PermissionStatus.PermanentlyDenied) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) {
                    Text("Abrir ajustes")
                }
            }
        }
    }
}
