package com.example.todolist.model

data class Task(
    val id: Int = 0,
    val userId: Int,
    val disciplineId: Int,
    val name: String,
    val description: String = "",
    val deadline: String = "",
    val priority: String = "Средний",
    val status: String = "В работе",
    val createdDate: String,
    val completedDate: String = ""
)