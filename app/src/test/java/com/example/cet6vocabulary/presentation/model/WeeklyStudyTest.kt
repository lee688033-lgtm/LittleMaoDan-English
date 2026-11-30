package com.example.cet6vocabulary.presentation.model

import com.example.cet6vocabulary.data.model.DailyActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeeklyStudyTest {

    private fun activity(
        day: Int,
        wordId: Int,
        views: Int = 1,
        spells: Int = 0,
        correct: Int = 0,
        wrong: Int = 0
    ) = DailyActivity(day, wordId, views, spells, correct, wrong)

    @Test
    fun `current and previous periods use the fourteen day boundary`() {
        val summary = buildWeeklyStudySummary(
            today = 100,
            activities = listOf(
                activity(100, 1, spells = 4, correct = 3, wrong = 1),
                activity(99, 2, spells = 1, correct = 0, wrong = 1),
                activity(94, 3),
                activity(93, 4, spells = 2, correct = 2),
                activity(87, 5, spells = 1, correct = 1),
                activity(86, 6, spells = 10, correct = 10),
                activity(101, 7, spells = 10, correct = 10)
            )
        )

        assertEquals(94, summary.startDay)
        assertEquals(100, summary.endDay)
        assertEquals(3, summary.current.studiedWords)
        assertEquals(2, summary.current.practisedWords)
        assertEquals(5, summary.current.practiceCount)
        assertEquals(3, summary.current.correctCount)
        assertEquals(2, summary.current.wrongCount)
        assertEquals(3, summary.current.activeDays)
        assertEquals(60, summary.current.accuracyPercent)
        assertEquals(2, summary.previous.studiedWords)
        assertEquals(2, summary.previous.practisedWords)
        assertEquals(3, summary.previous.practiceCount)
        assertEquals(100, summary.previous.accuracyPercent)
        assertEquals(1, summary.studiedWordsChange)
        assertEquals(0, summary.practisedWordsChange)
        assertEquals(2, summary.practiceCountChange)
        assertEquals(-40, summary.accuracyChange)
    }

    @Test
    fun `words repeated on different days count once in the period`() {
        val summary = buildWeeklyStudySummary(
            today = 100,
            activities = listOf(
                activity(100, 1, spells = 2, correct = 2),
                activity(99, 1),
                activity(98, 2)
            )
        )

        assertEquals(2, summary.current.studiedWords)
        assertEquals(1, summary.current.practisedWords)
        assertEquals(2, summary.current.practiceCount)
        assertEquals(3, summary.current.activeDays)
    }

    @Test
    fun `daily bars separate words seen from words practised`() {
        val summary = buildWeeklyStudySummary(
            today = 100,
            activities = listOf(
                activity(100, 1, spells = 1, correct = 1),
                activity(99, 2),
                activity(98, 3, spells = 2, correct = 1, wrong = 1),
                activity(98, 4)
            )
        )

        assertEquals(7, summary.days.size)
        assertEquals(94, summary.days.first().dayIndex)
        assertEquals(100, summary.days.last().dayIndex)
        assertEquals(listOf(0, 0, 0, 0, 2, 1, 1), summary.days.map { it.studiedWords })
        assertEquals(listOf(0, 0, 0, 0, 1, 0, 1), summary.days.map { it.practisedWords })
        assertTrue(summary.days.last().isToday)
    }

    @Test
    fun `empty current week still reports previous period without a crash`() {
        val summary = buildWeeklyStudySummary(
            today = 100,
            activities = listOf(activity(93, 1, spells = 1, correct = 1))
        )

        assertEquals(0, summary.current.studiedWords)
        assertEquals(0, summary.current.practisedWords)
        assertEquals(0, summary.current.practiceCount)
        assertEquals(0, summary.current.accuracyPercent)
        assertEquals(0, summary.current.activeDays)
        assertEquals(1, summary.previous.studiedWords)
        assertEquals(-1, summary.studiedWordsChange)
        assertEquals(listOf(0, 0, 0, 0, 0, 0, 0), summary.days.map { it.studiedWords })
    }

    @Test
    fun `accuracy truncates and zero attempts produce zero percent`() {
        val summary = buildWeeklyStudySummary(
            today = 100,
            activities = listOf(activity(100, 1, spells = 3, correct = 2, wrong = 1))
        )
        val empty = buildWeeklyStudySummary(today = 100, activities = emptyList())

        assertEquals(66, summary.current.accuracyPercent)
        assertEquals(0, empty.current.accuracyPercent)
        assertEquals(0, empty.previous.accuracyPercent)
    }
}
