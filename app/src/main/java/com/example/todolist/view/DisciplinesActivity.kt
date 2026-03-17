package com.example.todolist.view

import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todolist.databinding.ActivityDisciplinesBinding
import com.example.todolist.model.Discipline
import com.example.todolist.viewmodel.AuthViewModel
import com.example.todolist.viewmodel.DisciplineViewModel

class DisciplinesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDisciplinesBinding
    private lateinit var disciplineViewModel: DisciplineViewModel
    private lateinit var authViewModel: AuthViewModel
    private lateinit var adapter: DisciplineAdapter
    private var userId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDisciplinesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        disciplineViewModel = DisciplineViewModel(this)
        authViewModel = AuthViewModel(this)
        userId = authViewModel.getCurrentUserId()

        adapter = DisciplineAdapter(
            mutableListOf(),
            onEdit = { discipline -> showEditDialog(discipline) },
            onDelete = { discipline -> showDeleteDialog(discipline) }
        )

        binding.rvDisciplines.layoutManager = LinearLayoutManager(this)
        binding.rvDisciplines.adapter = adapter

        loadDisciplines()

        binding.fabAddDiscipline.setOnClickListener {
            showAddDialog()
        }
    }

    private fun loadDisciplines() {
        val list = disciplineViewModel.getDisciplines(userId)
        adapter.updateList(list)
    }

    private fun showAddDialog() {
        val input = EditText(this)
        input.hint = "Название дисциплины"
        AlertDialog.Builder(this)
            .setTitle("Добавить дисциплину")
            .setView(input)
            .setPositiveButton("Добавить") { _, _ ->
                val name = input.text.toString().trim()
                val result = disciplineViewModel.addDiscipline(userId, name)
                result.onSuccess { loadDisciplines() }
                result.onFailure { e ->
                    android.widget.Toast.makeText(this, e.message, android.widget.Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showEditDialog(discipline: Discipline) {
        val input = EditText(this)
        input.setText(discipline.name)
        AlertDialog.Builder(this)
            .setTitle("Редактировать дисциплину")
            .setView(input)
            .setPositiveButton("Сохранить") { _, _ ->
                val newName = input.text.toString().trim()
                val result = disciplineViewModel.updateDiscipline(discipline, newName)
                result.onSuccess { loadDisciplines() }
                result.onFailure { e ->
                    android.widget.Toast.makeText(this, e.message, android.widget.Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showDeleteDialog(discipline: Discipline) {
        AlertDialog.Builder(this)
            .setTitle("Удалить дисциплину")
            .setMessage("Вы уверены? Все задачи и слоты расписания этой дисциплины также будут удалены.")
            .setPositiveButton("Удалить") { _, _ ->
                disciplineViewModel.deleteDiscipline(discipline.id)
                loadDisciplines()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}