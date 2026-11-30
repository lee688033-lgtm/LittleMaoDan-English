package com.example.cet6vocabulary.data.ai

import com.example.cet6vocabulary.data.local.entity.AiWordEntity
import java.util.Locale

/**
 * Room stores an AI result as a handful of text columns, so the structured parts are flattened here
 * instead of in the UI. One sentence per line; the English and Chinese halves are split by [FIELD].
 */
internal const val LINE_SEPARATOR = "\n"
internal const val FIELD_SEPARATOR = "\u0001"

/** Headwords are compared case-insensitively, so "Serendipity" and "serendipity" stay one entry. */
fun normalizeHeadword(raw: String): String = raw.trim().lowercase(Locale.ROOT)

fun joinLines(values: List<String>): String =
    values.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(LINE_SEPARATOR)

fun splitLines(value: String): List<String> =
    value.split(LINE_SEPARATOR).map { it.trim() }.filter { it.isNotEmpty() }

fun joinExamples(values: List<AiWordExample>): String =
    values.map { AiWordExample(it.en.trim(), it.zh.trim()) }
        .filter { it.en.isNotEmpty() || it.zh.isNotEmpty() }
        .joinToString(LINE_SEPARATOR) { "${it.en}$FIELD_SEPARATOR${it.zh}" }

fun splitExamples(value: String): List<AiWordExample> =
    value.split(LINE_SEPARATOR).filter { it.isNotEmpty() }.map { line ->
        val parts = line.split(FIELD_SEPARATOR)
        AiWordExample(parts.getOrElse(0) { "" }, parts.getOrElse(1) { "" })
    }

fun AiWordInfo.toAiWordEntity(addedTime: Long): AiWordEntity = AiWordEntity(
    word = normalizeHeadword(word),
    phonetic = phonetic.trim(),
    partOfSpeech = partOfSpeech.trim(),
    meanings = joinLines(meanings),
    examples = joinExamples(examples),
    collocations = joinLines(collocations),
    addedTime = addedTime
)

fun AiWordEntity.toAiWordInfo(): AiWordInfo = AiWordInfo(
    word = word,
    phonetic = phonetic,
    partOfSpeech = partOfSpeech,
    meanings = splitLines(meanings),
    examples = splitExamples(examples),
    collocations = splitLines(collocations)
)
