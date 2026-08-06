package com.motosos.driver.ui.permissions

import com.motosos.driver.core.permissions.AndroidPermission
import com.motosos.driver.core.permissions.PermissionChecker
import com.motosos.driver.core.permissions.PermissionStatus
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class PermissionRequestCoordinatorTest {

    private val checker = object : PermissionChecker {
        override suspend fun getStatus(permission: AndroidPermission): PermissionStatus =
            PermissionStatus.Denied
    }

    private val mapper: (AndroidPermission) -> List<String> = { permission ->
        listOf("perm_${permission.name.lowercase()}")
    }

    @Test
    fun `request launches platform permissions in the given order`() {
        val requester = RecordingRequester()
        val coordinator = PermissionRequestCoordinator(checker, rationaleResolver = { false }, mapper)

        coordinator.attach(requester)
        coordinator.request(
            listOf(
                AndroidPermission.ForegroundLocation,
                AndroidPermission.BackgroundLocation,
                AndroidPermission.Notifications,
            ),
        )

        assertEquals(
            listOf("perm_foregroundlocation", "perm_backgroundlocation", "perm_notifications"),
            requester.lastRequested.toList(),
        )
    }

    @Test
    fun `granted result maps to granted status`() {
        val coordinator = PermissionRequestCoordinator(checker, rationaleResolver = { false }, mapper)
        coordinator.attach(RecordingRequester())

        coordinator.request(listOf(AndroidPermission.Notifications))
        coordinator.onResult(mapOf("perm_notifications" to true))

        assertEquals(
            PermissionStatus.Granted,
            coordinator.statuses.value[AndroidPermission.Notifications],
        )
    }

    @Test
    fun `denied result with rationale maps to denied status`() {
        val coordinator = PermissionRequestCoordinator(checker, rationaleResolver = { true }, mapper)
        coordinator.attach(RecordingRequester())

        coordinator.request(listOf(AndroidPermission.Notifications))
        coordinator.onResult(mapOf("perm_notifications" to false))

        assertEquals(
            PermissionStatus.Denied,
            coordinator.statuses.value[AndroidPermission.Notifications],
        )
    }

    @Test
    fun `denied result without rationale maps to permanently denied status`() {
        val coordinator = PermissionRequestCoordinator(checker, rationaleResolver = { false }, mapper)
        coordinator.attach(RecordingRequester())

        coordinator.request(listOf(AndroidPermission.Notifications))
        coordinator.onResult(mapOf("perm_notifications" to false))

        assertEquals(
            PermissionStatus.PermanentlyDenied,
            coordinator.statuses.value[AndroidPermission.Notifications],
        )
    }

    @Test
    fun `refresh maps permissions through the checker`() = runBlocking {
        val checker = object : PermissionChecker {
            override suspend fun getStatus(permission: AndroidPermission): PermissionStatus =
                if (permission == AndroidPermission.Notifications) {
                    PermissionStatus.Granted
                } else {
                    PermissionStatus.Denied
                }
        }
        val coordinator = PermissionRequestCoordinator(checker, rationaleResolver = { false }, mapper)

        coordinator.refresh(listOf(AndroidPermission.Notifications, AndroidPermission.BluetoothConnect))

        assertEquals(
            PermissionStatus.Granted,
            coordinator.statuses.value[AndroidPermission.Notifications],
        )
        assertEquals(
            PermissionStatus.Denied,
            coordinator.statuses.value[AndroidPermission.BluetoothConnect],
        )
    }

    private class RecordingRequester : PermissionRequester {
        var lastRequested: List<String> = emptyList()

        override fun launch(permissions: Array<String>) {
            lastRequested = permissions.toList()
        }
    }
}
