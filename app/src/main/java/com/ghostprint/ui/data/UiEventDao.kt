package com.ghostprint.ui.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UiEventDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(ev: UiEvent)

    @Query("SELECT * FROM ui_events ORDER BY timestamp DESC LIMIT :limit")
    suspend fun recent(limit: Int = 200): List<UiEvent>

    @Query("SELECT * FROM ui_events ORDER BY timestamp DESC")
    fun allFlow(): Flow<List<UiEvent>>

    @Query("DELETE FROM ui_events")
    suspend fun clearAll()
}