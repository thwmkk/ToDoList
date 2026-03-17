package com.example.todolist.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.todolist.model.*

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "todolist.db"
        const val DATABASE_VERSION = 1

        // Users
        const val TABLE_USERS = "users"
        const val COL_USER_ID = "id"
        const val COL_USER_EMAIL = "email"
        const val COL_USER_PASSWORD = "password"
        const val COL_USER_REG_DATE = "registration_date"
        const val COL_USER_CONFIRMED = "is_confirmed"
        const val COL_USER_REMINDERS = "reminders_enabled"
        const val COL_USER_SUMMARY = "summary_enabled"

        // Disciplines
        const val TABLE_DISCIPLINES = "disciplines"
        const val COL_DISC_ID = "id"
        const val COL_DISC_USER_ID = "user_id"
        const val COL_DISC_NAME = "name"

        // Tasks
        const val TABLE_TASKS = "tasks"
        const val COL_TASK_ID = "id"
        const val COL_TASK_USER_ID = "user_id"
        const val COL_TASK_DISC_ID = "discipline_id"
        const val COL_TASK_NAME = "name"
        const val COL_TASK_DESC = "description"
        const val COL_TASK_DEADLINE = "deadline"
        const val COL_TASK_PRIORITY = "priority"
        const val COL_TASK_STATUS = "status"
        const val COL_TASK_CREATED = "created_date"
        const val COL_TASK_COMPLETED = "completed_date"

        // Task Files
        const val TABLE_TASK_FILES = "task_files"
        const val COL_FILE_ID = "id"
        const val COL_FILE_TASK_ID = "task_id"
        const val COL_FILE_NAME = "name"
        const val COL_FILE_PATH = "file_path"
        const val COL_FILE_SIZE = "size"

        // Schedule Slots
        const val TABLE_SCHEDULE = "schedule_slots"
        const val COL_SLOT_ID = "id"
        const val COL_SLOT_DISC_ID = "discipline_id"
        const val COL_SLOT_DAY = "day_of_week"
        const val COL_SLOT_PAIR = "pair_number"
        const val COL_SLOT_WEEK = "week_type"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_USERS (
                $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_EMAIL TEXT NOT NULL UNIQUE,
                $COL_USER_PASSWORD TEXT NOT NULL,
                $COL_USER_REG_DATE TEXT NOT NULL,
                $COL_USER_CONFIRMED INTEGER DEFAULT 1,
                $COL_USER_REMINDERS INTEGER DEFAULT 1,
                $COL_USER_SUMMARY INTEGER DEFAULT 1
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_DISCIPLINES (
                $COL_DISC_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_DISC_USER_ID INTEGER NOT NULL,
                $COL_DISC_NAME TEXT NOT NULL,
                FOREIGN KEY($COL_DISC_USER_ID) REFERENCES $TABLE_USERS($COL_USER_ID)
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_TASKS (
                $COL_TASK_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TASK_USER_ID INTEGER NOT NULL,
                $COL_TASK_DISC_ID INTEGER NOT NULL,
                $COL_TASK_NAME TEXT NOT NULL,
                $COL_TASK_DESC TEXT,
                $COL_TASK_DEADLINE TEXT,
                $COL_TASK_PRIORITY TEXT DEFAULT 'Средний',
                $COL_TASK_STATUS TEXT DEFAULT 'В работе',
                $COL_TASK_CREATED TEXT NOT NULL,
                $COL_TASK_COMPLETED TEXT,
                FOREIGN KEY($COL_TASK_USER_ID) REFERENCES $TABLE_USERS($COL_USER_ID),
                FOREIGN KEY($COL_TASK_DISC_ID) REFERENCES $TABLE_DISCIPLINES($COL_DISC_ID)
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_TASK_FILES (
                $COL_FILE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_FILE_TASK_ID INTEGER NOT NULL,
                $COL_FILE_NAME TEXT NOT NULL,
                $COL_FILE_PATH TEXT NOT NULL,
                $COL_FILE_SIZE INTEGER NOT NULL,
                FOREIGN KEY($COL_FILE_TASK_ID) REFERENCES $TABLE_TASKS($COL_TASK_ID)
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_SCHEDULE (
                $COL_SLOT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_SLOT_DISC_ID INTEGER NOT NULL,
                $COL_SLOT_DAY TEXT NOT NULL,
                $COL_SLOT_PAIR INTEGER NOT NULL,
                $COL_SLOT_WEEK TEXT NOT NULL,
                FOREIGN KEY($COL_SLOT_DISC_ID) REFERENCES $TABLE_DISCIPLINES($COL_DISC_ID)
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TASK_FILES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SCHEDULE")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TASKS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DISCIPLINES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    // ==================== USERS ====================

    fun insertUser(user: User): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USER_EMAIL, user.email)
            put(COL_USER_PASSWORD, user.password)
            put(COL_USER_REG_DATE, user.registrationDate)
            put(COL_USER_CONFIRMED, user.isConfirmed)
            put(COL_USER_REMINDERS, user.remindersEnabled)
            put(COL_USER_SUMMARY, user.summaryEnabled)
        }
        return db.insert(TABLE_USERS, null, values)
    }

    fun getUserByEmail(email: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS, null,
            "$COL_USER_EMAIL = ?", arrayOf(email),
            null, null, null
        )
        return if (cursor.moveToFirst()) {
            val user = User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PASSWORD)),
                registrationDate = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_REG_DATE)),
                isConfirmed = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_CONFIRMED)),
                remindersEnabled = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_REMINDERS)),
                summaryEnabled = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_SUMMARY))
            )
            cursor.close()
            user
        } else {
            cursor.close()
            null
        }
    }

    fun updateUserSettings(userId: Int, reminders: Int, summary: Int) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USER_REMINDERS, reminders)
            put(COL_USER_SUMMARY, summary)
        }
        db.update(TABLE_USERS, values, "$COL_USER_ID = ?", arrayOf(userId.toString()))
    }

    // ==================== DISCIPLINES ====================

    fun insertDiscipline(discipline: Discipline): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_DISC_USER_ID, discipline.userId)
            put(COL_DISC_NAME, discipline.name)
        }
        return db.insert(TABLE_DISCIPLINES, null, values)
    }

    fun getDisciplines(userId: Int): List<Discipline> {
        val list = mutableListOf<Discipline>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_DISCIPLINES, null,
            "$COL_DISC_USER_ID = ?", arrayOf(userId.toString()),
            null, null, COL_DISC_NAME
        )
        while (cursor.moveToNext()) {
            list.add(Discipline(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_DISC_ID)),
                userId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_DISC_USER_ID)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(COL_DISC_NAME))
            ))
        }
        cursor.close()
        return list
    }

    fun updateDiscipline(discipline: Discipline) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_DISC_NAME, discipline.name)
        }
        db.update(TABLE_DISCIPLINES, values, "$COL_DISC_ID = ?", arrayOf(discipline.id.toString()))
    }

    fun deleteDiscipline(disciplineId: Int) {
        val db = writableDatabase
        db.delete(TABLE_TASKS, "$COL_TASK_DISC_ID = ?", arrayOf(disciplineId.toString()))
        db.delete(TABLE_SCHEDULE, "$COL_SLOT_DISC_ID = ?", arrayOf(disciplineId.toString()))
        db.delete(TABLE_DISCIPLINES, "$COL_DISC_ID = ?", arrayOf(disciplineId.toString()))
    }

    // ==================== TASKS ====================

    fun insertTask(task: Task): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TASK_USER_ID, task.userId)
            put(COL_TASK_DISC_ID, task.disciplineId)
            put(COL_TASK_NAME, task.name)
            put(COL_TASK_DESC, task.description)
            put(COL_TASK_DEADLINE, task.deadline)
            put(COL_TASK_PRIORITY, task.priority)
            put(COL_TASK_STATUS, task.status)
            put(COL_TASK_CREATED, task.createdDate)
            put(COL_TASK_COMPLETED, task.completedDate)
        }
        return db.insert(TABLE_TASKS, null, values)
    }

    fun getTasks(userId: Int): List<Task> {
        val list = mutableListOf<Task>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_TASKS, null,
            "$COL_TASK_USER_ID = ?", arrayOf(userId.toString()),
            null, null, "$COL_TASK_DEADLINE ASC"
        )
        while (cursor.moveToNext()) {
            list.add(cursor.toTask())
        }
        cursor.close()
        return list
    }

    fun getTasksByDate(userId: Int, date: String): List<Task> {
        val list = mutableListOf<Task>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_TASKS, null,
            "$COL_TASK_USER_ID = ? AND $COL_TASK_DEADLINE = ?",
            arrayOf(userId.toString(), date),
            null, null, null
        )
        while (cursor.moveToNext()) {
            list.add(cursor.toTask())
        }
        cursor.close()
        return list
    }

    fun updateTask(task: Task) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TASK_DISC_ID, task.disciplineId)
            put(COL_TASK_NAME, task.name)
            put(COL_TASK_DESC, task.description)
            put(COL_TASK_DEADLINE, task.deadline)
            put(COL_TASK_PRIORITY, task.priority)
            put(COL_TASK_STATUS, task.status)
            put(COL_TASK_COMPLETED, task.completedDate)
        }
        db.update(TABLE_TASKS, values, "$COL_TASK_ID = ?", arrayOf(task.id.toString()))
    }

    fun updateTaskStatus(taskId: Int, status: String, completedDate: String = "") {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TASK_STATUS, status)
            put(COL_TASK_COMPLETED, completedDate)
        }
        db.update(TABLE_TASKS, values, "$COL_TASK_ID = ?", arrayOf(taskId.toString()))
    }

    fun deleteTask(taskId: Int) {
        val db = writableDatabase
        db.delete(TABLE_TASK_FILES, "$COL_FILE_TASK_ID = ?", arrayOf(taskId.toString()))
        db.delete(TABLE_TASKS, "$COL_TASK_ID = ?", arrayOf(taskId.toString()))
    }

    private fun android.database.Cursor.toTask() = Task(
        id = getInt(getColumnIndexOrThrow(COL_TASK_ID)),
        userId = getInt(getColumnIndexOrThrow(COL_TASK_USER_ID)),
        disciplineId = getInt(getColumnIndexOrThrow(COL_TASK_DISC_ID)),
        name = getString(getColumnIndexOrThrow(COL_TASK_NAME)),
        description = getString(getColumnIndexOrThrow(COL_TASK_DESC)) ?: "",
        deadline = getString(getColumnIndexOrThrow(COL_TASK_DEADLINE)) ?: "",
        priority = getString(getColumnIndexOrThrow(COL_TASK_PRIORITY)) ?: "Средний",
        status = getString(getColumnIndexOrThrow(COL_TASK_STATUS)),
        createdDate = getString(getColumnIndexOrThrow(COL_TASK_CREATED)),
        completedDate = getString(getColumnIndexOrThrow(COL_TASK_COMPLETED)) ?: ""
    )

    // ==================== TASK FILES ====================

    fun insertTaskFile(file: TaskFile): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_FILE_TASK_ID, file.taskId)
            put(COL_FILE_NAME, file.name)
            put(COL_FILE_PATH, file.filePath)
            put(COL_FILE_SIZE, file.size)
        }
        return db.insert(TABLE_TASK_FILES, null, values)
    }

    fun getTaskFiles(taskId: Int): List<TaskFile> {
        val list = mutableListOf<TaskFile>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_TASK_FILES, null,
            "$COL_FILE_TASK_ID = ?", arrayOf(taskId.toString()),
            null, null, null
        )
        while (cursor.moveToNext()) {
            list.add(TaskFile(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_FILE_ID)),
                taskId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_FILE_TASK_ID)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(COL_FILE_NAME)),
                filePath = cursor.getString(cursor.getColumnIndexOrThrow(COL_FILE_PATH)),
                size = cursor.getLong(cursor.getColumnIndexOrThrow(COL_FILE_SIZE))
            ))
        }
        cursor.close()
        return list
    }

    fun deleteTaskFile(fileId: Int) {
        val db = writableDatabase
        db.delete(TABLE_TASK_FILES, "$COL_FILE_ID = ?", arrayOf(fileId.toString()))
    }

    // ==================== SCHEDULE ====================

    fun insertScheduleSlot(slot: ScheduleSlot): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_SLOT_DISC_ID, slot.disciplineId)
            put(COL_SLOT_DAY, slot.dayOfWeek)
            put(COL_SLOT_PAIR, slot.pairNumber)
            put(COL_SLOT_WEEK, slot.weekType)
        }
        return db.insert(TABLE_SCHEDULE, null, values)
    }

    fun getScheduleSlots(disciplineId: Int): List<ScheduleSlot> {
        val list = mutableListOf<ScheduleSlot>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_SCHEDULE, null,
            "$COL_SLOT_DISC_ID = ?", arrayOf(disciplineId.toString()),
            null, null, null
        )
        while (cursor.moveToNext()) {
            list.add(ScheduleSlot(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SLOT_ID)),
                disciplineId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SLOT_DISC_ID)),
                dayOfWeek = cursor.getString(cursor.getColumnIndexOrThrow(COL_SLOT_DAY)),
                pairNumber = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SLOT_PAIR)),
                weekType = cursor.getString(cursor.getColumnIndexOrThrow(COL_SLOT_WEEK))
            ))
        }
        cursor.close()
        return list
    }

    fun getScheduleByDayAndWeek(userId: Int, day: String, weekType: String): List<Pair<ScheduleSlot, Discipline>> {
        val list = mutableListOf<Pair<ScheduleSlot, Discipline>>()
        val db = readableDatabase
        val cursor = db.rawQuery("""
            SELECT s.*, d.${COL_DISC_NAME} FROM $TABLE_SCHEDULE s
            JOIN $TABLE_DISCIPLINES d ON s.$COL_SLOT_DISC_ID = d.$COL_DISC_ID
            WHERE d.$COL_DISC_USER_ID = ? AND s.$COL_SLOT_DAY = ? AND s.$COL_SLOT_WEEK = ?
            ORDER BY s.$COL_SLOT_PAIR ASC
        """, arrayOf(userId.toString(), day, weekType))
        while (cursor.moveToNext()) {
            val slot = ScheduleSlot(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SLOT_ID)),
                disciplineId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SLOT_DISC_ID)),
                dayOfWeek = cursor.getString(cursor.getColumnIndexOrThrow(COL_SLOT_DAY)),
                pairNumber = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SLOT_PAIR)),
                weekType = cursor.getString(cursor.getColumnIndexOrThrow(COL_SLOT_WEEK))
            )
            val discipline = Discipline(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SLOT_DISC_ID)),
                userId = userId,
                name = cursor.getString(cursor.getColumnIndexOrThrow(COL_DISC_NAME))
            )
            list.add(Pair(slot, discipline))
        }
        cursor.close()
        return list
    }

    fun deleteScheduleSlot(slotId: Int) {
        val db = writableDatabase
        db.delete(TABLE_SCHEDULE, "$COL_SLOT_ID = ?", arrayOf(slotId.toString()))
    }

    fun deleteScheduleByDiscipline(disciplineId: Int) {
        val db = writableDatabase
        db.delete(TABLE_SCHEDULE, "$COL_SLOT_DISC_ID = ?", arrayOf(disciplineId.toString()))
    }
}