package com.example.cet6vocabulary.data.model

/**
 * 间隔复习的排期规则：答对一次，间隔沿 1 / 3 / 7 / 15 / 30 / 60 / 120 天逐级拉长；答错立即到期。
 *
 * 当前间隔不额外存列，而是由上一次的 (lastStudyTime, nextReviewTime) 反推。这两列本来就在
 * `learning_records` 表里、导出文件也带着，所以加排期不需要数据库迁移：旧数据的
 * nextReviewTime 为 null，会从 1 天这一级重新开始。
 */
object ReviewSchedule {
    const val DAY_MILLIS = 24L * 60 * 60 * 1000

    private val INTERVAL_DAYS = intArrayOf(1, 3, 7, 15, 30, 60, 120)

    /** 下一级间隔；超过上限后停在最长的一级。 */
    fun nextIntervalDays(previousIntervalDays: Int): Int {
        for (days in INTERVAL_DAYS) {
            if (days > previousIntervalDays) return days
        }
        return INTERVAL_DAYS.last()
    }

    /**
     * 从已有记录反推上一次排的间隔（天）。记录缺少任一时间戳时视为 0，即从未排期，
     * 下一次答对从 1 天开始。
     */
    fun previousIntervalDays(record: LearningRecord): Int {
        val last = record.lastStudyTime ?: return 0
        val next = record.nextReviewTime ?: return 0
        val days = (next - last) / DAY_MILLIS
        return days.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
    }

    /**
     * 本次判定后应该写入的到期时间。答错回到"现在"，让这个词继续留在当天的待复习里；
     * 答对则按上一级间隔往后退一级。
     */
    fun nextReviewAt(record: LearningRecord, correct: Boolean, now: Long): Long =
        if (!correct) {
            now
        } else {
            now + nextIntervalDays(previousIntervalDays(record)) * DAY_MILLIS
        }
}
