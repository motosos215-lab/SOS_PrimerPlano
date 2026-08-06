package com.motosos.driver.ui.emergency

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motosos.driver.domain.model.EmergencyStatus
import com.motosos.driver.domain.usecase.ActivateEmergencyUseCase
import com.motosos.driver.domain.usecase.CancelEmergencyUseCase
import com.motosos.driver.domain.usecase.ObserveEmergencyStateUseCase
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
class EmergencyViewModel @Inject constructor(
    private val activateEmergency: ActivateEmergencyUseCase,
    private val cancelEmergency: CancelEmergencyUseCase,
    observeEmergencyState: ObserveEmergencyStateUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(EmergencyUiState())
    val uiState: StateFlow<EmergencyUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<EmergencyUiEffect>()
    val effects: SharedFlow<EmergencyUiEffect> = _effects.asSharedFlow()

    init {
        viewModelScope.launch {
            observeEmergencyState().collect { emergency ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isActive = emergency.status == EmergencyStatus.Active,
                        emergencyId = emergency.id,
                        errorMessage = null,
                    )
                }
            }
        }
    }

    fun onAction(action: EmergencyUiAction) {
        when (action) {
            EmergencyUiAction.Activate -> activate()
            EmergencyUiAction.Cancel -> cancel()
        }
    }

    private fun activate() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { activateEmergency(null) }
                .onSuccess { _effects.emit(EmergencyUiEffect.ShowMessage("Emergencia activada")) }
                .onFailure { cause -> showError(cause) }
        }
    }

    private fun cancel() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { cancelEmergency() }
                .onSuccess { _effects.emit(EmergencyUiEffect.ShowMessage("Emergencia cancelada")) }
                .onFailure { cause -> showError(cause) }
        }
    }

    private suspend fun showError(cause: Throwable) {
        val message = cause.message ?: "No se pudo completar la operacion"
        _uiState.update { it.copy(isLoading = false, errorMessage = message) }
        _effects.emit(EmergencyUiEffect.ShowMessage(message))
    }
}
