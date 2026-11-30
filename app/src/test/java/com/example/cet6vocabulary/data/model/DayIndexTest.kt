package com.example.cet6vocabulary.data.model

import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class DayIndexTest {

    @Test
    fun `epoch is day zero`() {
        assertEquals(0, dayIndexFromCivil(1970, 1, 1))
        assertEquals(CivilDate(1970, 1, 1), civilDateFromDayIndex(0))
    }

    @Test
    fun `known dates map to known indices`() {
        assertEquals(10957, dayIndexFromCivil(2000, 1, 1))
        assertEquals(20787, dayIndexFromCivil(2026, 11, 30))
        assertEquals(19782, dayIndexFromCivil(2024, 2, 29))
    }

    @Test
    fun `civil conversion round trips across leap years`() {
        val dates = listOf(
            CivilDate(1970, 1, 1),
            CivilDate(1999, 12, 31),
            CivilDate(2000, 2, 29),
            CivilDate(2023, 3, 1),
            CivilDate(2024, 2, 29),
            CivilDate(2024, 12, 31),
            CivilDate(2025, 1, 1),
            CivilDate(2026, 11, 30),
            CivilDate(2038, 1, 19)
        )
        dates.forEach { date ->
            val index = dayIndexFromCivil(date.year, date.month, date.day)
            assertEquals(date, civilDateFromDayIndex(index))
        }
    }

    @Test
    fun `indices are contiguous across a year boundary`() {
        val lastDay = dayIndexFromCivil(2025, 12, 31)
        assertEquals(lastDay + 1, dayIndexFromCivil(2026, 1, 1))
        assertEquals(lastDay + 2, dayIndexFromCivil(2026, 1, 2))
    }

    @Test
    fun `weekday follows the civil date`() {
        // 1970-01-01 was a Thursday, 2026-11-30 is a Monday.
        assertEquals(4, weekdayIndex(0))
        assertEquals(1, weekdayIndex(20787))
        assertEquals("一", weekdayLabel(20787))
        assertEquals("日", weekdayLabel(dayIndexFromCivil(2026, 12, 6)))
    }

    @Test
    fun `day index uses the user time zone`() {
        // 2026-11-30T16:30Z is 2026-12-01 00:30 in Asia/Shanghai.
        val instant = 1796056200000L
        assertEquals(20787, dayIndexAt(instant, TimeZone.getTimeZone("UTC")))
        assertEquals(20788, dayIndexAt(instant, TimeZone.getTimeZone("Asia/Shanghai")))
    }

    @Test
    fun `short date label is readable`() {
        assertEquals("11月30日", shortDateLabel(20787))
        assertEquals("1月1日", shortDateLabel(0))
    }
}
