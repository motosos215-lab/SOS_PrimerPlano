package com.motosos.driver.domain.trip

import com.motosos.driver.domain.device.DeviceStatusProvider
import com.motosos.driver.domain.repository.ContactRepository
import kotlinx.coroutines.flow.first

fun interface RuntimePermissionValidator {
    suspend fun hasRequiredPermissions(): Boolean
}

data class TripReadiness(
    val locationAvailable: Boolean,
    val permissionsGranted: Boolean,
    val primaryContactConfigured: Boolean,
    val smartwatchConnected: Boolean,
    val batteryAboveMinimum: Boolean,
) {
    val ready: Boolean
        get() = locationAvailable &&
            permissionsGranted &&
            primaryContactConfigured &&
            batteryAboveMinimum
}

class TripReadinessValidator(
    private val permissionValidator: RuntimePermissionValidator,
    private val deviceStatusProvider: DeviceStatusProvider,
    private val contactRepository: ContactRepository,
    private val minBatteryPercent: Int,
) {
    suspend fun validate(): TripReadiness {
        val device = deviceStatusProvider.currentStatus()
        val contacts = contactRepository.observeEmergencyContacts().first()
        return TripReadiness(
            locationAvailable = device.locationAvailable,
            permissionsGranted = permissionValidator.hasRequiredPermissions(),
            primaryContactConfigured = contacts.isNotEmpty(),
            smartwatchConnected = device.smartwatchConnected,
            batteryAboveMinimum = device.batteryPercent < 0 ||
                device.batteryPercent >= minBatteryPercent,
        )
    }
}
