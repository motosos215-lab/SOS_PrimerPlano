package com.motosos.driver.ui.permissions

import com.motosos.driver.core.permissions.AndroidPermission
import com.motosos.driver.core.permissions.PermissionChecker
import com.motosos.driver.core.permissions.PermissionStatus
import com.motosos.driver.core.permissions.android.AndroidPermissionChecker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

fun interface PermissionRequester {
    fun launch(permissions: Array<String>)
}

class PermissionRequestCoordinator(
    private val checker: PermissionChecker,
    private val rationaleResolver: (String) -> Boolean,
    private val platformPermissions: (AndroidPermission) -> List<String> =
        { AndroidPermissionChecker.platformPermissions(it) },
) {
    private var requester: PermissionRequester? = null
    private val requestedOnce = mutableSetOf<AndroidPermission>()
    private var lastRequested: List<AndroidPermission> = emptyList()

    private val _statuses = MutableStateFlow<Map<AndroidPermission, PermissionStatus>>(emptyMap())
    val statuses: StateFlow<Map<AndroidPermission, PermissionStatus>> = _statuses.asStateFlow()

    fun attach(requester: PermissionRequester) {
        this.requester = requester
    }

    suspend fun refresh(permissions: List<AndroidPermission>) {
        _statuses.value = permissions.associateWith { permission ->
            checker.getStatus(permission)
        }
    }

    fun request(permissions: List<AndroidPermission>) {
        val platform = permissions
            .flatMap(platformPermissions)
            .toTypedArray()
        if (platform.isEmpty()) return
        lastRequested = permissions
        requestedOnce.addAll(permissions)
        requester?.launch(platform)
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
        val platform = platformPermissions(permission)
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
