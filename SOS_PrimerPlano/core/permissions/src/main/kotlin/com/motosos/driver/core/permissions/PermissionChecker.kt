package com.motosos.driver.core.permissions

fun interface PermissionChecker {
    suspend fun getStatus(permission: AndroidPermission): PermissionStatus
}
