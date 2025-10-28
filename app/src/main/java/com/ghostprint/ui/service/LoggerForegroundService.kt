package com.ghostprint.ui.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.ghostprint.ui.R
import com.ghostprint.ui.sensing.SensorLogger

/**
 * Foreground service that keeps SensorLogger alive.
 * Uses foregroundServiceType="dataSync" in the manifest.
 */
class LoggerForegroundService : Service() {

    private lateinit var sensorLogger: SensorLogger

    override fun onCreate() {
        super.onCreate()
        sensorLogger = SensorLogger(this)
        startForeground(NOTIFICATION_ID, buildNotification())
        sensorLogger.start()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onDestroy() {
        sensorLogger.stop()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(): Notification {
        val channelId = "ghostprint_logger"
        val channelName = "GhostPrint Background Logger"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, channelName, NotificationManager.IMPORTANCE_LOW
            )
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification) // ensure this exists
            .setContentTitle("GhostPrint")
            .setContentText("Logging sensors in background")
            .setOngoing(true)
            .build()
    }

    private companion object {
        const val NOTIFICATION_ID = 1001
    }
}