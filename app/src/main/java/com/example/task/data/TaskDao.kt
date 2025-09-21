package com.example.task.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.DeleteColumn
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO to access the Task database
 */
@Dao
interface TaskDao {
    @Query("SELECT * from task ORDER BY taskTitle ASC")
    fun getAllItems(): Flow<List<Task>>

    @Query("SELECT * from project ORDER BY projectId ASC")
    fun getAllProjects(): Flow<List<Project>>

    @Query("SELECT * from project WHERE projectName = :name LIMIT 1")
    fun getProjectByName(name: String): Flow<Project>

    @Query("SELECT * from task WHERE taskId = :id LIMIT 1")
    fun getItem(id: Int): Flow<Task>

    @Query("SELECT * from project WHERE projectId = :id LIMIT 1")
    fun getProject(id: Int): Flow<Project>

    // Specify the conflict strategy as IGNORE, when the user tries to add an
    // existing Item into the database Room ignores the conflict.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(item: Task): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProject(project: Project)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertProjectNoSuspend(project: Project)

    @Query("DELETE FROM project WHERE projectId = :projectId")
    suspend fun deleteProjectFromTable(projectId: Int)

    @Query("DELETE FROM task WHERE projectId = :projectId")
    suspend fun deleteAllTasksByProjectId(projectId: Int)

    @Update
    suspend fun update(item: Task)

    @Delete
    @Transaction
    suspend fun delete(task: Task)

    @Transaction
    @Query("SELECT * FROM Project")
    suspend fun getProjectsWithTasks(): List<ProjectWithTasks>
}