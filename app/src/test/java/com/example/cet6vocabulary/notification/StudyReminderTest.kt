package com.example.cet6vocabulary.notification

import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class StudyReminderTest {

    private val zone: TimeZone = TimeZone.getTimeZone("Asia/Shanghai")

    private fun at(hour: Int, minute: Int, dayOfMonth: Int = 30, month: Int = 11): Long =
        Calendar.getInstance(zone).apply {
            clear()
            set(2026, month - 1, dayOfMonth, hour, minute, 0)
        }.timeInMillis

    @Test
    fun `reminder later today fires today`() {
        val now = at(10, 0)
        assertEquals(at(20, 0), StudyReminder.nextTriggerAt(20, 0, now, zone))
    }

    @Test
    fun `reminder earlier today rolls to tomorrow`() {
        val now = at(21, 0)
        assertEquals(at(9, 0, dayOfMonth = 31), StudyReminder.nextTriggerAt(9, 0, now, zone))
    }

    @Test
    fun `reminder at the exact current minute rolls to tomorrow`() {
        val now = at(10, 0)
        assertEquals(at(10, 0, dayOfMonth = 31), StudyReminder.nextTriggerAt(10, 0, now, zone))
    }

    @Test
    fun `month end rolls into the next month`() {
        val now = at(23, 0, dayOfMonth = 30)
        val next = StudyReminder.nextTriggerAt(8, 30, now, zone)
        val calendar = Calendar.getInstance(zone).apply { timeInMillis = next }
        assertEquals(1, calendar.get(Calendar.DAY_OF_MONTH))
        assertEquals(Calendar.DECEMBER, calendar.get(Calendar.MONTH))
        assertEquals(8, calendar.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, calendar.get(Calendar.MINUTE))
    }
}
