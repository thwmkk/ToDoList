package com.example.todolist.viewmodel

import android.content.Context
import com.example.todolist.database.DatabaseHelper
import com.example.todolist.model.User
import java.text.SimpleDateFormat
import java.util.*

class AuthViewModel(private val context: Context) {

    private val db = DatabaseHelper(context)

    fun register(email: String, password: String): Result<Unit> {
        if (email.isBlank() || password.isBlank())
            return Result.failure(Exception("Заполните все поля"))
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches())
            return Result.failure(Exception("Некорректный email"))
        if (password.length < 6)
            return Result.failure(Exception("Пароль должен содержать не менее 6 символов"))
        if (db.getUserByEmail(email) != null)
            return Result.failure(Exception("Пользователь с таким email уже существует"))

        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val user = User(email = email, password = password, registrationDate = date)
        val result = db.insertUser(user)
        return if (result != -1L) Result.success(Unit)
        else Result.failure(Exception("Ошибка при регистрации"))
    }

    fun login(email: String, password: String): Result<User> {
        if (email.isBlank() || password.isBlank())
            return Result.failure(Exception("Заполните все поля"))
        val user = db.getUserByEmail(email)
            ?: return Result.failure(Exception("Пользователь не найден"))
        if (user.password != password)
            return Result.failure(Exception("Неверный пароль"))
        return Result.success(user)
    }

    fun saveCurrentUser(userId: Int, email: String) {
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putInt("user_id", userId)
            .putString("user_email", email)
            .apply()
    }

    fun getCurrentUserId(): Int {
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        return prefs.getInt("user_id", -1)
    }

    fun logout() {
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }
}