package com.example.todolist.viewmodel

import android.content.Context
import com.example.todolist.database.DatabaseHelper
import com.example.todolist.model.Discipline

class DisciplineViewModel(private val context: Context) {

    private val db = DatabaseHelper(context)

    fun getDisciplines(userId: Int): List<Discipline> {
        return db.getDisciplines(userId)
    }

    fun addDiscipline(userId: Int, name: String): Result<Unit> {
        if (name.isBlank())
            return Result.failure(Exception("Введите название дисциплины"))
        if (name.length > 100)
            return Result.failure(Exception("Название слишком длинное"))
        val discipline = Discipline(userId = userId, name = name)
        val result = db.insertDiscipline(discipline)
        return if (result != -1L) Result.success(Unit)
        else Result.failure(Exception("Ошибка при добавлении дисциплины"))
    }

    fun updateDiscipline(discipline: Discipline, newName: String): Result<Unit> {
        if (newName.isBlank())
            return Result.failure(Exception("Введите название дисциплины"))
        val updated = discipline.copy(name = newName)
        db.updateDiscipline(updated)
        return Result.success(Unit)
    }

    fun deleteDiscipline(disciplineId: Int) {
        db.deleteDiscipline(disciplineId)
    }
}