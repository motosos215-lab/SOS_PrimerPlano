package com.motosos.driver.core.permissions

class TripPermissionGate(
    private val permissionChecker: PermissionChecker,
) {
    suspend fun validateForTripStart(): List<PermissionRequirement> =
        TripRequirements.driverStart.filter {
            permissionChecker.getStatus(it.permission) !is PermissionStatus.Granted
        }
}
