package com.motosos.driver.ui.driver

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ActiveTripRoute(
    onNavigateToIncident: () -> Unit,
    onTripFinalized: () -> Unit,
    onNavigateToHistory: () -> Unit,
    viewModel: ActiveTripViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ActiveTripUiEffect.NavigateToIncident -> onNavigateToIncident()
                ActiveTripUiEffect.TripFinalized -> onTripFinalized()
                ActiveTripUiEffect.NavigateToHistory -> onNavigateToHistory()
            }
        }
    }

    ActiveTripScreen(
        state = uiState,
        onManualSos = viewModel::onManualSos,
        onFinalizeTrip = viewModel::onFinalizeTrip,
        onNavigateToHistory = viewModel::onNavigateToHistory,
    )
}
