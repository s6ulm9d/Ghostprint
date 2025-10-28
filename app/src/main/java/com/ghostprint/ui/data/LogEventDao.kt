package com.ghostprint.ui.data

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LogEventDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(ev: LogEvent)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(events: List<LogEvent>)

    @Query("SELECT * FROM log_events ORDER BY ts DESC")
    fun pagedRecent(): PagingSource<Int, LogEvent>

    @Query("SELECT COUNT(*) FROM log_events")
    fun countFlow(): Flow<Long>
}