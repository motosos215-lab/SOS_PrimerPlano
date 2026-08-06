package com.motosos.driver.ui.permissions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.motosos.driver.core.permissions.AndroidPermission
import com.motosos.driver.core.permissions.PermissionRequirement
import com.motosos.driver.core.permissions.PermissionStatus
import com.motosos.driver.core.permissions.TripRequirements
import com.motosos.driver.ui.designsystem.component.MotoSosButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionsScreen(
    permissions: List<PermissionRequirement>,
    statuses: Map<AndroidPermission, PermissionStatus>,
    onRequest: () -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pending = permissions.filter {
        statuses[it.permission] !in setOf(
            PermissionStatus.Granted,
            PermissionStatus.NotRequired,
        )
    }
    val permanentlyDenied = permissions.any {
        statuses[it.permission] == PermissionStatus.PermanentlyDenied
    }

    Column(modifier = modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = { Text("Permisos necesarios") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Text("\u2190")
                }
            },
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    text = "Para garantizar tu seguridad durante el viaje, MotoSOS requiere los siguientes permisos.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            items(permissions) { requirement ->
                PermissionRow(
                    requirement = requirement,
                    status = statuses[requirement.permission] ?: PermissionStatus.NotRequired,
                )
            }
            item {
                Spacer(modifier = Modifier.height(8.dp))
                MotoSosButton(
                    text = if (pending.isEmpty()) "Permisos completos" else "Otorgar permisos",
                    onClick = onRequest,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = pending.isNotEmpty(),
                )
                if (permanentlyDenied) {
                    Spacer(modifier = Modifier.height(8.dp))
                    MotoSosButton(
                        text = "Abrir ajustes",
                        onClick = onOpenSettings,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Algunos permisos fueron denegados de forma permanente. Concedelos desde los ajustes del sistema.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionRow(
    requirement: PermissionRequirement,
    status: PermissionStatus,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = requirement.permission.title(),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = requirement.permission.description(),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = requirement.reason,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Spacer(modifier = Modifier.padding(start = 8.dp))
            Text(
                text = status.label(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PermissionsScreenPreview() {
    MaterialTheme {
        PermissionsScreen(
            permissions = TripRequirements.driverStart,
            statuses = mapOf(
                AndroidPermission.ForegroundLocation to PermissionStatus.Granted,
                AndroidPermission.BackgroundLocation to PermissionStatus.Denied,
                AndroidPermission.Notifications to PermissionStatus.Denied,
                AndroidPermission.ActivityRecognition to PermissionStatus.PermanentlyDenied,
            ),
            onRequest = {},
            onOpenSettings = {},
            onBack = {},
        )
    }
}
