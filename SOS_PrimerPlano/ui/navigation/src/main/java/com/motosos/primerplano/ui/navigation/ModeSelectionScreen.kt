package com.motosos.driver.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ModeSelectionScreen(
    onDriverSelected: () -> Unit,
    onMonitorSelected: () -> Unit,
    onEmergencySelected: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = "MotoSOS", style = MaterialTheme.typography.headlineLarge)
        Text(
            text = "Selecciona el modo de uso para esta instalacion.",
            style = MaterialTheme.typography.bodyLarge,
        )
        Button(onClick = onDriverSelected, modifier = Modifier.fillMaxWidth()) {
            Text("Modo conductor")
        }
        Button(onClick = onMonitorSelected, modifier = Modifier.fillMaxWidth()) {
            Text("Modo monitor")
        }
        OutlinedButton(onClick = onEmergencySelected, modifier = Modifier.fillMaxWidth()) {
            Text("Abrir flujo SOS existente")
        }
    }
}
