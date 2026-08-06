package com.motosos.driver.ui.monitor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.motosos.driver.core.permissions.AndroidPermission
import com.motosos.driver.core.permissions.PermissionStatus
import com.motosos.driver.domain.model.MonitorAlert
import com.motosos.driver.domain.model.MonitorLink
import com.motosos.driver.domain.model.MonitorLogEntry
import com.motosos.driver.domain.model.UserResponse
import com.motosos.driver.ui.permissions.description
import com.motosos.driver.ui.permissions.label
import com.motosos.driver.ui.permissions.title
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MonitorHomeScreen(
    state: MonitorHomeUiState,
    onRequestNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onContinueFromWelcome: () -> Unit,
    onInviteCodeChange: (String) -> Unit,
    onSubmitCode: () -> Unit,
    onAcceptPermissionsAndContinue: () -> Unit,
    onConfirmLink: () -> Unit,
    onRevokeLink: () -> Unit,
    onAcknowledgeAlert: (String) -> Unit,
    onViewLocation: (MonitorAlert) -> Unit,
    onCallDriver: (String) -> Unit,
    onShareLocation: (MonitorAlert) -> Unit,
    onSendMessage: (String) -> Unit,
    onCloseIncident: (String) -> Unit,
    onBackToDashboard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val link = state.link
        val activeAlert = state.activeAlert
        val openIncident = state.openIncident
        when {
            link == null -> RegistrationFlow(
                state = state,
                onRequestNotifications = onRequestNotifications,
                onOpenSettings = onOpenSettings,
                onContinueFromWelcome = onContinueFromWelcome,
                onInviteCodeChange = onInviteCodeChange,
                onSubmitCode = onSubmitCode,
                onAcceptPermissionsAndContinue = onAcceptPermissionsAndContinue,
                onConfirmLink = onConfirmLink,
                modifier = Modifier.weight(1f),
            )

            activeAlert != null -> MonitorAlertScreen(
                alert = activeAlert,
                onViewLocation = { onViewLocation(activeAlert) },
                onCallDriver = { activeAlert.driverPhone?.let(onCallDriver) },
                onAcknowledge = { onAcknowledgeAlert(activeAlert.id) },
                modifier = Modifier.weight(1f),
            )

            openIncident != null -> IncidentTrackingScreen(
                incident = openIncident,
                distanceMeters = state.incidentDistanceMeters,
                log = state.incidentLog,
                canCloseCases = link.canCloseCases,
                onViewLocation = { onViewLocation(openIncident) },
                onShareLocation = { onShareLocation(openIncident) },
                onSendMessage = { openIncident.driverPhone?.let(onSendMessage) },
                onCloseIncident = { onCloseIncident(openIncident.id) },
                onBackToDashboard = onBackToDashboard,
                modifier = Modifier.weight(1f),
            )

            else -> LinkedDashboard(
                link = link,
                acknowledgedCount = state.alerts.count {
                    it.status == com.motosos.driver.domain.model.MonitorAlertStatus.Acknowledged
                },
                onRevokeLink = onRevokeLink,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun RegistrationFlow(
    state: MonitorHomeUiState,
    onRequestNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onContinueFromWelcome: () -> Unit,
    onInviteCodeChange: (String) -> Unit,
    onSubmitCode: () -> Unit,
    onAcceptPermissionsAndContinue: () -> Unit,
    onConfirmLink: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state.step) {
        MonitorRegistrationStep.Welcome -> WelcomeStep(
            onContinue = onContinueFromWelcome,
            modifier = modifier,
        )

        MonitorRegistrationStep.EnterCode -> EnterCodeStep(
            code = state.inviteCode,
            codeError = state.codeError,
            onCodeChange = onInviteCodeChange,
            onSubmit = onSubmitCode,
            modifier = modifier,
        )

        MonitorRegistrationStep.ReviewPermissions -> ReviewPermissionsStep(
            notificationStatus = state.notificationStatus,
            onRequestNotifications = onRequestNotifications,
            onOpenSettings = onOpenSettings,
            onContinue = onAcceptPermissionsAndContinue,
            modifier = modifier,
        )

        MonitorRegistrationStep.ConfirmLink -> ConfirmLinkStep(
            code = state.inviteCode,
            isSubmitting = state.isSubmitting,
            onConfirm = onConfirmLink,
            modifier = modifier,
        )
    }
}

@Composable
private fun WelcomeStep(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Modo monitor", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Recibiste una invitacion para dar seguimiento a las emergencias de un conductor.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "La app ya esta instalada y seleccionaste el modo monitor.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Cuenta", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Inicia sesion o crea una cuenta de contacto para continuar.", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
            Text("Crear cuenta o iniciar sesion")
        }
    }
}

@Composable
private fun EnterCodeStep(
    code: String,
    codeError: String?,
    onCodeChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Codigo de vinculacion", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "El conductor te envio un codigo. Ingresalo para vincular su perfil.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        OutlinedTextField(
            value = code,
            onValueChange = onCodeChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Codigo (ej. ABC-123)") },
            isError = codeError != null,
            supportingText = codeError?.let { { Text(it) } },
        )
        Spacer(modifier = Modifier.weight(1f))
        Button(onClick = onSubmit, modifier = Modifier.fillMaxWidth()) {
            Text("Verificar codigo")
        }
    }
}

@Composable
private fun ReviewPermissionsStep(
    notificationStatus: PermissionStatus,
    onRequestNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Permisos otorgados", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Acepta los permisos necesarios para recibir alertas del conductor vinculado.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        NotificationPermissionCard(
            status = notificationStatus,
            onRequest = onRequestNotifications,
            onOpenSettings = onOpenSettings,
        )
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth(),
            enabled = notificationStatus == PermissionStatus.Granted,
        ) {
            Text("Aceptar y continuar")
        }
    }
}

@Composable
private fun ConfirmLinkStep(
    code: String,
    isSubmitting: Boolean,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Confirmar vinculo", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Codigo: $code", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Conductor: Conductor de prueba", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "Al confirmar comenzaras a recibir sus alertas de emergencia.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSubmitting,
        ) {
            Text(if (isSubmitting) "Vinculando..." else "Confirmar vinculo")
        }
    }
}

@Composable
private fun LinkedDashboard(
    link: MonitorLink,
    acknowledgedCount: Int,
    onRevokeLink: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Conductor vinculado", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = link.driverName, style = MaterialTheme.typography.bodyLarge)
                link.driverPhone?.let {
                    Text(text = it, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Alertas criticas", style = MaterialTheme.typography.titleMedium)
                Text(text = "Alertas atendidas: $acknowledgedCount", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        OutlinedButton(onClick = onRevokeLink, modifier = Modifier.fillMaxWidth()) {
            Text("Desvincular conductor")
        }
    }
}

@Composable
private fun MonitorAlertScreen(
    alert: MonitorAlert,
    onViewLocation: () -> Unit,
    onCallDriver: () -> Unit,
    onAcknowledge: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "Alerta critica",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.error,
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AlertRow(label = "Conductor", value = alert.driverName)
                alert.driverPhone?.let { AlertRow(label = "Telefono", value = it) }
                AlertRow(label = "Evento", value = alert.type.name)
                AlertRow(label = "Severidad", value = alert.severity.name)
                AlertRow(label = "Hora", value = formatTimestamp(alert.occurredAt))
                AlertRow(label = "Respuesta", value = alert.driverResponse.responseLabel())
                if (alert.latitude != null && alert.longitude != null) {
                    AlertRow(
                        label = "Ubicacion",
                        value = String.format(
                            Locale.US,
                            "%.5f, %.5f",
                            alert.latitude,
                            alert.longitude,
                        ),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        OutlinedButton(
            onClick = onViewLocation,
            modifier = Modifier.fillMaxWidth(),
            enabled = alert.latitude != null && alert.longitude != null,
        ) {
            Text("Ver ubicacion")
        }
        OutlinedButton(
            onClick = onCallDriver,
            modifier = Modifier.fillMaxWidth(),
            enabled = alert.driverPhone != null,
        ) {
            Text("Llamar al conductor")
        }
        Button(onClick = onAcknowledge, modifier = Modifier.fillMaxWidth()) {
            Text("Confirmar recibido")
        }
    }
}

@Composable
private fun IncidentTrackingScreen(
    incident: MonitorAlert,
    distanceMeters: Double?,
    log: List<MonitorLogEntry>,
    canCloseCases: Boolean,
    onViewLocation: () -> Unit,
    onShareLocation: () -> Unit,
    onSendMessage: () -> Unit,
    onCloseIncident: () -> Unit,
    onBackToDashboard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "Seguimiento del incidente",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AlertRow(label = "Conductor", value = incident.driverName)
                incident.driverPhone?.let { AlertRow(label = "Telefono", value = it) }
                AlertRow(label = "Evento", value = incident.type.name)
                AlertRow(label = "Severidad", value = incident.severity.name)
                AlertRow(label = "Hora", value = formatTimestamp(incident.occurredAt))
                if (incident.latitude != null && incident.longitude != null) {
                    AlertRow(
                        label = "Ultima ubicacion",
                        value = String.format(
                            Locale.US,
                            "%.5f, %.5f",
                            incident.latitude,
                            incident.longitude,
                        ),
                    )
                }
                distanceMeters?.let {
                    AlertRow(label = "Distancia aproximada", value = formatDistance(it))
                }
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Bitacora", style = MaterialTheme.typography.titleMedium)
                if (log.isEmpty()) {
                    Text(
                        text = "Aun no hay eventos registrados.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    log.forEach { entry ->
                        Column {
                            Text(
                                text = entry.message,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                text = formatTimestamp(entry.occurredAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        OutlinedButton(
            onClick = onViewLocation,
            modifier = Modifier.fillMaxWidth(),
            enabled = incident.latitude != null && incident.longitude != null,
        ) {
            Text("Abrir en Google Maps")
        }
        OutlinedButton(
            onClick = onShareLocation,
            modifier = Modifier.fillMaxWidth(),
            enabled = incident.latitude != null && incident.longitude != null,
        ) {
            Text("Compartir ubicacion")
        }
        OutlinedButton(
            onClick = onSendMessage,
            modifier = Modifier.fillMaxWidth(),
            enabled = incident.driverPhone != null,
        ) {
            Text("Enviar mensaje")
        }
        Button(
            onClick = onCloseIncident,
            modifier = Modifier.fillMaxWidth(),
            enabled = canCloseCases,
        ) {
            Text("Cerrar caso")
        }
        TextButton(onClick = onBackToDashboard, modifier = Modifier.fillMaxWidth()) {
            Text("Volver al inicio")
        }
    }
}

private fun formatDistance(meters: Double): String = when {
    meters < 1000 -> String.format(Locale.US, "%.0f m", meters)
    else -> String.format(Locale.US, "%.2f km", meters / 1000)
}

@Composable
private fun AlertRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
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

private fun UserResponse.responseLabel(): String = when (this) {
    UserResponse.None -> "Sin respuesta"
    UserResponse.ImOk -> "Estoy bien"
    UserResponse.NeedHelp -> "Necesito ayuda"
}

private fun formatTimestamp(epochMillis: Long): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US)
    return formatter.format(Date(epochMillis))
}
