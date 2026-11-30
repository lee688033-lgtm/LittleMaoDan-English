package com.example.cet6vocabulary.data.model

/** 某个自然日里某个单词的学习痕迹；一行代表“这一天碰过这个词”。 */
data class DailyActivity(
    val dayIndex: Int,
    val wordId: Int,
    val viewCount: Int,
    val spellCount: Int,
    val correctCount: Int,
    val wrongCount: Int
)
