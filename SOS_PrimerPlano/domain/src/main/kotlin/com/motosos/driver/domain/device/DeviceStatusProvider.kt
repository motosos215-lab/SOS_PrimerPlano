package com.motosos.driver.domain.device

import com.motosos.driver.domain.model.Location

data class DeviceStatus(
    val location: Location? = null,
    val locationAvailable: Boolean = false,
    val batteryPercent: Int = -1,
    val smartwatchConnected: Boolean = false,
)

interface DeviceStatusProvider {
    suspend fun currentStatus(): DeviceStatus
}
