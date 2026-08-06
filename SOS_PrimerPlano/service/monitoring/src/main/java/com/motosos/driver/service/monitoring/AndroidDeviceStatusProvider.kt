package com.motosos.driver.service.monitoring

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.motosos.driver.domain.device.DeviceStatus
import com.motosos.driver.domain.device.DeviceStatusProvider
import com.motosos.driver.domain.model.Location
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidDeviceStatusProvider @Inject constructor(
    private val context: Context,
) : DeviceStatusProvider {

    override suspend fun currentStatus(): DeviceStatus {
        val location = lastKnownLocation()
        return DeviceStatus(
            location = location,
            locationAvailable = location != null,
            batteryPercent = batteryPercent(),
            smartwatchConnected = isSmartwatchConnected(),
        )
    }

    private fun lastKnownLocation(): Location? {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null
        if (!hasLocationPermission()) return null
        return (manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            ?: manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER))
            ?.let(::toDomain)
    }

    private fun batteryPercent(): Int {
        val manager = context.getSystemService(Context.BATTERY_SERVICE)
            as? android.os.BatteryManager ?: return -1
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) return -1
        return manager.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY)
    }

    private fun isSmartwatchConnected(): Boolean {
        val adapter = BluetoothAdapter.getDefaultAdapter() ?: return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !hasBluetoothPermission()) {
            return false
        }
        return adapter.bondedDevices.orEmpty().any { device ->
            device.name.orEmpty().contains("watch", ignoreCase = true)
        }
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    private fun hasBluetoothPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
            PackageManager.PERMISSION_GRANTED

    private fun toDomain(location: android.location.Location): Location =
        Location(
            latitude = location.latitude,
            longitude = location.longitude,
            accuracyMeters = if (location.hasAccuracy()) location.accuracy else null,
        )
}
