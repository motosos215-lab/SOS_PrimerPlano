package com.motosos.driver.ui.driver

import com.motosos.driver.domain.model.Incident
import com.motosos.driver.domain.model.Trip
import com.motosos.driver.domain.model.TripStats

data class ActiveTripUiState(
    val trip: Trip? = null,
    val stats: TripStats = TripStats(),
    val incidents: List<Incident> = emptyList(),
    val isFinalizing: Boolean = false,
)
