package com.example.cet6vocabulary.data.settings

import android.content.Context

enum class ThemeMode(val label: String) {
    SYSTEM("跟随系统"),
    LIGHT("浅色"),
    DARK("深色")
}

/** Small key-value store for preferences that must outlive the process but are not user data. */
class AppSettings(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var themeMode: ThemeMode
        get() = prefs.getString(KEY_THEME_MODE, null)
            ?.let { stored -> ThemeMode.entries.firstOrNull { it.name == stored } }
            ?: ThemeMode.SYSTEM
        set(value) {
            prefs.edit().putString(KEY_THEME_MODE, value.name).apply()
        }

    /** 每日学习目标（单词数），写入时夹到可配置区间，避免异常值把进度条撑坏。 */
    var dailyGoal: Int
        get() = prefs.getInt(KEY_DAILY_GOAL, DEFAULT_DAILY_GOAL).coerceIn(MIN_DAILY_GOAL, MAX_DAILY_GOAL)
        set(value) {
            prefs.edit().putInt(KEY_DAILY_GOAL, value.coerceIn(MIN_DAILY_GOAL, MAX_DAILY_GOAL)).apply()
        }

    var reminderEnabled: Boolean
        get() = prefs.getBoolean(KEY_REMINDER_ENABLED, false)
        set(value) {
            prefs.edit().putBoolean(KEY_REMINDER_ENABLED, value).apply()
        }

    var reminderHour: Int
        get() = prefs.getInt(KEY_REMINDER_HOUR, DEFAULT_REMINDER_HOUR).coerceIn(0, 23)
        set(value) {
            prefs.edit().putInt(KEY_REMINDER_HOUR, value.coerceIn(0, 23)).apply()
        }

    var reminderMinute: Int
        get() = prefs.getInt(KEY_REMINDER_MINUTE, DEFAULT_REMINDER_MINUTE).coerceIn(0, 59)
        set(value) {
            prefs.edit().putInt(KEY_REMINDER_MINUTE, value.coerceIn(0, 59)).apply()
        }

    companion object {
        const val MIN_DAILY_GOAL = 5
        const val MAX_DAILY_GOAL = 100
        const val DEFAULT_DAILY_GOAL = 20
        const val DEFAULT_REMINDER_HOUR = 20
        const val DEFAULT_REMINDER_MINUTE = 0

        private const val PREFS_NAME = "cet6_settings"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_DAILY_GOAL = "daily_goal"
        private const val KEY_REMINDER_ENABLED = "reminder_enabled"
        private const val KEY_REMINDER_HOUR = "reminder_hour"
        private const val KEY_REMINDER_MINUTE = "reminder_minute"
    }
}
