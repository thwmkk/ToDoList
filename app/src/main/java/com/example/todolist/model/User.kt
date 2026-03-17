package com.example.todolist.model

data class User(
    val id: Int = 0,
    val email: String,
    val password: String,
    val registrationDate: String,
    val isConfirmed: Int = 1,
    val remindersEnabled: Int = 1,
    val summaryEnabled: Int = 1
)