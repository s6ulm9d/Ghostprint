package com.ghostprint.ui.work

import kotlin.math.sqrt

class FeatureExtractor {

    fun extractFeatures(events: List<TouchEvent>): FeatureVector {
        require(events.isNotEmpty()) { "No events to extract features from" }

        val startTime = events.first().timestamp
        val endTime = events.last().timestamp
        val eventCount = events.size

        val meanPressure = events.mapNotNull { it.pressure?.toDouble() }.average().takeIf { !it.isNaN() } ?: 0.0
        val meanSize = events.mapNotNull { it.size?.toDouble() }.average().takeIf { !it.isNaN() } ?: 0.0

        fun List<Float>.mean() = if (isEmpty()) 0.0 else this.map { it.toDouble() }.average()
        fun List<Float>.stdDev(): Double {
            if (isEmpty()) return 0.0
            val m = mean()
            return sqrt(this.map { (it - m).let { d -> d * d } }.average())
        }

        val accelX = events.map { it.accelX }
        val accelY = events.map { it.accelY }
        val accelZ = events.map { it.accelZ }
        val gyroX = events.map { it.gyroX }
        val gyroY = events.map { it.gyroY }
        val gyroZ = events.map { it.gyroZ }

        return FeatureVector(
            startTime = startTime,
            endTime = endTime,
            meanPressure = meanPressure,
            meanSize = meanSize,
            eventCount = eventCount,
            anomalyScore = 0.0, // placeholder until anomaly scoring integrated
            meanAccelX = accelX.mean(),
            meanAccelY = accelY.mean(),
            meanAccelZ = accelZ.mean(),
            stdAccelX = accelX.stdDev(),
            stdAccelY = accelY.stdDev(),
            stdAccelZ = accelZ.stdDev(),
            meanGyroX = gyroX.mean(),
            meanGyroY = gyroY.mean(),
            meanGyroZ = gyroZ.mean(),
            stdGyroX = gyroX.stdDev(),
            stdGyroY = gyroY.stdDev(),
            stdGyroZ = gyroZ.stdDev()
        )
    }
}