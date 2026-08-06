package com.motosos.driver.ui.monitor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MonitorHomeScreen(
    state: MonitorHomeUiState,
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
                Text(text = if (state.pushReady) "Push listo" else "Push pendiente", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Button(onClick = onEnterInviteCode, modifier = Modifier.fillMaxWidth()) {
            Text("Ingresar codigo de invitacion")
        }
    }
}
