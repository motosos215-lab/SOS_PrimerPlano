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
import com.motosos.driver.domain.model.TripStats
import java.util.Locale

@Composable
fun ActiveTripScreen(
    state: ActiveTripUiState,
    onManualSos: () -> Unit,
    onFinalizeTrip: () -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.trip == null) {
        Column(
            modifier = modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = "Preparando tu viaje...", style = MaterialTheme.typography.titleMedium)
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = "Viaje activo", style = MaterialTheme.typography.headlineMedium)
        StatsGrid(stats = state.stats)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "ID del viaje", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = state.trip.id, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        OutlinedButton(onClick = onManualSos, modifier = Modifier.fillMaxWidth()) {
            Text("SOS manual")
        }
        OutlinedButton(onClick = onNavigateToHistory, modifier = Modifier.fillMaxWidth()) {
            Text("Historial de viajes")
        }
        Button(
            onClick = onFinalizeTrip,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isFinalizing,
        ) {
            Text(if (state.isFinalizing) "Finalizando..." else "Finalizar viaje")
        }
    }
}

@Composable
private fun StatsGrid(stats: TripStats) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            StatRow(label = "Duracion", value = formatDuration(stats.durationSeconds))
            StatRow(label = "Velocidad", value = String.format(Locale.US, "%.1f km/h", stats.speedKmh))
            StatRow(label = "Distancia", value = String.format(Locale.US, "%.0f m", stats.distanceMeters))
            StatRow(label = "Bateria", value = if (stats.batteryPercent >= 0) "${stats.batteryPercent}%" else "N/D")
            StatRow(label = "Nivel de riesgo", value = "${stats.riskScore} / 100")
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
    }
}

private fun formatDuration(totalSeconds: Long): String {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}
