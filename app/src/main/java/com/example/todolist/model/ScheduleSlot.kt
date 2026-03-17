package com.example.todolist.model

data class ScheduleSlot(
    val id: Int = 0,
    val disciplineId: Int,
    val dayOfWeek: String,
    val pairNumber: Int,
    val weekType: String
)