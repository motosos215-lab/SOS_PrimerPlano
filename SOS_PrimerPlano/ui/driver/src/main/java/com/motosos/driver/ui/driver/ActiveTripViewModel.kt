package com.motosos.driver.ui.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motosos.driver.domain.device.DeviceStatusProvider
import com.motosos.driver.domain.model.Incident
import com.motosos.driver.domain.model.IncidentStatus
import com.motosos.driver.domain.model.IncidentType
import com.motosos.driver.domain.repository.TripRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ActiveTripViewModel @Inject constructor(
    private val tripRepository: TripRepository,
    private val deviceStatusProvider: DeviceStatusProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActiveTripUiState())
    val uiState: StateFlow<ActiveTripUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<ActiveTripUiEffect>()
    val effects: SharedFlow<ActiveTripUiEffect> = _effects.asSharedFlow()

    private var lastShownIncidentId: String? = null

    init {
        viewModelScope.launch {
            tripRepository.observeActiveTrip().collect { trip ->
                _uiState.update { it.copy(trip = trip) }
            }
        }
        viewModelScope.launch {
            tripRepository.observeTripStats().collect { stats ->
                _uiState.update { it.copy(stats = stats) }
            }
        }
        viewModelScope.launch {
            tripRepository.observeIncidents().collect { incidents ->
                _uiState.update { it.copy(incidents = incidents) }
                val pending = incidents.pendingForAttention()
                if (pending != null && pending.id != lastShownIncidentId) {
                    lastShownIncidentId = pending.id
                    _effects.emit(ActiveTripUiEffect.NavigateToIncident)
                }
            }
        }
    }

    fun onManualSos() {
        viewModelScope.launch {
            val location = runCatching {
                deviceStatusProvider.currentStatus().location
            }.getOrNull()
            runCatching {
                tripRepository.reportIncident(IncidentType.ManualSos, location)
            }
        }
    }

    fun onFinalizeTrip() {
        if (_uiState.value.isFinalizing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isFinalizing = true) }
            val location = runCatching {
                deviceStatusProvider.currentStatus().location
            }.getOrNull()
            runCatching { tripRepository.finalizeTrip(location) }
            _effects.emit(ActiveTripUiEffect.TripFinalized)
            _uiState.update { it.copy(isFinalizing = false) }
        }
    }

    fun onNavigateToHistory() {
        viewModelScope.launch { _effects.emit(ActiveTripUiEffect.NavigateToHistory) }
    }

    private fun List<Incident>.pendingForAttention(): Incident? =
        firstOrNull { it.status == IncidentStatus.Detected }
}
