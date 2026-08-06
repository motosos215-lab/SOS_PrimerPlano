package com.motosos.driver.ui.emergency

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun EmergencyRoute(
    viewModel: EmergencyViewModel = hiltViewModel(),
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { }
    }

    EmergencyScreen(
        state = uiState.value,
        onAction = viewModel::onAction,
    )
}
