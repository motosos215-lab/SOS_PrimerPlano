package com.motosos.driver.ui.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motosos.driver.domain.model.Incident
import com.motosos.driver.domain.model.IncidentStatus
import com.motosos.driver.domain.model.IncidentType
import com.motosos.driver.domain.model.UserResponse
import com.motosos.driver.domain.repository.TripRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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
class IncidentViewModel @Inject constructor(
    private val tripRepository: TripRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(IncidentUiState())
    val uiState: StateFlow<IncidentUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<IncidentUiEffect>()
    val effects: SharedFlow<IncidentUiEffect> = _effects.asSharedFlow()

    private var countdownJob: Job? = null

    init {
        viewModelScope.launch {
            tripRepository.observeIncidents().collect { incidents ->
                val pending = incidents.firstOrNull { it.status == IncidentStatus.Detected }
                if (pending == null) {
                    if (_uiState.value.incident != null) {
                        _effects.emit(IncidentUiEffect.IncidentResolved)
                    }
                    _uiState.update { IncidentUiState() }
                    countdownJob?.cancel()
                } else {
                    _uiState.update { it.copy(incident = pending) }
                    if (pending.type == IncidentType.PossibleAccident) {
                        startCountdown(pending)
                    }
                }
            }
        }
    }

    private fun startCountdown(incident: Incident) {
        countdownJob?.cancel()
        val totalSeconds = COUNTDOWN_SECONDS
        _uiState.update { it.copy(countdownSeconds = totalSeconds) }
        countdownJob = viewModelScope.launch {
            for (remaining in totalSeconds downTo 1) {
                delay(1_000L)
                _uiState.update { it.copy(countdownSeconds = remaining - 1) }
            }
            resolve(incident.id, UserResponse.NeedHelp)
        }
    }

    fun onImOk() {
        _uiState.value.incident?.let { resolve(it.id, UserResponse.ImOk) }
    }

    fun onNeedHelp() {
        _uiState.value.incident?.let { resolve(it.id, UserResponse.NeedHelp) }
    }

    private fun resolve(incidentId: String, response: UserResponse) {
        if (_uiState.value.isResolving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isResolving = true) }
            countdownJob?.cancel()
            runCatching { tripRepository.resolveIncident(incidentId, response) }
            _effects.emit(IncidentUiEffect.IncidentResolved)
            _uiState.update { IncidentUiState() }
        }
    }

    companion object {
        const val COUNTDOWN_SECONDS = 10
    }
}
