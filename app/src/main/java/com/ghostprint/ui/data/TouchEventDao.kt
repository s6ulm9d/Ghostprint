package com.ghostprint.ui.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TouchEventDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(ev: TouchEvent)

    @Query("SELECT * FROM touch_events ORDER BY timestamp DESC")
    fun allEventsFlow(): Flow<List<TouchEvent>>
}