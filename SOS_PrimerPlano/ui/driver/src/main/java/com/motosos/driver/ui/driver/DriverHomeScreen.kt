package com.motosos.driver.ui.driver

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

@Composable
fun DriverHomeScreen(
    state: DriverHomeUiState,
    onStartTrip: () -> Unit,
    onManualSos: () -> Unit,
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
        StatusCard(title = "Permisos", value = if (state.permissionsReady) "Listos" else "Pendientes")
        StatusCard(title = "Smartwatch", value = if (state.smartwatchConnected) "Conectado" else "No conectado")
        StatusCard(title = "Contacto principal", value = if (state.primaryContactConfigured) "Configurado" else "Pendiente")
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onStartTrip,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isStartingTrip,
        ) {
            Text(if (state.isStartingTrip) "Validando permisos..." else "Iniciar viaje")
        }
        OutlinedButton(onClick = onManualSos, modifier = Modifier.fillMaxWidth()) {
            Text("SOS manual")
        }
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
