package com.motosos.driver.ui.emergency

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motosos.driver.ui.designsystem.component.EmergencyButton
import com.motosos.driver.ui.emergency.component.EmergencyStatus

@Composable
fun EmergencyScreen(
    state: EmergencyUiState,
    onAction: (EmergencyUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Moto SOS",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(24.dp))
        EmergencyStatus(isActive = state.isActive, emergencyId = state.emergencyId)
        Spacer(modifier = Modifier.height(40.dp))
        EmergencyButton(
            text = if (state.isActive) "Cancelar" else "SOS",
            enabled = !state.isLoading,
            onClick = {
                onAction(if (state.isActive) EmergencyUiAction.Cancel else EmergencyUiAction.Activate)
            },
        )
        state.errorMessage?.let { message ->
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = message, color = MaterialTheme.colorScheme.error)
        }
    }
}
