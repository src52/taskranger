package com.example.task.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Database access object to access the database
 */
@Dao
interface ProjectDao {
    @Query("SELECT * from project ORDER BY projectId ASC")
    fun getAllProjectsAsFlow(): Flow<List<Project>>

    @Query("SELECT * from project ORDER BY projectId ASC")
    fun getAllProjects(): List<Project>

    @Query("SELECT * from project WHERE projectId = :id")
    fun getProjectAsFlow(id: Int): Flow<Project>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertProjectNoSuspend(project: Project)

    // Specify the conflict strategy as IGNORE, when the user tries to add an
    // existing Item into the database Room ignores the conflict.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(item: Project)

    @Update
    suspend fun update(item: Project)

    @Delete
    suspend fun delete(item: Project)
}
