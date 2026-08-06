package com.motosos.driver.ui.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motosos.driver.core.permissions.TripPermissionGate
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
class DriverHomeViewModel @Inject constructor(
    private val tripPermissionGate: TripPermissionGate,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DriverHomeUiState())
    val uiState: StateFlow<DriverHomeUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<DriverHomeUiEffect>()
    val effects: SharedFlow<DriverHomeUiEffect> = _effects.asSharedFlow()

    fun onStartTrip() {
        if (_uiState.value.isStartingTrip) return
        viewModelScope.launch {
            _uiState.update { it.copy(isStartingTrip = true) }
            val missing = tripPermissionGate.validateForTripStart()
            val effect = if (missing.isEmpty()) {
                DriverHomeUiEffect.StartTrip
            } else {
                DriverHomeUiEffect.NavigateToPermissions
            }
            _effects.emit(effect)
            _uiState.update { it.copy(isStartingTrip = false) }
        }
    }
}
