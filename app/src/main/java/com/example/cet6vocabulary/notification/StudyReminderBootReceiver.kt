package com.example.cet6vocabulary.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.cet6vocabulary.data.settings.AppSettings

/**
 * 重启或应用更新后 AlarmManager 里的闹钟会被清掉；这里按已保存的设置重新挂上。
 */
class StudyReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val settings = AppSettings(context)
        if (settings.reminderEnabled) {
            StudyReminder.schedule(context, settings.reminderHour, settings.reminderMinute)
        }
    }
}
