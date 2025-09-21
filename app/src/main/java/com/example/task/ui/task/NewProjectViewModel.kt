package com.example.task.ui.task

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.task.data.Project
import com.example.task.data.TasksRepository


/**
 * ViewModel to retrieve, update and delete an item from the []'s data source.
 */
class NewProjectViewModel(
    private val tasksRepository: TasksRepository
) : ViewModel() {
    init {
        Log.i("Initialized View Model", "Initialized the New Task ViewModel!")
    }

    suspend fun createProject(projectName: String) {
        Log.i("TASK", "Create project $projectName")
        tasksRepository.insertProject(Project(projectName = projectName, isDefault = false))
    }

    companion object {
        private const val TIMEOUT_MILLIS = 10_000L
    }
}