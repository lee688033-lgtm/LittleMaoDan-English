package com.example.cet6vocabulary.presentation.model

import com.example.cet6vocabulary.data.model.DailyActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyStudyTest {

    private fun activity(
        day: Int,
        wordId: Int,
        views: Int = 1,
        spells: Int = 0,
        correct: Int = 0,
        wrong: Int = 0
    ) = DailyActivity(day, wordId, views, spells, correct, wrong)

    @Test
    fun `streak counts back from today`() {
        assertEquals(4, calculateStreak(setOf(100, 101, 102, 103), 103))
    }

    @Test
    fun `streak keeps yesterday when today has no activity yet`() {
        assertEquals(3, calculateStreak(setOf(98, 99, 100), 100 + 1))
    }

    @Test
    fun `streak breaks at the first missing day`() {
        assertEquals(2, calculateStreak(setOf(95, 96, 99, 100), 100))
    }

    @Test
    fun `streak is zero without activity or with only old days`() {
        assertEquals(0, calculateStreak(emptySet(), 100))
        assertEquals(0, calculateStreak(setOf(97), 100))
    }

    @Test
    fun `summary counts distinct words seen today`() {
        val rows = listOf(
            activity(100, 1),
            activity(100, 2),
            activity(100, 3, spells = 2, correct = 1, wrong = 1),
            activity(99, 4),
            activity(98, 5)
        )
        val summary = buildDailySummary(goal = 10, today = 100, activities = rows)
        assertEquals(3, summary.todayStudied)
        assertEquals(1, summary.todayPractised)
        assertEquals(7, summary.remaining)
        assertFalse(summary.goalReached)
    }

    @Test
    fun `recent days are seven days oldest first with today last`() {
        val rows = listOf(activity(100, 1), activity(99, 2), activity(97, 3))
        val summary = buildDailySummary(goal = 5, today = 100, activities = rows)
        assertEquals(7, summary.recentDays.size)
        assertEquals(94, summary.recentDays.first().dayIndex)
        assertEquals(100, summary.recentDays.last().dayIndex)
        assertTrue(summary.recentDays.last().isToday)
        assertEquals(listOf(0, 0, 0, 1, 0, 1, 1), summary.recentDays.map { it.studiedWords })
    }

    @Test
    fun `goal completion and progress clamp at one`() {
        val summary = buildDailySummary(
            goal = 5,
            today = 100,
            activities = (1..8).map { activity(100, it) }
        )
        assertTrue(summary.goalReached)
        assertEquals(0, summary.remaining)
        assertEquals(1f, summary.progress, 0.0001f)
        assertEquals(1, summary.streakDays)
    }

    @Test
    fun `goal never drops below one`() {
        val summary = buildDailySummary(goal = 0, today = 100, activities = emptyList())
        assertEquals(1, summary.goal)
        assertEquals(1, summary.remaining)
        assertEquals(0f, summary.progress, 0.0001f)
    }
}
