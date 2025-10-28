package com.ghostprint.ui.accessibility

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.util.Log
import com.ghostprint.ui.data.AppDatabase
import com.ghostprint.ui.data.UiEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GhostPrintAccessibilityService : AccessibilityService() {

    private val ioScope = CoroutineScope(Dispatchers.IO)
    private lateinit var db: AppDatabase

    override fun onServiceConnected() {
        super.onServiceConnected()
        db = AppDatabase.getInstance(this)
        Log.d("GhostPrintAcc", "Accessibility service connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val ts = System.currentTimeMillis()
        val pkg = event.packageName?.toString() ?: "unknown"
        val cls = event.className?.toString() ?: "unknown"

        val uiEvent: UiEvent? = when (event.eventType) {
            AccessibilityEvent.TYPE_VIEW_SCROLLED -> UiEvent(
                timestamp = ts, packageName = pkg, className = cls, eventType = "scroll",
                scrollX = event.scrollX, scrollY = event.scrollY
            )
            AccessibilityEvent.TYPE_VIEW_CLICKED -> UiEvent(
                timestamp = ts, packageName = pkg, className = cls, eventType = "click"
            )
            AccessibilityEvent.TYPE_VIEW_LONG_CLICKED -> UiEvent(
                timestamp = ts, packageName = pkg, className = cls, eventType = "long_click"
            )
            AccessibilityEvent.TYPE_TOUCH_INTERACTION_START -> UiEvent(
                timestamp = ts, packageName = pkg, className = cls, eventType = "touch_start"
            )
            AccessibilityEvent.TYPE_TOUCH_INTERACTION_END -> UiEvent(
                timestamp = ts, packageName = pkg, className = cls, eventType = "touch_end"
            )
            AccessibilityEvent.TYPE_GESTURE_DETECTION_START -> UiEvent(
                timestamp = ts, packageName = pkg, className = cls, eventType = "gesture_start"
            )
            AccessibilityEvent.TYPE_GESTURE_DETECTION_END -> UiEvent(
                timestamp = ts, packageName = pkg, className = cls, eventType = "gesture_end"
            )
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> UiEvent(
                timestamp = ts, packageName = pkg, className = cls, eventType = "window_change"
            )
            else -> null
        }

        if (uiEvent != null) {
            ioScope.launch { db.uiEventDao().insert(uiEvent) }
        }
    }

    override fun onInterrupt() {
        Log.d("GhostPrintAcc", "Accessibility service interrupted")
    }
}