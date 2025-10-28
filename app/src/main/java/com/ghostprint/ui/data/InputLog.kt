package com.ghostprint.ui.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "input_logs")
data class InputLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val timestamp: Long,
    val keyCode: Int? = null,
    val unicodeChar: Int? = null,
    val pkg: String? = null,
    val cls: String? = null,
    val x: Int? = null,
    val y: Int? = null,
    val text: String? = null,
    val type: String,
    val message: String
)