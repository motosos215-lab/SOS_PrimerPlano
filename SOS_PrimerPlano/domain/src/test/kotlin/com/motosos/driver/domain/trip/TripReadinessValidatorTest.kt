package com.motosos.driver.domain.trip

import com.motosos.driver.domain.device.DeviceStatus
import com.motosos.driver.domain.device.DeviceStatusProvider
import com.motosos.driver.domain.model.EmergencyContact
import com.motosos.driver.domain.model.Location
import com.motosos.driver.domain.repository.ContactRepository
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TripReadinessValidatorTest {

    private val contact = EmergencyContact("1", "Ana", "5551234567")

    @Test
    fun `ready when every requirement is satisfied`() = runBlocking {
        val validator = validator(
            permissionGranted = true,
            device = DeviceStatus(
                location = Location(19.4326, -99.1332, accuracyMeters = 5f),
                locationAvailable = true,
                batteryPercent = 80,
                smartwatchConnected = true,
            ),
            contacts = listOf(contact),
        )

        val readiness = validator.validate()

        assertTrue(readiness.ready)
    }

    @Test
    fun `not ready when location is unavailable`() = runBlocking {
        val validator = validator(
            permissionGranted = true,
            device = DeviceStatus(location = null, locationAvailable = false, batteryPercent = 80),
            contacts = listOf(contact),
        )

        assertFalse(validator.validate().ready)
    }

    @Test
    fun `not ready when permissions are missing`() = runBlocking {
        val validator = validator(
            permissionGranted = false,
            device = DeviceStatus(
                location = Location(19.4326, -99.1332, accuracyMeters = 5f),
                locationAvailable = true,
                batteryPercent = 80,
            ),
            contacts = listOf(contact),
        )

        assertFalse(validator.validate().ready)
    }

    @Test
    fun `not ready without a primary contact`() = runBlocking {
        val validator = validator(
            permissionGranted = true,
            device = DeviceStatus(
                location = Location(19.4326, -99.1332, accuracyMeters = 5f),
                locationAvailable = true,
                batteryPercent = 80,
            ),
            contacts = emptyList(),
        )

        assertFalse(validator.validate().ready)
    }

    @Test
    fun `not ready when battery is below the minimum`() = runBlocking {
        val validator = validator(
            permissionGranted = true,
            device = DeviceStatus(
                location = Location(19.4326, -99.1332, accuracyMeters = 5f),
                locationAvailable = true,
                batteryPercent = 5,
            ),
            contacts = listOf(contact),
        )

        assertFalse(validator.validate().ready)
    }

    @Test
    fun `unknown battery level does not block the trip`() = runBlocking {
        val validator = validator(
            permissionGranted = true,
            device = DeviceStatus(
                location = Location(19.4326, -99.1332, accuracyMeters = 5f),
                locationAvailable = true,
                batteryPercent = -1,
            ),
            contacts = listOf(contact),
        )

        assertTrue(validator.validate().ready)
    }

    @Test
    fun `smartwatch state is reported but does not block the trip`() = runBlocking {
        val validator = validator(
            permissionGranted = true,
            device = DeviceStatus(
                location = Location(19.4326, -99.1332, accuracyMeters = 5f),
                locationAvailable = true,
                batteryPercent = 80,
                smartwatchConnected = false,
            ),
            contacts = listOf(contact),
        )

        val readiness = validator.validate()

        assertFalse(readiness.smartwatchConnected)
        assertTrue(readiness.ready)
    }

    private fun validator(
        permissionGranted: Boolean,
        device: DeviceStatus,
        contacts: List<EmergencyContact>,
    ): TripReadinessValidator {
        val permissions = RuntimePermissionValidator { permissionGranted }
        val deviceProvider = object : DeviceStatusProvider {
            override suspend fun currentStatus(): DeviceStatus = device
        }
        val contactRepository = object : ContactRepository {
            override fun observeEmergencyContacts() = flowOf(contacts)
        }
        return TripReadinessValidator(permissions, deviceProvider, contactRepository, MIN_BATTERY_PERCENT)
    }

    private companion object {
        const val MIN_BATTERY_PERCENT = 15
    }
}
