package com.ghostprint.ui.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "touch_events")
data class TouchEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @ColumnInfo(name = "timestamp") val ts: Long,
    val x: Float,
    val y: Float,
    val pressure: Float? = null,
    val action: String
)