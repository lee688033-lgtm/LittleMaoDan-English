package com.example.cet6vocabulary.presentation.model

import com.example.cet6vocabulary.data.model.DailyActivity

data class DailyBar(
    val dayIndex: Int,
    val studiedWords: Int,
    val isToday: Boolean
)

data class DailyStudySummary(
    val goal: Int,
    val todayStudied: Int,
    val todayPractised: Int,
    val streakDays: Int,
    val recentDays: List<DailyBar>
) {
    val progress: Float
        get() = if (goal <= 0) 0f else (todayStudied.toFloat() / goal).coerceIn(0f, 1f)

    val goalReached: Boolean
        get() = todayStudied >= goal

    val remaining: Int
        get() = (goal - todayStudied).coerceAtLeast(0)
}

/**
 * 连续打卡从今天往回数；今天还没学但昨天学过时，仍显示到昨天为止的连续天数，
 * 这样“刚起床时连续记录不会先归零”。中断一天后自然从 0 重新开始。
 */
fun calculateStreak(activeDays: Set<Int>, today: Int): Int {
    var cursor = if (today in activeDays) today else today - 1
    var streak = 0
    while (cursor in activeDays) {
        streak++
        cursor--
    }
    return streak
}

/**
 * 今日学习量按“当天出现过的不同单词数”计，背诵看到与拼写判定都算；
 * 同一个词反复练不会把进度刷上去。
 */
fun buildDailySummary(
    goal: Int,
    today: Int,
    activities: List<DailyActivity>
): DailyStudySummary {
    val studiedByDay = activities.groupingBy { it.dayIndex }.eachCount()
    val practisedByDay = activities
        .filter { it.spellCount > 0 }
        .groupingBy { it.dayIndex }
        .eachCount()
    val recentDays = (6 downTo 0).map { offset ->
        val day = today - offset
        DailyBar(
            dayIndex = day,
            studiedWords = studiedByDay[day] ?: 0,
            isToday = day == today
        )
    }
    return DailyStudySummary(
        goal = goal.coerceAtLeast(1),
        todayStudied = studiedByDay[today] ?: 0,
        todayPractised = practisedByDay[today] ?: 0,
        streakDays = calculateStreak(studiedByDay.keys, today),
        recentDays = recentDays
    )
}
