package com.motosos.driver.ui.monitor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motosos.driver.core.permissions.PermissionStatus
import com.motosos.driver.domain.repository.MonitorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MonitorHomeViewModel @Inject constructor(
    private val monitorRepository: MonitorRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MonitorHomeUiState())
    val uiState: StateFlow<MonitorHomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            monitorRepository.observeLink().collect { link ->
                _uiState.update { it.copy(link = link) }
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

    private companion object {
        val INVITE_CODE_PATTERN = Regex("^[A-Za-z0-9]{3,}-[A-Za-z0-9]{3,}$")
    }
}
