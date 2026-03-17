package com.example.todolist.viewmodel

import android.content.Context
import com.example.todolist.database.DatabaseHelper
import com.example.todolist.model.Discipline
import com.example.todolist.model.ScheduleSlot

class ScheduleViewModel(private val context: Context) {

    private val db = DatabaseHelper(context)

    fun getScheduleByDayAndWeek(userId: Int, day: String, weekType: String): List<Pair<ScheduleSlot, Discipline>> {
        return db.getScheduleByDayAndWeek(userId, day, weekType)
    }

    fun getSlotsByDiscipline(disciplineId: Int): List<ScheduleSlot> {
        return db.getScheduleSlots(disciplineId)
    }

    fun addSlot(disciplineId: Int, day: String, pairNumber: Int, weekType: String): Result<Unit> {
        if (day.isBlank()) return Result.failure(Exception("Выберите день недели"))
        if (pairNumber < 1 || pairNumber > 8) return Result.failure(Exception("Некорректный номер пары"))
        val slot = ScheduleSlot(
            disciplineId = disciplineId,
            dayOfWeek = day,
            pairNumber = pairNumber,
            weekType = weekType
        )
        val result = db.insertScheduleSlot(slot)
        return if (result != -1L) Result.success(Unit)
        else Result.failure(Exception("Ошибка при добавлении слота"))
    }

    fun deleteSlot(slotId: Int) {
        db.deleteScheduleSlot(slotId)
    }

    fun getAllSlotsForDay(userId: Int, day: String, weekType: String): List<Pair<ScheduleSlot, Discipline>> {
        return db.getScheduleByDayAndWeek(userId, day, weekType)
    }
}