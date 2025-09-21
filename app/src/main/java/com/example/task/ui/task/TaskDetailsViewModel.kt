package com.example.task.ui.task

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.task.data.Task
import com.example.task.data.TasksRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch

/**
 * ViewModel to retrieve, update and delete an item from the [ItemsRepository]'s data source.
 */
class TaskDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val tasksRepository: TasksRepository
) : ViewModel() {
    var taskId: Int = checkNotNull(savedStateHandle[TaskDetailsDestination.taskIdArg])

//    private val _tasks = MutableStateFlow(emptyList<Task>())
//    val tasks: StateFlow<List<Task>> = _tasks

    val selectedTask: Flow<Task> =
        tasksRepository.getTaskStream(id = taskId)
            .catch { emit(Task(-3)) }
            .shareIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 1)


    init {
        Log.i("Initialized View Model", "Initialized the TaskDetailsViewModel!")
    }

    /**
     * Deletes the item from the [ItemsRepository]'s data source.
     */
    suspend fun deleteItem(task: Task) {
        Log.i("TASK", "Deleting $taskId")
        tasksRepository.deleteItem(task)
    }

    companion object {
        private const val TIMEOUT_MILLIS = 10_000L
    }
}