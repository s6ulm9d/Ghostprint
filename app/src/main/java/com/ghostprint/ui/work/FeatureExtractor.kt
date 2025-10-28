package com.ghostprint.ui.work

import com.ghostprint.ui.data.TouchEvent

class FeatureExtractor {
    fun extractFeatures(events: List<TouchEvent>): FloatArray {
        if (events.isEmpty()) return floatArrayOf(0f, 0f, 0f)

        val count = events.size.toFloat()
        val avgX = events.map { it.x.toDouble() }.average().toFloat()
        val avgY = events.map { it.y.toDouble() }.average().toFloat()

        return floatArrayOf(count, avgX, avgY)
    }
}