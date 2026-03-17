package com.example.todolist.viewmodel

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.todolist.database.DatabaseHelper
import com.example.todolist.notification.DailySummaryReceiver
import com.example.todolist.notification.NotificationReceiver
import java.text.SimpleDateFormat
import java.util.*

class NotificationViewModel(private val context: Context) {

    private val db = DatabaseHelper(context)
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleDeadlineReminders(userId: Int) {
        val tasks = db.getTasks(userId)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val now = Calendar.getInstance()

        tasks.filter { it.status != "Выполнена" && it.deadline.isNotBlank() }.forEach { task ->
            try {
                val deadlineDate = sdf.parse(task.deadline) ?: return@forEach
                val deadlineCal = Calendar.getInstance().apply { time = deadlineDate }

                // Устанавливаем напоминание за 2 часа до конца дня дедлайна
                deadlineCal.set(Calendar.HOUR_OF_DAY, 22)
                deadlineCal.set(Calendar.MINUTE, 0)
                deadlineCal.set(Calendar.SECOND, 0)

                if (deadlineCal.after(now)) {
                    val intent = Intent(context, NotificationReceiver::class.java).apply {
                        putExtra("task_name", task.name)
                        putExtra("task_id", task.id)
                    }
                    val pendingIntent = PendingIntent.getBroadcast(
                        context,
                        task.id,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        deadlineCal.timeInMillis,
                        pendingIntent
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun scheduleDailySummary(userId: Int) {
        val intent = Intent(context, DailySummaryReceiver::class.java).apply {
            putExtra("user_id", userId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            1000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Устанавливаем на 8 утра каждый день
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            if (before(Calendar.getInstance())) add(Calendar.DAY_OF_YEAR, 1)
        }

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun cancelDailySummary() {
        val intent = Intent(context, DailySummaryReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            1000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun cancelDeadlineReminder(taskId: Int) {
        val intent = Intent(context, NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun getRemindersEnabled(userId: Int): Boolean {
        val user = db.getUserByEmail(getUserEmail(userId)) ?: return true
        return user.remindersEnabled == 1
    }

    fun getSummaryEnabled(userId: Int): Boolean {
        val user = db.getUserByEmail(getUserEmail(userId)) ?: return true
        return user.summaryEnabled == 1
    }

    fun updateSettings(userId: Int, reminders: Boolean, summary: Boolean) {
        db.updateUserSettings(userId, if (reminders) 1 else 0, if (summary) 1 else 0)
        if (reminders) scheduleDeadlineReminders(userId)
        else cancelAllDeadlineReminders(userId)
        if (summary) scheduleDailySummary(userId)
        else cancelDailySummary()
    }

    private fun cancelAllDeadlineReminders(userId: Int) {
        val tasks = db.getTasks(userId)
        tasks.forEach { cancelDeadlineReminder(it.id) }
    }

    private fun getUserEmail(userId: Int): String {
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        return prefs.getString("user_email", "") ?: ""
    }
}