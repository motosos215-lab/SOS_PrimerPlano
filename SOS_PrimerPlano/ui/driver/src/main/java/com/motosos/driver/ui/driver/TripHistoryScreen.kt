package com.motosos.driver.ui.driver

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.motosos.driver.domain.model.Trip
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TripHistoryScreen(
    state: TripHistoryUiState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = "Historial de viajes", style = MaterialTheme.typography.headlineMedium)
        Button(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) {
            Text("Actualizar")
        }
        if (state.isLoading) {
            Text(text = "Cargando...", style = MaterialTheme.typography.bodyMedium)
        } else if (state.trips.isEmpty()) {
            Text(
                text = "No hay viajes registrados.",
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.trips, key = { it.id }) { trip ->
                    TripCard(trip = trip)
                }
            }
        }
    }
}

@Composable
private fun TripCard(trip: Trip) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = trip.id, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (trip.status.name == "Active") "En curso" else "Finalizado",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = "Inicio: ${formatTimestamp(trip.startedAt)}",
                style = MaterialTheme.typography.bodyMedium,
            )
            trip.finishedAt?.let {
                Text(text = "Fin: ${formatTimestamp(it)}", style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                text = String.format(Locale.US, "Distancia: %.0f m", trip.distanceMeters),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

private fun formatTimestamp(epochMillis: Long): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US)
    return formatter.format(Date(epochMillis))
}
