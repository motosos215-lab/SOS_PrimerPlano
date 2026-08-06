package com.motosos.driver.core.permissions

class TripPermissionGate(
    private val permissionChecker: PermissionChecker,
) {
    suspend fun validateForTripStart(): List<PermissionRequirement> = buildList {
        requireGranted(
            permission = AndroidPermission.ForegroundLocation,
            reason = "La ubicacion en primer plano es obligatoria para iniciar el viaje.",
        )
        requireGranted(
            permission = AndroidPermission.BackgroundLocation,
            reason = "La ubicacion en segundo plano solo se usa durante viajes activos.",
        )
        requireGranted(
            permission = AndroidPermission.Notifications,
            reason = "Las notificaciones mantienen visible el monitoreo de seguridad.",
        )
        requireGranted(
            permission = AndroidPermission.ActivityRecognition,
            reason = "Los sensores ayudan a detectar posibles incidentes.",
        )
    }

    private suspend fun MutableList<PermissionRequirement>.requireGranted(
        permission: AndroidPermission,
        reason: String,
    ) {
        if (permissionChecker.getStatus(permission) !is PermissionStatus.Granted) {
            add(PermissionRequirement(permission = permission, critical = true, reason = reason))
        }
    }
}
