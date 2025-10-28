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
 * Declared in the manifest with foregroundServiceType="dataSync".
 */
class LoggerForegroundService : Service() {

    private lateinit var sensorLogger: SensorLogger

    override fun onCreate() {
        super.onCreate()
        sensorLogger = SensorLogger(this)

        // Start as a foreground service immediately with a valid notification
        val notification = buildNotification()
        startForeground(NOTIFICATION_ID, notification)

        // Begin logging
        sensorLogger.start()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Service will be restarted if killed by the system
        return START_STICKY
    }

    override fun onDestroy() {
        // Stop logging cleanly
        if (::sensorLogger.isInitialized) {
            sensorLogger.stop()
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    /**
     * Builds the persistent notification required for a foreground service.
     */
    private fun buildNotification(): Notification {
        val channelId = CHANNEL_ID
        val channelName = "GhostPrint Background Logger"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps GhostPrint sensor logging active in the background"
                setShowBadge(false)
            }

            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification) // must exist in res/drawable
            .setContentTitle("GhostPrint Active")
            .setContentText("Monitoring input and sensor activity")
            .setOngoing(true)
            .setCategory(Notification.CATEGORY_SERVICE)
            .build()
    }

    private companion object {
        const val NOTIFICATION_ID = 1001
        const val CHANNEL_ID = "ghostprint_logger"
    }
}