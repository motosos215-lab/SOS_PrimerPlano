package com.motosos.driver.ui.permissions

import androidx.activity.compose.ManagedActivityResultLauncher
import com.motosos.driver.core.permissions.AndroidPermission
import com.motosos.driver.core.permissions.PermissionChecker
import com.motosos.driver.core.permissions.PermissionStatus
import com.motosos.driver.core.permissions.android.AndroidPermissionChecker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PermissionRequestCoordinator(
    private val checker: PermissionChecker,
    private val rationaleResolver: (String) -> Boolean,
) {
    private var launcher: ManagedActivityResultLauncher<Array<String>, Map<String, Boolean>>? = null
    private val requestedOnce = mutableSetOf<AndroidPermission>()
    private var lastRequested: List<AndroidPermission> = emptyList()

    private val _statuses = MutableStateFlow<Map<AndroidPermission, PermissionStatus>>(emptyMap())
    val statuses: StateFlow<Map<AndroidPermission, PermissionStatus>> = _statuses.asStateFlow()

    fun attach(
        launcher: ManagedActivityResultLauncher<Array<String>, Map<String, Boolean>>,
    ) {
        this.launcher = launcher
    }

    suspend fun refresh(permissions: List<AndroidPermission>) {
        _statuses.value = permissions.associateWith { permission ->
            checker.getStatus(permission)
        }
    }

    fun request(permissions: List<AndroidPermission>) {
        val platform = permissions
            .flatMap { AndroidPermissionChecker.platformPermissions(it) }
            .toTypedArray()
        if (platform.isEmpty()) return
        lastRequested = permissions
        requestedOnce.addAll(permissions)
        launcher?.launch(platform)
    }

    fun onResult(result: Map<String, Boolean>) {
        _statuses.value = lastRequested.associate { permission ->
            permission to resolveStatus(permission, result)
        }
    }

    private fun resolveStatus(
        permission: AndroidPermission,
        result: Map<String, Boolean>,
    ): PermissionStatus {
        val platform = AndroidPermissionChecker.platformPermissions(permission)
        val granted = platform.all { result[it] == true }
        val permanent = !granted &&
            requestedOnce.contains(permission) &&
            platform.none { rationaleResolver(it) }
        return when {
            granted -> PermissionStatus.Granted
            permanent -> PermissionStatus.PermanentlyDenied
            else -> PermissionStatus.Denied
        }
    }
}
