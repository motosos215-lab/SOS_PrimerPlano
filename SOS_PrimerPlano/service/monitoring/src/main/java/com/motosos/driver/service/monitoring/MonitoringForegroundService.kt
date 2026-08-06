package com.motosos.driver.service.monitoring

import android.app.Service
import android.content.Intent
import android.os.IBinder

class MonitoringForegroundService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return when (intent?.action) {
            ACTION_START_MONITORING -> START_STICKY
            ACTION_STOP_MONITORING -> {
                stopSelf(startId)
                START_NOT_STICKY
            }
            else -> {
                stopSelf(startId)
                START_NOT_STICKY
            }
        }
    }

    companion object {
        const val ACTION_START_MONITORING = "com.motosos.driver.action.START_MONITORING"
        const val ACTION_STOP_MONITORING = "com.motosos.driver.action.STOP_MONITORING"
    }
}
