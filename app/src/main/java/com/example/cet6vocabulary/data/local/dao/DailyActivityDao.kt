package com.example.cet6vocabulary.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.cet6vocabulary.data.local.entity.DailyActivityEntity

@Dao
interface DailyActivityDao {
    @Query("SELECT * FROM daily_activity WHERE dayIndex = :dayIndex AND wordId = :wordId LIMIT 1")
    suspend fun get(dayIndex: Int, wordId: Int): DailyActivityEntity?

    @Query("SELECT * FROM daily_activity ORDER BY dayIndex")
    suspend fun getAll(): List<DailyActivityEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(row: DailyActivityEntity)

    @Query("DELETE FROM daily_activity")
    suspend fun deleteAll()
}
