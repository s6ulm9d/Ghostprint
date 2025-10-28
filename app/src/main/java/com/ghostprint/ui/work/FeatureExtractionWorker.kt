package com.ghostprint.ui.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ghostprint.ui.data.AppDatabase
import com.ghostprint.ui.data.FeatureWindow

class FeatureExtractionWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = AppDatabase.getInstance(applicationContext)

        val entities = db.touchEventDao().getAll()
        if (entities.isEmpty()) return Result.success()

        val events = entities.map { e ->
            TouchEvent(
                timestamp = e.timestamp,
                x = e.x,
                y = e.y
            )
        }

        return try {
            val vector = FeatureExtractor().extractFeatures(events)

            val window = FeatureWindow(
                startTime = vector.startTime,
                endTime = vector.endTime,
                meanAccelX = vector.meanAccelX.toFloat(),
                meanAccelY = vector.meanAccelY.toFloat(),
                meanAccelZ = vector.meanAccelZ.toFloat(),
                stdAccelX = vector.stdAccelX.toFloat(),
                stdAccelY = vector.stdAccelY.toFloat(),
                stdAccelZ = vector.stdAccelZ.toFloat(),
                meanGyroX = vector.meanGyroX.toFloat(),
                meanGyroY = vector.meanGyroY.toFloat(),
                meanGyroZ = vector.meanGyroZ.toFloat(),
                stdGyroX = vector.stdGyroX.toFloat(),
                stdGyroY = vector.stdGyroY.toFloat(),
                stdGyroZ = vector.stdGyroZ.toFloat(),
                avgTouchVelocity = null,
                gestureDistance = null,
                tapCount = vector.eventCount
            )

            db.featureWindowDao().insert(window)
            Result.success()
        } catch (t: Throwable) {
            Result.failure()
        }
    }
}