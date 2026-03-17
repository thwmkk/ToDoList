package com.example.todolist.view

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.todolist.databinding.ActivityEditTaskBinding
import com.example.todolist.viewmodel.AuthViewModel
import com.example.todolist.viewmodel.DisciplineViewModel
import com.example.todolist.viewmodel.TaskViewModel
import java.util.*

class EditTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditTaskBinding
    private lateinit var taskViewModel: TaskViewModel
    private lateinit var disciplineViewModel: DisciplineViewModel
    private lateinit var authViewModel: AuthViewModel

    private var userId = -1
    private var selectedDate = ""
    private val priorities = listOf("Высокий", "Средний", "Низкий")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        taskViewModel = TaskViewModel(this)
        disciplineViewModel = DisciplineViewModel(this)
        authViewModel = AuthViewModel(this)
        userId = authViewModel.getCurrentUserId()

        val taskId = intent.getIntExtra("task_id", -1)
        val tasks = taskViewModel.getTasks(userId)
        val task = tasks.find { it.id == taskId } ?: run { finish(); return }

        val disciplines = disciplineViewModel.getDisciplines(userId)
        binding.spinnerDiscipline.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_dropdown_item,
            disciplines.map { it.name })

        binding.spinnerPriority.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_dropdown_item, priorities)

        // Заполняем текущими данными
        binding.etTaskName.setText(task.name)
        binding.etDescription.setText(task.description)
        selectedDate = task.deadline
        binding.tvSelectedDate.text = if (selectedDate.isNotBlank()) "Дедлайн: $selectedDate" else "Дедлайн не выбран"

        val discIndex = disciplines.indexOfFirst { it.id == task.disciplineId }
        if (discIndex != -1) binding.spinnerDiscipline.setSelection(discIndex)

        val priorityIndex = priorities.indexOf(task.priority)
        if (priorityIndex != -1) binding.spinnerPriority.setSelection(priorityIndex)

        binding.btnPickDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                selectedDate = "$y-${(m+1).toString().padStart(2,'0')}-${d.toString().padStart(2,'0')}"
                binding.tvSelectedDate.text = "Дедлайн: $selectedDate"
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.btnSaveTask.setOnClickListener {
            val name = binding.etTaskName.text.toString().trim()
            val description = binding.etDescription.text.toString().trim()
            val priority = priorities[binding.spinnerPriority.selectedItemPosition]
            val discipline = disciplines[binding.spinnerDiscipline.selectedItemPosition]

            val result = taskViewModel.updateTask(task, name, description, selectedDate, priority, discipline.id)
            result.onSuccess {
                Toast.makeText(this, "Изменения сохранены", Toast.LENGTH_SHORT).show()
                finish()
            }.onFailure { e ->
                Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}