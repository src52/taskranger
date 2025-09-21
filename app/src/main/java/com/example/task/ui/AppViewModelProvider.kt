package com.example.task.ui

import android.app.Application
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.task.TaskRangerApplication
import com.example.task.ui.home.TaskHomeViewModel
import com.example.task.ui.task.NewProjectViewModel
import com.example.task.ui.task.TaskDetailsViewModel

/**
 * Provides Factory to create instance of ViewModel for the entire app
 */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        // Initializer for ItemDetailsViewModel
        initializer {
            TaskDetailsViewModel(
                this.createSavedStateHandle(),
                taskRangerApplication().container.tasksRepository
            )
        }

        // Initializer for HomeViewModel
        initializer {
            TaskHomeViewModel(this.createSavedStateHandle(), taskRangerApplication().container.tasksRepository)
        }
        initializer {
            NewProjectViewModel(taskRangerApplication().container.tasksRepository)
        }
    }
}

fun CreationExtras.taskRangerApplication(): TaskRangerApplication =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as TaskRangerApplication)
