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
import androidx.compose.material3.OutlinedTextField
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
    onContinueFromWelcome: () -> Unit,
    onInviteCodeChange: (String) -> Unit,
    onSubmitCode: () -> Unit,
    onAcceptPermissionsAndContinue: () -> Unit,
    onConfirmLink: () -> Unit,
    onRevokeLink: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = "MotoSOS Monitor", style = MaterialTheme.typography.headlineMedium)
        val link = state.link
        when {
            link != null -> LinkedDashboard(
                link = link,
                onRevokeLink = onRevokeLink,
                modifier = Modifier.weight(1f),
            )

            state.step == MonitorRegistrationStep.Welcome -> WelcomeStep(
                onContinue = onContinueFromWelcome,
                modifier = Modifier.weight(1f),
            )

            state.step == MonitorRegistrationStep.EnterCode -> EnterCodeStep(
                code = state.inviteCode,
                codeError = state.codeError,
                onCodeChange = onInviteCodeChange,
                onSubmit = onSubmitCode,
                modifier = Modifier.weight(1f),
            )

            state.step == MonitorRegistrationStep.ReviewPermissions -> ReviewPermissionsStep(
                notificationStatus = state.notificationStatus,
                onRequestNotifications = onRequestNotifications,
                onOpenSettings = onOpenSettings,
                onContinue = onAcceptPermissionsAndContinue,
                modifier = Modifier.weight(1f),
            )

            else -> ConfirmLinkStep(
                code = state.inviteCode,
                isSubmitting = state.isSubmitting,
                onConfirm = onConfirmLink,
                modifier = Modifier.weight(1f),
            )
        }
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
    link: com.motosos.driver.domain.model.MonitorLink,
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
                Text(text = "Incidentes activos: 0", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        OutlinedButton(onClick = onRevokeLink, modifier = Modifier.fillMaxWidth()) {
            Text("Desvincular conductor")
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
