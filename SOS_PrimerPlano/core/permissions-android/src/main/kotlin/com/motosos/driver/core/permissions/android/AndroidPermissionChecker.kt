package com.motosos.driver.core.permissions.android

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.motosos.driver.core.permissions.AndroidPermission
import com.motosos.driver.core.permissions.PermissionChecker
import com.motosos.driver.core.permissions.PermissionStatus

class AndroidPermissionChecker(
    private val context: Context,
    private val sdkInt: Int = Build.VERSION.SDK_INT,
) : PermissionChecker {

    override suspend fun getStatus(permission: AndroidPermission): PermissionStatus {
        val platform = platformPermissions(permission, sdkInt)
        if (platform.isEmpty()) {
            return PermissionStatus.NotRequired
        }
        val granted = platform.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        return if (granted) PermissionStatus.Granted else PermissionStatus.Denied
    }

    companion object {
        fun platformPermissions(
            permission: AndroidPermission,
            sdkInt: Int = Build.VERSION.SDK_INT,
        ): List<String> = when (permission) {
            AndroidPermission.ForegroundLocation -> listOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            )
            AndroidPermission.BackgroundLocation ->
                if (sdkInt >= Build.VERSION_CODES.Q) {
                    listOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                } else {
                    emptyList()
                }
            AndroidPermission.Notifications ->
                if (sdkInt >= Build.VERSION_CODES.TIRAMISU) {
                    listOf(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    emptyList()
                }
            AndroidPermission.ActivityRecognition ->
                if (sdkInt >= Build.VERSION_CODES.Q) {
                    listOf(Manifest.permission.ACTIVITY_RECOGNITION)
                } else {
                    emptyList()
                }
            AndroidPermission.BluetoothConnect ->
                if (sdkInt >= Build.VERSION_CODES.S) {
                    listOf(Manifest.permission.BLUETOOTH_CONNECT)
                } else {
                    emptyList()
                }
        }
    }
}
