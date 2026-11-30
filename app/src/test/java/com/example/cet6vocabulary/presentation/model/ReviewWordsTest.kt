package com.example.cet6vocabulary.presentation.model

import com.example.cet6vocabulary.data.model.LearningRecord
import com.example.cet6vocabulary.data.model.ReviewSchedule
import com.example.cet6vocabulary.data.model.Word
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewWordsTest {

    private val now = 1_000_000_000L
    private val day = ReviewSchedule.DAY_MILLIS

    private fun word(id: Int) = Word(
        id = id,
        word = "word$id",
        phonetic = "/w/$id/",
        partOfSpeech = "n.",
        meaning = "meaning $id"
    )

    private fun record(
        wordId: Int,
        spellCount: Int = 1,
        wrongCount: Int = 0,
        mastery: Int = 1,
        lastStudyTime: Long? = 0L,
        nextReviewTime: Long? = null
    ) = LearningRecord(
        wordId = wordId,
        spellCount = spellCount,
        correctCount = spellCount - wrongCount,
        wrongCount = wrongCount,
        mastery = mastery,
        lastStudyTime = lastStudyTime,
        nextReviewTime = nextReviewTime
    )

    @Test
    fun `never practised word is not due`() {
        assertFalse(isDueForReview(record(1, spellCount = 0, mastery = 0), now))
    }

    @Test
    fun `legacy record without a schedule falls back to mastery`() {
        assertTrue(isDueForReview(record(1, mastery = 1), now))
        assertFalse(isDueForReview(record(1, spellCount = 5, wrongCount = 4, mastery = 2), now))
    }

    @Test
    fun `scheduled word is due only after its time`() {
        assertFalse(
            isDueForReview(record(1, mastery = 1, nextReviewTime = now + day), now)
        )
        assertTrue(
            isDueForReview(record(1, mastery = 3, nextReviewTime = now - day), now)
        )
        assertTrue(
            isDueForReview(record(1, mastery = 3, nextReviewTime = now), now)
        )
    }

    @Test
    fun `answered word leaves the list until its next due time`() {
        val words = listOf(word(1))
        val due = listOf(record(1, nextReviewTime = now - day))
        assertEquals(1, selectReviewWords(words, due, now).size)

        val scheduled = listOf(record(1, mastery = 3, nextReviewTime = now + 3 * day))
        assertTrue(selectReviewWords(words, scheduled, now).isEmpty())
    }

    @Test
    fun `records outside the wordbook are ignored`() {
        val words = listOf(word(1))
        val records = listOf(record(1), record(99, mastery = 1))
        val selected = selectReviewWords(words, records, now)
        assertEquals(1, selected.size)
        assertEquals(1, selected.single().word.id)
        assertEquals(1, countReviewWords(setOf(1), records, now))
        assertEquals(0, countReviewWords(emptySet(), records, now))
        assertEquals(0, countReviewWords(setOf(9), records, now))
    }

    @Test
    fun `earliest due time comes first then mastery and mistakes`() {
        val words = listOf(word(1), word(2), word(3), word(4), word(5))
        val records = listOf(
            record(1, mastery = 1, wrongCount = 1, nextReviewTime = now - day),
            record(2, mastery = 3, nextReviewTime = now - 3 * day),
            record(3, mastery = 1, wrongCount = 5, nextReviewTime = now),
            // 旧数据没有排期，按最早处理，与现有的掌握度排序保持一致。
            record(4, mastery = 0),
            record(5, mastery = 2, nextReviewTime = now + day)
        )
        val order = selectReviewWords(words, records, now).map { it.word.id }
        assertEquals(listOf(4, 2, 1, 3), order)
    }

    @Test
    fun `next scheduled review ignores past and missing times`() {
        val records = listOf(
            record(1, nextReviewTime = null),
            record(2, nextReviewTime = now - day),
            record(3, nextReviewTime = now + 5 * day),
            record(4, nextReviewTime = now + 2 * day)
        )
        assertEquals(now + 2 * day, nextScheduledReviewAt(records, now))
        assertEquals(null, nextScheduledReviewAt(records.take(2), now))
    }

    @Test
    fun `empty records produce empty result`() {
        assertTrue(selectReviewWords(listOf(word(1)), emptyList(), now).isEmpty())
        assertEquals(0, countReviewWords(setOf(1, 2), emptyList(), now))
    }

    @Test
    fun `mastery labels agree across screens`() {
        assertEquals("未掌握", masteryLabel(0))
        assertEquals("学习中", masteryLabel(1))
        assertEquals("已练习", masteryLabel(2))
        assertEquals("熟练", masteryLabel(3))
        assertEquals("熟练", masteryLabel(9))
    }
}
