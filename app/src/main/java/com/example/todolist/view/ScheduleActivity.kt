package com.example.todolist.view

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todolist.databinding.ActivityScheduleBinding
import com.example.todolist.model.Discipline
import com.example.todolist.viewmodel.AuthViewModel
import com.example.todolist.viewmodel.DisciplineViewModel
import com.example.todolist.viewmodel.ScheduleViewModel

class ScheduleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityScheduleBinding
    private lateinit var scheduleViewModel: ScheduleViewModel
    private lateinit var disciplineViewModel: DisciplineViewModel
    private lateinit var authViewModel: AuthViewModel
    private lateinit var adapter: ScheduleAdapter
    private var userId = -1

    private val days = listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота")
    private val weeks = listOf("Чётная", "Нечётная")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScheduleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        scheduleViewModel = ScheduleViewModel(this)
        disciplineViewModel = DisciplineViewModel(this)
        authViewModel = AuthViewModel(this)
        userId = authViewModel.getCurrentUserId()

        // Настройка спиннеров
        binding.spinnerWeek.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_dropdown_item, weeks)
        binding.spinnerDay.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_dropdown_item, days)

        adapter = ScheduleAdapter(mutableListOf()) { slot ->
            AlertDialog.Builder(this)
                .setTitle("Удалить слот?")
                .setPositiveButton("Удалить") { _, _ ->
                    scheduleViewModel.deleteSlot(slot.id)
                    loadSchedule()
                }
                .setNegativeButton("Отмена", null)
                .show()
        }

        binding.rvSchedule.layoutManager = LinearLayoutManager(this)
        binding.rvSchedule.adapter = adapter

        binding.spinnerWeek.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: android.view.View?, pos: Int, id: Long) { loadSchedule() }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }

        binding.spinnerDay.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: android.view.View?, pos: Int, id: Long) { loadSchedule() }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }

        binding.fabAddSlot.setOnClickListener { showAddSlotDialog() }

        loadSchedule()
    }

    private fun loadSchedule() {
        val day = binding.spinnerDay.selectedItem.toString()
        val week = binding.spinnerWeek.selectedItem.toString()
        val slots = scheduleViewModel.getScheduleByDayAndWeek(userId, day, week)
        adapter.updateList(slots)
    }

    private fun showAddSlotDialog() {
        val disciplines = disciplineViewModel.getDisciplines(userId)
        if (disciplines.isEmpty()) {
            Toast.makeText(this, "Сначала добавьте дисциплины", Toast.LENGTH_SHORT).show()
            return
        }

        val dialogView = LayoutInflater.from(this).inflate(android.R.layout.select_dialog_item, null)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 16, 48, 16) }

        val spinnerDisc = Spinner(this)
        spinnerDisc.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_dropdown_item,
            disciplines.map { it.name })

        val spinnerPair = Spinner(this)
        spinnerPair.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_dropdown_item,
            (1..8).map { "$it пара" })

        layout.addView(TextView(this).apply { text = "Дисциплина:" })
        layout.addView(spinnerDisc)
        layout.addView(TextView(this).apply { text = "Номер пары:"; setPadding(0, 16, 0, 0) })
        layout.addView(spinnerPair)

        AlertDialog.Builder(this)
            .setTitle("Добавить занятие")
            .setView(layout)
            .setPositiveButton("Добавить") { _, _ ->
                val selectedDiscipline = disciplines[spinnerDisc.selectedItemPosition]
                val pairNumber = spinnerPair.selectedItemPosition + 1
                val day = binding.spinnerDay.selectedItem.toString()
                val week = binding.spinnerWeek.selectedItem.toString()

                val result = scheduleViewModel.addSlot(selectedDiscipline.id, day, pairNumber, week)
                result.onSuccess { loadSchedule() }
                result.onFailure { e ->
                    Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}