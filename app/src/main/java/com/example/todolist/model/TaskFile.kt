package com.example.todolist.model

data class TaskFile(
    val id: Int = 0,
    val taskId: Int,
    val name: String,
    val filePath: String,
    val size: Long
)