package com.ghostprint.ui.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.util.Log
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import com.ghostprint.ui.data.AppDatabase
import com.ghostprint.ui.data.InputLog
import com.ghostprint.ui.domain.AnomalyDetector
import com.ghostprint.ui.domain.SettingsStore
import com.ghostprint.ui.notification.NotificationUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GhostPrintAccessibilityService : AccessibilityService() {

    private val ioScope = CoroutineScope(Dispatchers.IO)
    private lateinit var db: AppDatabase
    private lateinit var detector: AnomalyDetector
    private lateinit var settings: SettingsStore

    override fun onServiceConnected() {
        super.onServiceConnected()
        db = AppDatabase.getInstance(this)
        detector = AnomalyDetector(this)
        settings = SettingsStore(this)

        serviceInfo = serviceInfo.apply {
            // Capture all event types from all apps
            eventTypes = AccessibilityEvent.TYPES_ALL_MASK
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            packageNames = null // null = listen to all packages
            flags = flags or
                    AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                    AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
        }

        NotificationUtils.ensureChannels(this)
        Log.d("GhostPrintService", "Service connected, listening to all apps")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (!settings.isConsentEnabled() || settings.isLoggingPaused()) return

        val ts = System.currentTimeMillis()
        val typeName = when (event.eventType) {
            AccessibilityEvent.TYPE_VIEW_CLICKED -> "view_click"
            AccessibilityEvent.TYPE_VIEW_LONG_CLICKED -> "view_long_click"
            AccessibilityEvent.TYPE_VIEW_SCROLLED -> "view_scroll"
            AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED -> "text_change"
            AccessibilityEvent.TYPE_VIEW_FOCUSED -> "view_focus"
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> "window_state"
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> "window_content"
            else -> "event_${event.eventType}"
        }

        val pkg = event.packageName?.toString() ?: "unknown"
        val cls = event.className?.toString() ?: "unknown"
        val text = event.text?.joinToString(" ") { it.toString() } ?: ""
        val msg = "pkg=$pkg cls=$cls text=$text"

        val isAnomaly = detector.onEventTimestamp(ts)

        ioScope.launch {
            db.inputLogDao().insert(InputLog(timestamp = ts, type = typeName, message = msg))
        }

        if (isAnomaly) {
            NotificationUtils.showAnomaly(this, "Interaction anomaly detected", "$typeName in $pkg")
        }

        Log.d("GhostPrintService", "[$ts] $typeName $msg anomaly=$isAnomaly")
    }

    override fun onKeyEvent(event: KeyEvent?): Boolean {
        if (event == null) return false
        if (!settings.isConsentEnabled() || settings.isLoggingPaused()) return false

        val ts = System.currentTimeMillis()
        val isDown = event.action == KeyEvent.ACTION_DOWN
        val type = if (isDown) "key_down" else "key_up"
        val msg = "code=${event.keyCode} unicode=${event.unicodeChar}"

        val isAnomaly = detector.onKeyTimestamp(ts, isDown)

        ioScope.launch {
            db.inputLogDao().insert(InputLog(timestamp = ts, type = type, message = msg))
        }

        if (isAnomaly) {
            NotificationUtils.showAnomaly(this, "Key timing anomaly", msg)
        }

        Log.d("GhostPrintService", "[$ts] $type $msg anomaly=$isAnomaly")
        return false
    }

    override fun onInterrupt() {
        Log.d("GhostPrintService", "Service interrupted")
    }
}