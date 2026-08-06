package com.motosos.driver.ui.driver

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun IncidentRoute(
    onIncidentResolved: () -> Unit,
    viewModel: IncidentViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                IncidentUiEffect.IncidentResolved -> onIncidentResolved()
            }
        }
    }

    IncidentScreen(
        state = uiState,
        onImOk = viewModel::onImOk,
        onNeedHelp = viewModel::onNeedHelp,
    )
}
