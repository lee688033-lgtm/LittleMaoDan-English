package com.example.cet6vocabulary.data.model

import java.util.Calendar
import java.util.TimeZone

/**
 * 本地日历日编号：1970-01-01 记为 0，之后每天加一。
 *
 * 打卡数据按“用户所在时区的自然日”统计，但又不能依赖 java.time（minSdk 24 上不可用，
 * 开启 desugaring 又会把构建复杂度抬起来）。因此日期换算全部用手写整数算法完成：
 * Civil -> day index 用 Howard Hinnant 的 days_from_civil，反向用 civil_from_days，
 * 两者互为逆运算，可以脱离 Android 在 JVM 单测里直接断言。
 */
data class CivilDate(val year: Int, val month: Int, val day: Int)

fun dayIndexFromCivil(year: Int, month: Int, day: Int): Int {
    val y = if (month <= 2) year - 1 else year
    val era = Math.floorDiv(y, 400)
    val yearOfEra = y - era * 400
    val monthPrime = (month + 9) % 12
    val dayOfYear = (153 * monthPrime + 2) / 5 + day - 1
    val dayOfEra = yearOfEra * 365 + yearOfEra / 4 - yearOfEra / 100 + dayOfYear
    return era * 146097 + dayOfEra - 719468
}

fun civilDateFromDayIndex(dayIndex: Int): CivilDate {
    val shifted = dayIndex + 719468
    val era = Math.floorDiv(shifted, 146097)
    val dayOfEra = shifted - era * 146097
    val yearOfEra = (dayOfEra - dayOfEra / 1460 + dayOfEra / 36524 - dayOfEra / 146096) / 365
    val year = yearOfEra + era * 400
    val dayOfYear = dayOfEra - (365 * yearOfEra + yearOfEra / 4 - yearOfEra / 100)
    val monthPrime = (5 * dayOfYear + 2) / 153
    val day = dayOfYear - (153 * monthPrime + 2) / 5 + 1
    val month = if (monthPrime < 10) monthPrime + 3 else monthPrime - 9
    return CivilDate(if (month <= 2) year + 1 else year, month, day)
}

/** 把时间戳换算成用户本地时区的自然日编号。 */
fun dayIndexAt(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): Int {
    val calendar = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
    return dayIndexFromCivil(
        year = calendar.get(Calendar.YEAR),
        month = calendar.get(Calendar.MONTH) + 1,
        day = calendar.get(Calendar.DAY_OF_MONTH)
    )
}

/** 0 = 周日，1 = 周一 … 6 = 周六。1970-01-01 是周四。 */
fun weekdayIndex(dayIndex: Int): Int = Math.floorMod(dayIndex + 4, 7)

private val WEEKDAY_LABELS = listOf("日", "一", "二", "三", "四", "五", "六")

fun weekdayLabel(dayIndex: Int): String = WEEKDAY_LABELS[weekdayIndex(dayIndex)]

fun shortDateLabel(dayIndex: Int): String {
    val date = civilDateFromDayIndex(dayIndex)
    return "${date.month}月${date.day}日"
}
