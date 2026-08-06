package com.motosos.driver.core.permissions

object TripRequirements {
    val driverStart: List<PermissionRequirement> = listOf(
        PermissionRequirement(
            permission = AndroidPermission.ForegroundLocation,
            critical = true,
            reason = "La ubicacion en primer plano es obligatoria para iniciar el viaje.",
        ),
        PermissionRequirement(
            permission = AndroidPermission.BackgroundLocation,
            critical = true,
            reason = "La ubicacion en segundo plano solo se usa durante viajes activos.",
        ),
        PermissionRequirement(
            permission = AndroidPermission.Notifications,
            critical = true,
            reason = "Las notificaciones mantienen visible el monitoreo de seguridad.",
        ),
        PermissionRequirement(
            permission = AndroidPermission.ActivityRecognition,
            critical = true,
            reason = "Los sensores ayudan a detectar posibles incidentes.",
        ),
    )
}
