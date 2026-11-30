package com.example.cet6vocabulary.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ReviewScheduleTest {

    private val day = ReviewSchedule.DAY_MILLIS

    private fun record(lastStudyTime: Long?, nextReviewTime: Long?) = LearningRecord(
        wordId = 1,
        spellCount = 1,
        correctCount = 1,
        wrongCount = 0,
        mastery = 1,
        lastStudyTime = lastStudyTime,
        nextReviewTime = nextReviewTime
    )

    @Test
    fun `intervals climb from one day to the cap`() {
        assertEquals(1, ReviewSchedule.nextIntervalDays(0))
        assertEquals(3, ReviewSchedule.nextIntervalDays(1))
        assertEquals(7, ReviewSchedule.nextIntervalDays(3))
        assertEquals(15, ReviewSchedule.nextIntervalDays(7))
        assertEquals(30, ReviewSchedule.nextIntervalDays(15))
        assertEquals(60, ReviewSchedule.nextIntervalDays(30))
        assertEquals(120, ReviewSchedule.nextIntervalDays(60))
        assertEquals(120, ReviewSchedule.nextIntervalDays(120))
        assertEquals(120, ReviewSchedule.nextIntervalDays(999))
    }

    @Test
    fun `previous interval comes from the stored gap`() {
        assertEquals(7, ReviewSchedule.previousIntervalDays(record(0L, 7 * day)))
        assertEquals(0, ReviewSchedule.previousIntervalDays(record(null, null)))
        assertEquals(0, ReviewSchedule.previousIntervalDays(record(0L, null)))
        assertEquals(0, ReviewSchedule.previousIntervalDays(record(null, 7 * day)))
    }

    @Test
    fun `correct answer schedules the next rung from now`() {
        val now = 100 * day
        assertEquals(
            now + 3 * day,
            ReviewSchedule.nextReviewAt(record(now - 4 * day, now - 3 * day), true, now)
        )
        // 没有任何旧排期时从 1 天开始。
        assertEquals(now + day, ReviewSchedule.nextReviewAt(record(null, null), true, now))
    }

    @Test
    fun `wrong answer is due immediately`() {
        val now = 100 * day
        assertEquals(now, ReviewSchedule.nextReviewAt(record(0L, 30 * day), false, now))
    }

    @Test
    fun `consecutive correct answers walk the whole ladder`() {
        var last: Long? = null
        var next: Long? = null
        var now = 0L
        val gaps = listOf(1, 3, 7, 15, 30, 60, 120, 120, 120)
        gaps.forEach { days ->
            val scheduled = ReviewSchedule.nextReviewAt(record(last, next), true, now)
            assertEquals(now + days * day, scheduled)
            last = now
            next = scheduled
            now = scheduled
        }
    }
}
