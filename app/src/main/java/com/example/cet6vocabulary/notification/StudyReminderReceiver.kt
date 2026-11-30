package com.example.cet6vocabulary.notification

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.cet6vocabulary.R
import com.example.cet6vocabulary.data.local.database.AppDatabase
import com.example.cet6vocabulary.data.repository.DailyActivityRepository
import com.example.cet6vocabulary.data.settings.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * 到点提醒。已经有学习记录并且完成了当天目标就不打扰；查数据库放在 goAsync 里，
 * 避免在主线程做 Room 查询。
 */
class StudyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val settings = AppSettings(context)
        if (!settings.reminderEnabled) return
        // 本次闹钟只负责这一次；先挂上明天的，再决定要不要弹通知。
        StudyReminder.schedule(context, settings.reminderHour, settings.reminderMinute)
        if (!canPostNotifications(context)) return

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val database = AppDatabase.getInstance(context)
                val summary = DailyActivityRepository(database.dailyActivityDao())
                    .getSummary(settings.dailyGoal)
                if (!summary.goalReached) {
                    postNotification(context, summary.todayStudied, summary.goal)
                }
            } catch (_: Exception) {
                // 数据库读不出来时仍然提醒，提醒本身不该依赖统计成功。
                postNotification(context, null, settings.dailyGoal)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun canPostNotifications(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun postNotification(context: Context, todayStudied: Int?, goal: Int) {
        StudyReminder.ensureChannel(context)
        val text = if (todayStudied == null) {
            "花几分钟完成今天的学习目标，别让连续打卡断掉。"
        } else {
            "今天已学 $todayStudied / $goal 词，再坚持一下就能完成目标。"
        }
        val notification = NotificationCompat.Builder(context, StudyReminder.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .setContentTitle("今天的单词还没背")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(StudyReminder.openAppPendingIntent(context))
            .build()
        NotificationManagerCompat.from(context)
            .notify(StudyReminder.REMINDER_NOTIFICATION_ID, notification)
    }
}
