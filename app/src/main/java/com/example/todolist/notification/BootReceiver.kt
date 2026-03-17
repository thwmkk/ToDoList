package com.example.todolist.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.todolist.viewmodel.AuthViewModel
import com.example.todolist.viewmodel.NotificationViewModel

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val authViewModel = AuthViewModel(context)
            val userId = authViewModel.getCurrentUserId()
            if (userId != -1) {
                val notificationViewModel = NotificationViewModel(context)
                val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                if (prefs.getBoolean("reminders_enabled", true)) {
                    notificationViewModel.scheduleDeadlineReminders(userId)
                }
                if (prefs.getBoolean("summary_enabled", true)) {
                    notificationViewModel.scheduleDailySummary(userId)
                }
            }
        }
    }
}