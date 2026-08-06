package com.motosos.driver.ui.monitor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motosos.driver.core.permissions.PermissionStatus
import com.motosos.driver.domain.device.DeviceStatusProvider
import com.motosos.driver.domain.model.Location
import com.motosos.driver.domain.model.MonitorAlert
import com.motosos.driver.domain.repository.MonitorRepository
import com.motosos.driver.domain.trip.GeoMath
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MonitorHomeViewModel @Inject constructor(
    private val monitorRepository: MonitorRepository,
    private val deviceStatusProvider: DeviceStatusProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MonitorHomeUiState())
    val uiState: StateFlow<MonitorHomeUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<MonitorHomeUiEffect>()
    val effects: SharedFlow<MonitorHomeUiEffect> = _effects.asSharedFlow()

    private var observedLogAlertId: String? = null

    init {
        viewModelScope.launch {
            monitorRepository.observeLink().collect { link ->
                _uiState.update { it.copy(link = link) }
            }
        }
        viewModelScope.launch {
            monitorRepository.observeAlerts().collect { alerts ->
                _uiState.update { it.copy(alerts = alerts) }
            }
        }
        viewModelScope.launch {
            while (isActive) {
                runCatching { monitorRepository.refreshAlerts() }
                delay(ALERT_POLL_INTERVAL_MILLIS)
            }
        }
    }

    fun onContinueFromWelcome() {
        _uiState.update { it.copy(step = MonitorRegistrationStep.EnterCode) }
    }

    fun onInviteCodeChange(code: String) {
        _uiState.update { it.copy(inviteCode = code, codeError = null) }
    }

    fun onSubmitCode() {
        val code = _uiState.value.inviteCode.trim()
        if (code.isBlank()) {
            _uiState.update { it.copy(codeError = "Ingresa el codigo de invitacion recibido.") }
            return
        }
        if (!INVITE_CODE_PATTERN.matches(code)) {
            _uiState.update { it.copy(codeError = "Formato de codigo invalido (ej. ABC-123).") }
            return
        }
        _uiState.update {
            it.copy(
                inviteCode = code,
                codeError = null,
                step = MonitorRegistrationStep.ReviewPermissions,
            )
        }
    }

    fun onNotificationStatus(status: PermissionStatus) {
        _uiState.update { it.copy(notificationStatus = status) }
    }

    fun onAcceptPermissionsAndContinue() {
        if (_uiState.value.notificationStatus == PermissionStatus.Granted) {
            _uiState.update { it.copy(step = MonitorRegistrationStep.ConfirmLink) }
        }
    }

    fun onConfirmLink() {
        if (_uiState.value.isSubmitting) return
        val code = _uiState.value.inviteCode
        if (code.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            runCatching { monitorRepository.linkWithCode(code) }
            _uiState.update { it.copy(isSubmitting = false) }
        }
    }

    fun onRevokeLink() {
        viewModelScope.launch {
            runCatching { monitorRepository.revokeLink() }
        }
    }

    fun onAcknowledgeAlert(alertId: String) {
        viewModelScope.launch {
            runCatching { monitorRepository.acknowledgeAlert(alertId) }
        }
    }

    fun onCloseIncident(alertId: String) {
        viewModelScope.launch {
            runCatching { monitorRepository.closeIncident(alertId) }
        }
    }

    fun onBackToDashboard() {
        _uiState.update {
            it.copy(dismissedIncidentId = it.openIncident?.id ?: it.dismissedIncidentId)
        }
    }

    fun onViewLocation(alert: MonitorAlert) {
        viewModelScope.launch { _effects.emit(MonitorHomeUiEffect.ViewLocation(alert)) }
    }

    fun onCallDriver(phone: String) {
        viewModelScope.launch { _effects.emit(MonitorHomeUiEffect.CallDriver(phone)) }
    }

    fun onShareLocation(alert: MonitorAlert) {
        viewModelScope.launch { _effects.emit(MonitorHomeUiEffect.ShareLocation(alert)) }
    }

    fun onSendMessage(phone: String) {
        viewModelScope.launch { _effects.emit(MonitorHomeUiEffect.SendMessage(phone)) }
    }

    fun observeIncident(incidentId: String) {
        if (observedLogAlertId == incidentId) return
        observedLogAlertId = incidentId
        viewModelScope.launch {
            monitorRepository.observeIncidentLog(incidentId).collect { entries ->
                _uiState.update { it.copy(incidentLog = entries) }
            }
        }
        viewModelScope.launch {
            val deviceLocation = runCatching {
                deviceStatusProvider.currentStatus()
            }.getOrNull()?.location
            val alert = _uiState.value.alerts.firstOrNull { it.id == incidentId }
            val alertLat = alert?.latitude
            val alertLng = alert?.longitude
            val distance = if (deviceLocation != null && alertLat != null && alertLng != null) {
                GeoMath.distanceMeters(
                    deviceLocation,
                    Location(latitude = alertLat, longitude = alertLng, accuracyMeters = null),
                )
            } else {
                null
            }
            _uiState.update { it.copy(incidentDistanceMeters = distance) }
        }
    }

    private companion object {
        const val ALERT_POLL_INTERVAL_MILLIS = 30_000L
        val INVITE_CODE_PATTERN = Regex("^[A-Za-z0-9]{3,}-[A-Za-z0-9]{3,}$")
    }
}
