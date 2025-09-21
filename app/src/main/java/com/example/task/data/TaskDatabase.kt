package com.example.task.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.util.concurrent.Executors


/**
 * Database class with a singleton Instance object.
 */
@Database(entities = [Task::class, Project::class], version = 3, exportSchema = false)
abstract class TaskDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun projectDao(): ProjectDao

    /**
     * Inserts initial data into the database if it is currently empty.
     */
    private fun populateInitialData() {
        if (projectDao().getAllProjects().isEmpty()) {
            runInTransaction {
                projectDao().insertProjectNoSuspend(Project(1, isDefault = true))
            }
        }
    }

    companion object {
        @Volatile
        private var instance: TaskDatabase? = null

        fun getDatabase(context: Context): TaskDatabase {
            val taskDatabase = instance ?: synchronized(this) {
                Room.databaseBuilder(context, TaskDatabase::class.java, "item_database")
                    .build()
                    .also { instance = it }
            }
            Executors.newSingleThreadScheduledExecutor().execute {
                taskDatabase.populateInitialData()
            }

            return taskDatabase
        }
    }
}