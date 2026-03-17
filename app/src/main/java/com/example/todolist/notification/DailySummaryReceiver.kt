package com.example.todolist.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.todolist.R
import com.example.todolist.database.DatabaseHelper
import java.text.SimpleDateFormat
import java.util.*

class DailySummaryReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val userId = intent.getIntExtra("user_id", -1)
        if (userId == -1) return

        val db = DatabaseHelper(context)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val tasks = db.getTasksByDate(userId, today)

        val dayOfWeek = SimpleDateFormat("EEEE", Locale("ru")).format(Date())
            .replaceFirstChar { it.uppercase() }

        // Получаем текущую неделю из настроек
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val weekType = prefs.getString("selected_week", "Чётная") ?: "Чётная"

        val slots = db.getScheduleByDayAndWeek(userId, dayOfWeek, weekType)

        val taskText = if (tasks.isEmpty()) "Задач на сегодня нет"
        else "Задач на сегодня: ${tasks.size}"

        val scheduleText = if (slots.isEmpty()) "Занятий нет"
        else "Занятий: ${slots.size}"

        createNotificationChannel(context)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Ежедневная сводка")
            .setContentText("$taskText | $scheduleText")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("$taskText\n$scheduleText"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(2000, notification)
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Ежедневная сводка",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "summary_channel"
    }
}