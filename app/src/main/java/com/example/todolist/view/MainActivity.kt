package com.example.todolist.view

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todolist.R
import com.example.todolist.databinding.ActivityMainBinding
import com.example.todolist.model.Task
import com.example.todolist.viewmodel.AuthViewModel
import com.example.todolist.viewmodel.TaskViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var taskViewModel: TaskViewModel
    private lateinit var authViewModel: AuthViewModel
    private lateinit var adapter: TaskAdapter
    private var userId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        taskViewModel = TaskViewModel(this)
        authViewModel = AuthViewModel(this)
        userId = authViewModel.getCurrentUserId()

        adapter = TaskAdapter(
            mutableListOf(),
            onComplete = { task -> confirmComplete(task) },
            onEdit = { task ->
                val intent = Intent(this, EditTaskActivity::class.java)
                intent.putExtra("task_id", task.id)
                startActivity(intent)
            },
            onDelete = { task -> confirmDelete(task) }
        )

        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter

        binding.fabAddTask.setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadTasks()
    }

    private fun loadTasks() {
        val tasks = taskViewModel.getTasks(userId)
        adapter.updateList(tasks)
    }

    private fun confirmComplete(task: Task) {
        AlertDialog.Builder(this)
            .setTitle("Подтвердить выполнение")
            .setMessage("Отметить задачу «${task.name}» как выполненную?")
            .setPositiveButton("Да") { _, _ ->
                taskViewModel.completeTask(task.id)
                loadTasks()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun confirmDelete(task: Task) {
        AlertDialog.Builder(this)
            .setTitle("Удалить задачу")
            .setMessage("Вы уверены, что хотите удалить задачу «${task.name}»?")
            .setPositiveButton("Удалить") { _, _ ->
                taskViewModel.deleteTask(task.id)
                loadTasks()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_disciplines -> {
                startActivity(Intent(this, DisciplinesActivity::class.java))
                true
            }
            R.id.menu_schedule -> {
                startActivity(Intent(this, ScheduleActivity::class.java))
                true
            }
            R.id.menu_statistics -> {
                startActivity(Intent(this, StatisticsActivity::class.java))
                true
            }
            R.id.menu_notifications -> {
                startActivity(Intent(this, NotificationSettingsActivity::class.java))
                true
            }
            R.id.menu_logout -> {
                authViewModel.logout()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}