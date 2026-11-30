package com.example.cet6vocabulary.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A word the learner kept from an AI lookup. The bundled wordbook is keyed by numeric id and
 * shipped read-only, so words the model supplies live in their own table instead of being faked
 * into the 1250-word list.
 */
@Entity(tableName = "ai_word")
data class AiWordEntity(
    @PrimaryKey val word: String,
    val phonetic: String,
    val partOfSpeech: String,
    val meanings: String,
    val examples: String,
    val collocations: String,
    val addedTime: Long
)
