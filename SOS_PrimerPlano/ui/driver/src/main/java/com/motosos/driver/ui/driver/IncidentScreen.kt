package com.motosos.driver.ui.driver

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.motosos.driver.domain.model.IncidentType
import java.util.Locale

@Composable
fun IncidentScreen(
    state: IncidentUiState,
    onImOk: () -> Unit,
    onNeedHelp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val incident = state.incident
    if (incident == null) {
        Column(
            modifier = modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = "Incidente resuelto", style = MaterialTheme.typography.titleMedium)
        }
        return
    }

    val isAccident = incident.type == IncidentType.PossibleAccident
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = if (isAccident) "Posible accidente detectado" else "SOS enviado",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.error,
        )
        if (isAccident) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(64.dp),
                        progress = { state.countdownSeconds.toFloat() / IncidentViewModel.COUNTDOWN_SECONDS },
                    )
                    Text(
                        text = "${state.countdownSeconds}s",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Confirmas que estas bien?",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = "Si no respondes, avisaremos a tus contactos de emergencia.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onImOk,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isResolving,
        ) {
            Text("Estoy bien")
        }
        OutlinedButton(
            onClick = onNeedHelp,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isResolving,
        ) {
            Text("Necesito ayuda")
        }
        val location = incident.location
        if (location != null) {
            Text(
                text = String.format(
                    Locale.US,
                    "Posicion: %.5f, %.5f",
                    location.latitude,
                    location.longitude,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
            )
        }
    }
}
