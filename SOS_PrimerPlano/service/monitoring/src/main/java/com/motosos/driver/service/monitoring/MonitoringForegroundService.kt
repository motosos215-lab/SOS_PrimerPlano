package com.motosos.driver.service.monitoring

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.motosos.driver.core.permissions.TripPermissionGate
import com.motosos.driver.domain.device.DeviceStatusProvider
import com.motosos.driver.domain.model.IncidentType
import com.motosos.driver.domain.model.Location
import com.motosos.driver.domain.repository.TripRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MonitoringForegroundService : Service() {

    @Inject
    lateinit var tripPermissionGate: TripPermissionGate

    @Inject
    lateinit var tripRepository: TripRepository

    @Inject
    lateinit var deviceStatusProvider: DeviceStatusProvider

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampler = TripSampler()
    private var locationManager: LocationManager? = null

    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: android.location.Location) {
            onNewLocation(location)
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

        override fun onProviderEnabled(provider: String) = Unit

        override fun onProviderDisabled(provider: String) = Unit
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_MONITORING -> startMonitoring()
            ACTION_CHECK_PERMISSIONS -> validateCriticalPermissions()
            ACTION_STOP_MONITORING -> stopSelf(startId)
            else -> stopSelf(startId)
        }
        return START_STICKY
    }

    override fun onDestroy() {
        locationManager?.removeUpdates(locationListener)
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startMonitoring() {
        createNotificationChannel(CHANNEL_ACTIVE)
        val notification = NotificationCompat.Builder(this, CHANNEL_ACTIVE)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle("Monitoreo activo")
            .setContentText("MotoSOS esta vigilando tu viaje.")
            .setOngoing(true)
            .build()
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION,
        )
        validateCriticalPermissions()
        sampler.start()
        serviceScope.launch {
            val status = deviceStatusProvider.currentStatus()
            runCatching { tripRepository.createTrip(status.location) }
        }
        val manager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        locationManager = manager
        if (hasLocationPermission()) {
            manager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                MIN_TIME_MILLIS,
                MIN_DISTANCE_METERS,
                locationListener,
                Looper.getMainLooper(),
            )
        }
    }

    private fun onNewLocation(location: android.location.Location) {
        serviceScope.launch {
            val device = deviceStatusProvider.currentStatus()
            val result = sampler.onSample(
                location = location.toDomain(),
                batteryPercent = device.batteryPercent,
                smartwatchConnected = device.smartwatchConnected,
            )
            tripRepository.publishTripStats(result.stats)
            if (result.detectedAccident) {
                runCatching {
                    tripRepository.reportIncident(IncidentType.PossibleAccident, location.toDomain())
                }
            }
        }
    }

    private fun validateCriticalPermissions() {
        serviceScope.launch {
            val missing = tripPermissionGate.validateForTripStart()
            if (missing.isNotEmpty()) {
                notifyPermissionIssue()
                stopSelf()
            }
        }
    }

    private fun notifyPermissionIssue() {
        createNotificationChannel(CHANNEL_ISSUE)
        val notification = NotificationCompat.Builder(this, CHANNEL_ISSUE)
            .setSmallIcon(android.R.drawable.stat_notify_error)
            .setContentTitle("Monitoreo detenido")
            .setContentText("Faltan permisos criticos para continuar vigilando tu viaje.")
            .setAutoCancel(true)
            .build()
        try {
            getSystemService(NotificationManager::class.java)?.notify(NOTIFICATION_ID, notification)
        } catch (ignored: SecurityException) {
        }
    }

    private fun createNotificationChannel(channelId: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val importance = if (channelId == CHANNEL_ISSUE) {
            NotificationManager.IMPORTANCE_HIGH
        } else {
            NotificationManager.IMPORTANCE_LOW
        }
        val channel = NotificationChannel(channelId, "Monitoreo MotoSOS", importance)
        getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    private fun android.location.Location.toDomain(): Location =
        Location(
            latitude = latitude,
            longitude = longitude,
            accuracyMeters = if (hasAccuracy()) accuracy else null,
        )

    companion object {
        const val ACTION_START_MONITORING = "com.motosos.driver.action.START_MONITORING"
        const val ACTION_CHECK_PERMISSIONS = "com.motosos.driver.action.CHECK_PERMISSIONS"
        const val ACTION_STOP_MONITORING = "com.motosos.driver.action.STOP_MONITORING"

        const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ACTIVE = "monitoring_active"
        private const val CHANNEL_ISSUE = "monitoring_issue"
        private const val MIN_TIME_MILLIS = 5_000L
        private const val MIN_DISTANCE_METERS = 5f

        fun createStartIntent(context: Context): Intent =
            Intent(context, MonitoringForegroundService::class.java).apply {
                action = ACTION_START_MONITORING
            }

        fun createStopIntent(context: Context): Intent =
            Intent(context, MonitoringForegroundService::class.java).apply {
                action = ACTION_STOP_MONITORING
            }
    }
}
