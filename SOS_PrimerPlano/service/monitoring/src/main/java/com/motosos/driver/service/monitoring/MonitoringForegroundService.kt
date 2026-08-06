package com.motosos.driver.service.monitoring

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.motosos.driver.core.permissions.PermissionChecker
import com.motosos.driver.core.permissions.TripPermissionGate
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
    lateinit var permissionChecker: PermissionChecker

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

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
    }

    private fun validateCriticalPermissions() {
        serviceScope.launch {
            val missing = TripPermissionGate(permissionChecker).validateForTripStart()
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

    companion object {
        const val ACTION_START_MONITORING = "com.motosos.driver.action.START_MONITORING"
        const val ACTION_CHECK_PERMISSIONS = "com.motosos.driver.action.CHECK_PERMISSIONS"
        const val ACTION_STOP_MONITORING = "com.motosos.driver.action.STOP_MONITORING"

        const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ACTIVE = "monitoring_active"
        private const val CHANNEL_ISSUE = "monitoring_issue"

        fun createStartIntent(context: Context): Intent =
            Intent(context, MonitoringForegroundService::class.java).apply {
                action = ACTION_START_MONITORING
            }
    }
}
