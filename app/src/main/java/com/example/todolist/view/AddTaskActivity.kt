package com.example.todolist.view

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todolist.databinding.ActivityAddTaskBinding
import com.example.todolist.viewmodel.AuthViewModel
import com.example.todolist.viewmodel.DisciplineViewModel
import com.example.todolist.viewmodel.TaskViewModel
import java.util.*

class AddTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTaskBinding
    private lateinit var taskViewModel: TaskViewModel
    private lateinit var disciplineViewModel: DisciplineViewModel
    private lateinit var authViewModel: AuthViewModel
    private lateinit var fileAdapter: FileAdapter

    private var userId = -1
    private var selectedDate = ""
    private val selectedFiles = mutableListOf<Uri>()
    private val priorities = listOf("Высокий", "Средний", "Низкий")

    private val filePicker = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        uris.forEach { uri ->
            if (!taskViewModel.validateFileFormat(uri)) {
                Toast.makeText(this,
                    "Недопустимый формат файла. Разрешены: PDF, DOC, DOCX, JPG, PNG",
                    Toast.LENGTH_SHORT).show()
                return@forEach
            }
            if (!taskViewModel.validateFileSize(uri)) {
                Toast.makeText(this,
                    "Файл слишком большой. Максимальный размер — 10 МБ",
                    Toast.LENGTH_SHORT).show()
                return@forEach
            }
            selectedFiles.add(uri)
        }
        fileAdapter.updateList(selectedFiles)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        taskViewModel = TaskViewModel(this)
        disciplineViewModel = DisciplineViewModel(this)
        authViewModel = AuthViewModel(this)
        userId = authViewModel.getCurrentUserId()

        // Дисциплины
        val disciplines = disciplineViewModel.getDisciplines(userId)
        if (disciplines.isEmpty()) {
            Toast.makeText(this, "Сначала добавьте дисциплины", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        binding.spinnerDiscipline.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_dropdown_item,
            disciplines.map { it.name })

        // Приоритеты
        binding.spinnerPriority.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_dropdown_item, priorities)
        binding.spinnerPriority.setSelection(1)

        // Файлы
        fileAdapter = FileAdapter(mutableListOf()) { uri ->
            selectedFiles.remove(uri)
            fileAdapter.updateList(selectedFiles)
        }
        binding.rvFiles.layoutManager = LinearLayoutManager(this)
        binding.rvFiles.adapter = fileAdapter

        // Дата
        binding.btnPickDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                selectedDate = "$y-${(m+1).toString().padStart(2,'0')}-${d.toString().padStart(2,'0')}"
                binding.tvSelectedDate.text = "Дедлайн: $selectedDate"
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        // Прикрепить файлы
        binding.btnAttachFile.setOnClickListener {
            filePicker.launch("*/*")
        }

        // Сохранить
        binding.btnSaveTask.setOnClickListener {
            val name = binding.etTaskName.text.toString().trim()
            val description = binding.etDescription.text.toString().trim()
            val priority = priorities[binding.spinnerPriority.selectedItemPosition]
            val discipline = disciplines[binding.spinnerDiscipline.selectedItemPosition]

            val result = taskViewModel.addTask(userId, discipline.id, name, description, selectedDate, priority)
            result.onSuccess { taskId ->
                selectedFiles.forEach { uri ->
                    taskViewModel.attachFile(taskId.toInt(), uri)
                }
                Toast.makeText(this, "Задача добавлена", Toast.LENGTH_SHORT).show()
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