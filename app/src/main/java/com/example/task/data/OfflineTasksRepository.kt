package com.example.task.data

import kotlinx.coroutines.flow.Flow

class OfflineTasksRepository(private val taskDao: TaskDao) : TasksRepository {
    override fun getAllItemsStream(): Flow<List<Task>> = taskDao.getAllItems()

    override fun getAllProjectsStream(): Flow<List<Project>> = taskDao.getAllProjects()

    override fun getProjectStreamByName(name: String): Flow<Project> = taskDao.getProjectByName(name)

    override fun getTaskStream(id: Int): Flow<Task> = taskDao.getItem(id)

    override fun getProjectStream(id: Int): Flow<Project>  = taskDao.getProject(id)

    override suspend fun insertItem(task: Task): Long = taskDao.insert(task)

    override suspend fun insertProject(project: Project) =
        taskDao.insertProject(project.apply{ createdAt = System.currentTimeMillis() })

    override suspend fun deleteProject(projectId: Int) {
        taskDao.deleteAllTasksByProjectId(projectId)
        taskDao.deleteProjectFromTable(projectId)
    }

    override suspend fun deleteItem(task: Task) = taskDao.delete(task)

    override suspend fun updateItem(item: Task) = taskDao.update(item)
}
