package com.motosos.driver.ui.emergency.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun EmergencyStatus(
    isActive: Boolean,
    emergencyId: String?,
) {
    Text(
        text = if (isActive) "Emergencia activa: $emergencyId" else "Sistema listo",
        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
        style = MaterialTheme.typography.titleMedium,
    )
}
