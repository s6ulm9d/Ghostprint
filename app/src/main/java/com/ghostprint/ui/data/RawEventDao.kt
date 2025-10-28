package com.ghostprint.ui.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RawEventDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(ev: RawEvent)

    @Query("SELECT * FROM raw_events ORDER BY timestamp DESC")
    fun allEventsFlow(): Flow<List<RawEvent>>

    @Query("DELETE FROM raw_events")
    suspend fun clearAll()
}