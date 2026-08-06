package com.motosos.driver.core.permissions

sealed interface PermissionStatus {
    data object Granted : PermissionStatus
    data object Denied : PermissionStatus
    data object PermanentlyDenied : PermissionStatus
    data object NotRequired : PermissionStatus
}
