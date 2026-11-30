package com.example.cet6vocabulary.data.local.entity

import androidx.room.Entity
import com.example.cet6vocabulary.data.model.DailyActivity

/**
 * 每日学习痕迹，主键是 (dayIndex, wordId)，因此“今天学过几个词”就是当天的行数，
 * 同一天重复看同一个词只会把 viewCount 加一，不会虚增学习量。
 */
@Entity(tableName = "daily_activity", primaryKeys = ["dayIndex", "wordId"])
data class DailyActivityEntity(
    val dayIndex: Int,
    val wordId: Int,
    val viewCount: Int,
    val spellCount: Int,
    val correctCount: Int,
    val wrongCount: Int
)

fun DailyActivityEntity.toModel() = DailyActivity(
    dayIndex = dayIndex,
    wordId = wordId,
    viewCount = viewCount,
    spellCount = spellCount,
    correctCount = correctCount,
    wrongCount = wrongCount
)

fun DailyActivity.toEntity() = DailyActivityEntity(
    dayIndex = dayIndex,
    wordId = wordId,
    viewCount = viewCount,
    spellCount = spellCount,
    correctCount = correctCount,
    wrongCount = wrongCount
)
