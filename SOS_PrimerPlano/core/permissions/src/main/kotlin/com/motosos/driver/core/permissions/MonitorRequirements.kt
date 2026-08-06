package com.motosos.driver.core.permissions

object MonitorRequirements {
    val alerting: List<PermissionRequirement> = listOf(
        PermissionRequirement(
            permission = AndroidPermission.Notifications,
            critical = true,
            reason = "Las notificaciones son necesarias para recibir alertas de incidentes.",
        ),
    )
}
