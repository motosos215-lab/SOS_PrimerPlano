package com.motosos.driver.ui.driver

import com.motosos.driver.domain.model.Trip

data class TripHistoryUiState(
    val trips: List<Trip> = emptyList(),
    val isLoading: Boolean = true,
)
