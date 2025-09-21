package com.example.task.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository that provides insert, update, delete, and retrieve of [Item] from a given data source.
 */
interface TasksRepository {
    /**
     * Retrieve all the items from the the given data source.
     */
    fun getAllItemsStream(): Flow<List<Task>>

    fun getAllProjectsStream(): Flow<List<Project>>
    fun getProjectStreamByName(name: String): Flow<Project>

    /**
     * Retrieve an item from the given data source that matches with the [id].
     */
    fun getTaskStream(id: Int): Flow<Task>

    fun getProjectStream(id: Int): Flow<Project>

    /**
     * Insert item in the data source
     */
    suspend fun insertItem(task: Task): Long

    suspend fun insertProject(project: Project)

    suspend fun deleteProject(projectId: Int)

    /**
     * Delete item from the data source
     */
    suspend fun deleteItem(task: Task)

    /**
     * Update item in the data source
     */
    suspend fun updateItem(item: Task)
}