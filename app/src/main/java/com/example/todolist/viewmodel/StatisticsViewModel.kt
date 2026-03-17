package com.example.todolist.viewmodel

import android.content.Context
import com.example.todolist.database.DatabaseHelper
import com.example.todolist.model.Discipline
import com.example.todolist.model.Task

class StatisticsViewModel(private val context: Context) {

    private val db = DatabaseHelper(context)

    data class TaskStats(
        val total: Int,
        val completed: Int,
        val overdue: Int,
        val inProgress: Int
    )

    data class DisciplineStats(
        val discipline: Discipline,
        val total: Int,
        val completed: Int,
        val overdue: Int,
        val coefficient: Float
    )

    fun getTaskStats(userId: Int): TaskStats {
        val tasks = db.getTasks(userId)
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date())

        val completed = tasks.count { it.status == "Выполнена" }
        val overdue = tasks.count {
            it.status != "Выполнена" && it.deadline.isNotBlank() && it.deadline < today
        }
        val inProgress = tasks.count { it.status != "Выполнена" }

        return TaskStats(
            total = tasks.size,
            completed = completed,
            overdue = overdue,
            inProgress = inProgress
        )
    }

    fun getDisciplineStats(userId: Int): List<DisciplineStats> {
        val disciplines = db.getDisciplines(userId)
        val tasks = db.getTasks(userId)
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date())

        return disciplines.map { discipline ->
            val disciplineTasks = tasks.filter { it.disciplineId == discipline.id }
            val completed = disciplineTasks.count { it.status == "Выполнена" }
            val overdue = disciplineTasks.count {
                it.status != "Выполнена" && it.deadline.isNotBlank() && it.deadline < today
            }
            val coefficient = if (disciplineTasks.isEmpty()) 0f
            else (overdue.toFloat() / disciplineTasks.size) * 100

            DisciplineStats(
                discipline = discipline,
                total = disciplineTasks.size,
                completed = completed,
                overdue = overdue,
                coefficient = coefficient
            )
        }.filter { it.total > 0 }
            .sortedByDescending { it.coefficient }
    }
}