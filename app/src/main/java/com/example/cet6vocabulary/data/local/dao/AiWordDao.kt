package com.example.cet6vocabulary.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.cet6vocabulary.data.local.entity.AiWordEntity

@Dao
interface AiWordDao {
    @Query("SELECT * FROM ai_word ORDER BY addedTime DESC, word ASC")
    suspend fun getAll(): List<AiWordEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM ai_word WHERE word = :word)")
    suspend fun contains(word: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AiWordEntity)

    @Query("DELETE FROM ai_word WHERE word = :word")
    suspend fun delete(word: String)

    @Query("SELECT COUNT(*) FROM ai_word")
    suspend fun count(): Int

    @Query("DELETE FROM ai_word")
    suspend fun deleteAll()
}
