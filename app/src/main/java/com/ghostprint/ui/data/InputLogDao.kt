package com.ghostprint.ui.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface InputLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: InputLog)

    @Query("SELECT * FROM input_logs ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<InputLog>>

    @Query("DELETE FROM input_logs")
    suspend fun clearAll()
}