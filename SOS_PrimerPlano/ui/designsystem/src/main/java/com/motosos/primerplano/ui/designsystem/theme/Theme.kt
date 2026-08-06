package com.motosos.driver.ui.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = EmergencyRed,
    secondary = SafetyBlue,
)

private val LightColorScheme = lightColorScheme(
    primary = EmergencyRed,
    secondary = SafetyBlue,
    background = NeutralLight,
)

@Composable
fun MotoSOSTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = MotoSosTypography,
        content = content,
    )
}
