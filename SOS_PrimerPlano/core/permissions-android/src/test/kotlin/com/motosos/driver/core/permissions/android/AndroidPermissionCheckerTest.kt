package com.motosos.driver.core.permissions.android

import android.Manifest
import com.motosos.driver.core.permissions.AndroidPermission
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidPermissionCheckerTest {

    @Test
    fun `background location is required only from api 29`() {
        assertTrue(AndroidPermissionChecker.platformPermissions(AndroidPermission.BackgroundLocation, 28).isEmpty())
        assertEquals(
            listOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION),
            AndroidPermissionChecker.platformPermissions(AndroidPermission.BackgroundLocation, 29),
        )
    }

    @Test
    fun `notifications are required only from api 33`() {
        assertTrue(AndroidPermissionChecker.platformPermissions(AndroidPermission.Notifications, 32).isEmpty())
        assertEquals(
            listOf(Manifest.permission.POST_NOTIFICATIONS),
            AndroidPermissionChecker.platformPermissions(AndroidPermission.Notifications, 33),
        )
    }

    @Test
    fun `activity recognition is required only from api 29`() {
        assertTrue(AndroidPermissionChecker.platformPermissions(AndroidPermission.ActivityRecognition, 28).isEmpty())
        assertEquals(
            listOf(Manifest.permission.ACTIVITY_RECOGNITION),
            AndroidPermissionChecker.platformPermissions(AndroidPermission.ActivityRecognition, 29),
        )
    }

    @Test
    fun `bluetooth connect is required only from api 31`() {
        assertTrue(AndroidPermissionChecker.platformPermissions(AndroidPermission.BluetoothConnect, 30).isEmpty())
        assertEquals(
            listOf(Manifest.permission.BLUETOOTH_CONNECT),
            AndroidPermissionChecker.platformPermissions(AndroidPermission.BluetoothConnect, 31),
        )
    }

    @Test
    fun `foreground location is always required`() {
        assertEquals(
            listOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            ),
            AndroidPermissionChecker.platformPermissions(AndroidPermission.ForegroundLocation, 24),
        )
    }
}
