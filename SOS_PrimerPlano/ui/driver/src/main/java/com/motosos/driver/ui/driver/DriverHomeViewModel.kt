package com.motosos.driver.ui.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motosos.driver.domain.repository.TripRepository
import com.motosos.driver.domain.trip.TripReadinessValidator
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class DriverHomeViewModel @Inject constructor(
    private val tripReadinessValidator: TripReadinessValidator,
    private val tripRepository: TripRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DriverHomeUiState())
    val uiState: StateFlow<DriverHomeUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<DriverHomeUiEffect>()
    val effects: SharedFlow<DriverHomeUiEffect> = _effects.asSharedFlow()

    private var wasActiveTrip = false

    init {
        viewModelScope.launch {
            tripRepository.observeActiveTrip().collect { trip ->
                val hasActive = trip != null
                _uiState.update { it.copy(hasActiveTrip = hasActive) }
                if (hasActive && !wasActiveTrip) {
                    _effects.emit(DriverHomeUiEffect.NavigateToActiveTrip)
                }
                wasActiveTrip = hasActive
            }
        }
    }

    fun onStartTrip() {
        if (_uiState.value.isStartingTrip) return
        viewModelScope.launch {
            _uiState.update { it.copy(isStartingTrip = true) }
            val readiness = tripReadinessValidator.validate()
            _uiState.update { it.copy(readiness = readiness, isStartingTrip = false) }
            if (readiness.ready) {
                _effects.emit(DriverHomeUiEffect.StartTrip)
            }
        }
    }

    fun onNavigateToPermissions() {
        viewModelScope.launch { _effects.emit(DriverHomeUiEffect.NavigateToPermissions) }
    }

    fun onNavigateToHistory() {
        viewModelScope.launch { _effects.emit(DriverHomeUiEffect.NavigateToHistory) }
    }
}
