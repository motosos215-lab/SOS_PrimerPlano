package com.motosos.driver.ui.driver

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun DriverHomeRoute(
    onStartTrip: () -> Unit,
    onNavigateToPermissions: () -> Unit,
    viewModel: DriverHomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                DriverHomeUiEffect.StartTrip -> onStartTrip()
                DriverHomeUiEffect.NavigateToPermissions -> onNavigateToPermissions()
            }
        }
    }

    DriverHomeScreen(
        state = uiState,
        onStartTrip = viewModel::onStartTrip,
        onManualSos = {},
    )
}
