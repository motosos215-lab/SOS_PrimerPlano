package com.motosos.driver.ui.driver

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DriverHomeScreen(
    state: DriverHomeUiState,
    onStartTrip: () -> Unit,
    onNavigateToPermissions: () -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = "MotoSOS Driver", style = MaterialTheme.typography.headlineMedium)
        StatusCard(title = "Cuenta", value = state.accountStatus)
        StatusCard(title = "Plan", value = state.planStatus)
        state.readiness?.let { readiness ->
            ReadinessCard(readiness = readiness)
        }
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onStartTrip,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isStartingTrip &&
                (state.readiness?.ready ?: false) &&
                !state.hasActiveTrip,
        ) {
            Text(
                if (state.isStartingTrip) {
                    "Validando..."
                } else if (state.hasActiveTrip) {
                    "Viaje en curso"
                } else {
                    "Iniciar viaje"
                },
            )
        }
        OutlinedButton(onClick = onNavigateToPermissions, modifier = Modifier.fillMaxWidth()) {
            Text("Permisos")
        }
        OutlinedButton(onClick = onNavigateToHistory, modifier = Modifier.fillMaxWidth()) {
            Text("Historial de viajes")
        }
    }
}

@Composable
private fun ReadinessCard(readiness: com.motosos.driver.domain.trip.TripReadiness) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Listo para conducir", style = MaterialTheme.typography.titleMedium)
            ReadinessRow(label = "Ubicacion", ok = readiness.locationAvailable)
            ReadinessRow(label = "Permisos", ok = readiness.permissionsGranted)
            ReadinessRow(label = "Contacto principal", ok = readiness.primaryContactConfigured)
            ReadinessRow(label = "Bateria minima", ok = readiness.batteryAboveMinimum)
            ReadinessRow(label = "Smartwatch", ok = readiness.smartwatchConnected)
        }
    }
}

@Composable
private fun ReadinessRow(label: String, ok: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = when {
                ok -> "Listo"
                label == "Smartwatch" -> "Opcional"
                else -> "Pendiente"
            },
            color = when {
                ok -> MaterialTheme.colorScheme.primary
                label == "Smartwatch" -> MaterialTheme.colorScheme.outline
                else -> MaterialTheme.colorScheme.error
            },
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun StatusCard(title: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
