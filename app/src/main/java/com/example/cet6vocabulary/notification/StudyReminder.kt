package com.example.cet6vocabulary.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.cet6vocabulary.MainActivity
import java.util.Calendar
import java.util.TimeZone

/**
 * 每日学习提醒：不引入 WorkManager，只用 AlarmManager 的按日闹钟。
 *
 * 不用 setInexactRepeating：系统给按日重复闹钟的窗口可以大到十几小时，提醒可能半夜才响。
 * 这里每次只挂“下一次”的 setWindow（10 分钟窗口），响过之后由接收器重新挂第二天的，
 * 既不申请 SCHEDULE_EXACT_ALARM，也不会漂到离谱的时间。
 */
object StudyReminder {
    const val CHANNEL_ID = "study_reminder"
    private const val NOTIFICATION_ID = 1001
    private const val REQUEST_ALARM = 2001
    private const val REQUEST_OPEN_APP = 2002
    private const val WINDOW_MILLIS = 10 * 60 * 1000L

    /** 下一个 hour:minute 的触发时间；今天的时间点已过就顺延到明天。 */
    fun nextTriggerAt(
        hour: Int,
        minute: Int,
        now: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val calendar = Calendar.getInstance(timeZone).apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (calendar.timeInMillis <= now) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        return calendar.timeInMillis
    }

    fun schedule(context: Context, hour: Int, minute: Int) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pendingIntent = alarmPendingIntent(context)
        alarmManager.cancel(pendingIntent)
        alarmManager.setWindow(
            AlarmManager.RTC_WAKEUP,
            nextTriggerAt(hour, minute, System.currentTimeMillis()),
            WINDOW_MILLIS,
            pendingIntent
        )
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        alarmManager.cancel(alarmPendingIntent(context))
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "学习提醒",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "每天提醒完成当天的学习目标"
            }
        )
    }

    private fun alarmPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, StudyReminderReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun openAppPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            REQUEST_OPEN_APP,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    const val REMINDER_NOTIFICATION_ID = NOTIFICATION_ID
}
