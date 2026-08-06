package com.motosos.driver.ui.permissions

import com.motosos.driver.core.permissions.AndroidPermission
import com.motosos.driver.core.permissions.PermissionStatus

fun AndroidPermission.title(): String = when (this) {
    AndroidPermission.ForegroundLocation -> "Ubicacion en primer plano"
    AndroidPermission.BackgroundLocation -> "Ubicacion en segundo plano"
    AndroidPermission.ActivityRecognition -> "Deteccion de actividad"
    AndroidPermission.Notifications -> "Notificaciones"
    AndroidPermission.BluetoothConnect -> "Bluetooth"
}

fun AndroidPermission.description(): String = when (this) {
    AndroidPermission.ForegroundLocation -> "Permite ubicar el vehiculo durante el viaje."
    AndroidPermission.BackgroundLocation -> "Solo se usa mientras el viaje esta activo."
    AndroidPermission.ActivityRecognition -> "Ayuda a detectar posibles incidentes."
    AndroidPermission.Notifications -> "Mantiene visible el monitoreo de seguridad."
    AndroidPermission.BluetoothConnect -> "Permite vincular el smartwatch de seguridad."
}

fun PermissionStatus.label(): String = when (this) {
    PermissionStatus.Granted -> "Concedido"
    PermissionStatus.Denied -> "Denegado"
    PermissionStatus.PermanentlyDenied -> "Denegado permanentemente"
    PermissionStatus.NotRequired -> "No requerido"
}
