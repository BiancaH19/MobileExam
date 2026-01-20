package com.example.exam.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LogDao {

    @Query("SELECT * FROM calorie_logs")
    fun getAll(): Flow<List<CalorieLog>>

    @Query("SELECT * FROM calorie_logs WHERE serverId = :id LIMIT 1")
    suspend fun getByServerId(id: Int): CalorieLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: CalorieLog)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<CalorieLog>)

    @Query("DELETE FROM calorie_logs")
    suspend fun clearAll()

    @Query("DELETE FROM calorie_logs WHERE serverId = :id")
    suspend fun deleteByServerId(id: Int)
}
