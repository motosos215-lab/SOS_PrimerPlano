package com.motosos.driver.core.permissions

data class PermissionRequirement(
    val permission: AndroidPermission,
    val critical: Boolean,
    val reason: String,
)
