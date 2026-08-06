package com.motosos.driver.core.permissions

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TripPermissionGateTest {

    @Test
    fun `trip start validation returns empty when all permissions are granted`() = runBlocking {
        val gate = TripPermissionGate(fakeChecker { PermissionStatus.Granted })

        val missing = gate.validateForTripStart()

        assertEquals(emptyList<PermissionRequirement>(), missing)
    }

    @Test
    fun `trip start validation reports only the missing permissions`() = runBlocking {
        val gate = TripPermissionGate(
            fakeChecker { permission ->
                if (permission == AndroidPermission.BackgroundLocation) {
                    PermissionStatus.Denied
                } else {
                    PermissionStatus.Granted
                }
            },
        )

        val missing = gate.validateForTripStart()

        assertEquals(listOf(AndroidPermission.BackgroundLocation), missing.map { it.permission })
    }

    @Test
    fun `reported requirements are critical`() = runBlocking {
        val gate = TripPermissionGate(fakeChecker { PermissionStatus.Denied })

        val missing = gate.validateForTripStart()

        assertTrue(missing.isNotEmpty())
        assertTrue(missing.all { it.critical })
    }

    @Test
    fun `validation order matches driver start requirements order`() = runBlocking {
        val gate = TripPermissionGate(fakeChecker { PermissionStatus.Denied })

        val missing = gate.validateForTripStart()

        assertEquals(TripRequirements.driverStart.map { it.permission }, missing.map { it.permission })
    }

    private fun fakeChecker(
        statusFor: (AndroidPermission) -> PermissionStatus,
    ): PermissionChecker = PermissionChecker { permission -> statusFor(permission) }
}
