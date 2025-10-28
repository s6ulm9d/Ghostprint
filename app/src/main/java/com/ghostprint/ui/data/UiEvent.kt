package com.ghostprint.ui.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ui_events")
data class UiEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val timestamp: Long,
    val packageName: String,
    val className: String,
    val eventType: String,
    val scrollX: Int? = null,
    val scrollY: Int? = null
)