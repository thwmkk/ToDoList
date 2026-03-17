package com.example.todolist.viewmodel

import android.content.Context
import android.net.Uri
import com.example.todolist.database.DatabaseHelper
import com.example.todolist.model.Task
import com.example.todolist.model.TaskFile
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class TaskViewModel(private val context: Context) {

    private val db = DatabaseHelper(context)

    fun getTasks(userId: Int): List<Task> {
        return db.getTasks(userId)
    }

    fun addTask(
        userId: Int,
        disciplineId: Int,
        name: String,
        description: String,
        deadline: String,
        priority: String
    ): Result<Long> {
        if (name.isBlank()) return Result.failure(Exception("Введите название задачи"))
        if (disciplineId == -1) return Result.failure(Exception("Выберите дисциплину"))
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val task = Task(
            userId = userId,
            disciplineId = disciplineId,
            name = name,
            description = description,
            deadline = deadline,
            priority = priority,
            createdDate = date
        )
        val id = db.insertTask(task)
        return if (id != -1L) Result.success(id)
        else Result.failure(Exception("Ошибка при добавлении задачи"))
    }

    fun updateTask(task: Task, name: String, description: String,
                   deadline: String, priority: String, disciplineId: Int): Result<Unit> {
        if (name.isBlank()) return Result.failure(Exception("Введите название задачи"))
        val updated = task.copy(
            name = name,
            description = description,
            deadline = deadline,
            priority = priority,
            disciplineId = disciplineId
        )
        db.updateTask(updated)
        return Result.success(Unit)
    }

    fun deleteTask(taskId: Int) {
        db.deleteTask(taskId)
    }

    fun completeTask(taskId: Int) {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        db.updateTaskStatus(taskId, "Выполнена", date)
    }

    fun validateFileFormat(uri: Uri): Boolean {
        val name = getFileName(uri).lowercase()
        return name.endsWith(".pdf") || name.endsWith(".doc") ||
                name.endsWith(".docx") || name.endsWith(".jpg") ||
                name.endsWith(".jpeg") || name.endsWith(".png")
    }

    fun validateFileSize(uri: Uri): Boolean {
        val fileSize = context.contentResolver.openFileDescriptor(uri, "r")?.statSize ?: 0
        return fileSize <= 10 * 1024 * 1024 // 10 МБ
    }

    fun attachFile(taskId: Int, uri: Uri): Result<Unit> {
        if (!validateFileFormat(uri))
            return Result.failure(Exception("Недопустимый формат файла. Разрешены: PDF, DOC, DOCX, JPG, PNG"))
        if (!validateFileSize(uri))
            return Result.failure(Exception("Файл слишком большой. Максимальный размер — 10 МБ"))

        return try {
            val fileName = getFileName(uri)
            val filesDir = File(context.filesDir, "task_files/$taskId")
            filesDir.mkdirs()
            val destFile = File(filesDir, fileName)

            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }

            val fileSize = destFile.length()
            val taskFile = TaskFile(
                taskId = taskId,
                name = fileName,
                filePath = destFile.absolutePath,
                size = fileSize
            )
            db.insertTaskFile(taskFile)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Ошибка при прикреплении файла"))
        }
    }

    fun getTaskFiles(taskId: Int): List<TaskFile> {
        return db.getTaskFiles(taskId)
    }

    fun deleteTaskFile(fileId: Int, filePath: String) {
        File(filePath).delete()
        db.deleteTaskFile(fileId)
    }

    private fun getFileName(uri: Uri): String {
        var name = "file_${System.currentTimeMillis()}"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (idx != -1) name = cursor.getString(idx)
            }
        }
        return name
    }
}