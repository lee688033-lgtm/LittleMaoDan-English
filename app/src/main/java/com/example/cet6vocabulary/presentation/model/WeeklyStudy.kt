package com.example.cet6vocabulary.presentation.model

import com.example.cet6vocabulary.data.model.DailyActivity

data class StudyPeriodSummary(
    val studiedWords: Int,
    val practisedWords: Int,
    val practiceCount: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val activeDays: Int
) {
    val accuracyPercent: Int
        get() = if (practiceCount == 0) 0 else correctCount * 100 / practiceCount
}

data class WeeklyDay(
    val dayIndex: Int,
    val studiedWords: Int,
    val practisedWords: Int,
    val isToday: Boolean
)

data class WeeklyStudySummary(
    val startDay: Int,
    val endDay: Int,
    val current: StudyPeriodSummary,
    val previous: StudyPeriodSummary,
    val days: List<WeeklyDay>
) {
    val studiedWordsChange: Int
        get() = current.studiedWords - previous.studiedWords

    val practisedWordsChange: Int
        get() = current.practisedWords - previous.practisedWords

    val practiceCountChange: Int
        get() = current.practiceCount - previous.practiceCount

    val accuracyChange: Int
        get() = current.accuracyPercent - previous.accuracyPercent
}

/** 最近 7 个自然日与此前 7 个自然日对比；单词数在整个周期内按 wordId 去重。 */
fun buildWeeklyStudySummary(
    today: Int,
    activities: List<DailyActivity>
): WeeklyStudySummary {
    val startDay = today - 6
    val previousStartDay = today - 13
    val days = (6 downTo 0).map { offset ->
        val day = today - offset
        val rows = activities.filter { it.dayIndex == day }
        WeeklyDay(
            dayIndex = day,
            studiedWords = rows.mapTo(mutableSetOf()) { it.wordId }.size,
            practisedWords = rows.filter { it.spellCount > 0 }
                .mapTo(mutableSetOf()) { it.wordId }.size,
            isToday = day == today
        )
    }
    return WeeklyStudySummary(
        startDay = startDay,
        endDay = today,
        current = summarizePeriod(activities, startDay, today),
        previous = summarizePeriod(activities, previousStartDay, startDay - 1),
        days = days
    )
}

private fun summarizePeriod(
    activities: List<DailyActivity>,
    startDay: Int,
    endDay: Int
): StudyPeriodSummary {
    val rows = activities.filter { it.dayIndex in startDay..endDay }
    return StudyPeriodSummary(
        studiedWords = rows.mapTo(mutableSetOf()) { it.wordId }.size,
        practisedWords = rows.filter { it.spellCount > 0 }
            .mapTo(mutableSetOf()) { it.wordId }.size,
        practiceCount = rows.sumOf { it.spellCount },
        correctCount = rows.sumOf { it.correctCount },
        wrongCount = rows.sumOf { it.wrongCount },
        activeDays = rows.mapTo(mutableSetOf()) { it.dayIndex }.size
    )
}
