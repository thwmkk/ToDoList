package com.example.todolist.view

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.todolist.databinding.ActivityNotificationSettingsBinding
import com.example.todolist.viewmodel.AuthViewModel
import com.example.todolist.viewmodel.NotificationViewModel

class NotificationSettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotificationSettingsBinding
    private lateinit var notificationViewModel: NotificationViewModel
    private lateinit var authViewModel: AuthViewModel
    private var userId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationSettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        notificationViewModel = NotificationViewModel(this)
        authViewModel = AuthViewModel(this)
        userId = authViewModel.getCurrentUserId()

        // Загружаем текущие настройки
        val prefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
        binding.switchReminders.isChecked = prefs.getBoolean("reminders_enabled", true)
        binding.switchSummary.isChecked = prefs.getBoolean("summary_enabled", true)

        binding.btnSaveSettings.setOnClickListener {
            val reminders = binding.switchReminders.isChecked
            val summary = binding.switchSummary.isChecked

            // Сохраняем в SharedPreferences
            prefs.edit()
                .putBoolean("reminders_enabled", reminders)
                .putBoolean("summary_enabled", summary)
                .apply()

            notificationViewModel.updateSettings(userId, reminders, summary)
            Toast.makeText(this, "Настройки сохранены", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}