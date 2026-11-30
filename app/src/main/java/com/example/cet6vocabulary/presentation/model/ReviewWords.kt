package com.example.cet6vocabulary.presentation.model

import com.example.cet6vocabulary.data.model.LearningRecord
import com.example.cet6vocabulary.data.model.Word

/** A practised word that is due for review. */
data class ReviewWord(
    val word: Word,
    val record: LearningRecord
)

/**
 * 到期口径：练习过，且排期时间已到。
 *
 * 旧数据（加排期之前）的 nextReviewTime 为 null，按原来的掌握度 ≤1 兜底，保证升级后
 * 这些词不会凭空消失；一旦再答一次，就会写入真正的排期。
 */
fun isDueForReview(record: LearningRecord, now: Long): Boolean {
    if (record.spellCount <= 0) return false
    val scheduled = record.nextReviewTime
    return if (scheduled == null) record.mastery <= 1 else scheduled <= now
}

/**
 * 越早到期越靠前，其次掌握度低的、错误次数多的、最久没复习的。
 * 结果只依赖入参，方便在 JVM 单测里直接断言。
 */
fun selectReviewWords(
    words: List<Word>,
    records: List<LearningRecord>,
    now: Long
): List<ReviewWord> {
    val dueRecords = records.filter { isDueForReview(it, now) }.associateBy { it.wordId }
    if (dueRecords.isEmpty()) return emptyList()
    return words.mapNotNull { word ->
        dueRecords[word.id]?.let { ReviewWord(word, it) }
    }.sortedWith(
        compareBy<ReviewWord> { it.record.nextReviewTime ?: 0L }
            .thenBy { it.record.mastery }
            .thenByDescending { it.record.wrongCount }
            .thenBy { it.record.lastStudyTime ?: 0L }
    )
}

/** Count for the entry card; records of words that are not in the wordbook are ignored. */
fun countReviewWords(wordIds: Set<Int>, records: List<LearningRecord>, now: Long): Int =
    records.count { it.wordId in wordIds && isDueForReview(it, now) }

/** 最近一次未来的复习时间；没有任何未来排期时返回 null。 */
fun nextScheduledReviewAt(records: List<LearningRecord>, now: Long): Long? =
    records.asSequence().mapNotNull { it.nextReviewTime }.filter { it > now }.minOrNull()

/** 掌握度的统一文案，待复习列表、单词详情与统计页共用。 */
fun masteryLabel(mastery: Int): String = when (mastery) {
    0 -> "未掌握"
    1 -> "学习中"
    2 -> "已练习"
    else -> "熟练"
}
