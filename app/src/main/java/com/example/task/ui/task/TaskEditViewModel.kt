package com.example.task.ui.task
//
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.setValue
//import androidx.lifecycle.SavedStateHandle
//import androidx.lifecycle.ViewModel
//import com.example.task.data.TasksRepository
//import com.example.task.ui.item.TaskDetails
//import com.example.task.ui.item.TaskUiState
//import com.example.task.ui.item.toTask
//
///**
// * ViewModel to retrieve and update an item from the [ItemsRepository]'s data source.
// */
//class TaskEditViewModel(
//    savedStateHandle: SavedStateHandle,
//    private val tasksRepository: TasksRepository
//) : ViewModel() {
//
//    /**
//     * Holds current item ui state
//     */
//    var taskUiState by mutableStateOf(TaskUiState())
//
//    private val taskId: Int = checkNotNull(savedStateHandle[TaskEditDestination.taskIdArg])
//
//    init {
//
//    }
//
//
//    /**
//     * Update the item in the [ItemsRepository]'s data source
//     */
//    suspend fun updateTask() {
//        if (validateInput(taskUiState.taskDetails)) {
//            tasksRepository.updateItem(taskUiState.taskDetails.toTask())
//        }
//    }
//
//    /**
//     * Updates the [taskUiState] with the value provided in the argument. This method also triggers
//     * a validation for input values.
//     */
//    fun updateUiState(taskDetails: TaskDetails) {
//        taskUiState = TaskUiState(taskDetails = taskDetails, isEntryValid = validateInput(taskDetails))
//    }
//
//    private fun validateInput(uiState: TaskDetails = taskUiState.taskDetails): Boolean {
//        return with(uiState) {
//            taskTitle.isNotBlank()
//        }
//    }
//}
