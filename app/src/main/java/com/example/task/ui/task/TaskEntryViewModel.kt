package com.example.task.ui.item
//
//import android.util.Log
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.setValue
//import androidx.lifecycle.ViewModel
//import com.example.task.data.Task
//import com.example.task.data.TasksRepository
//
///**
// * ViewModel to validate and insert items in the Room database.
// */
//class TaskEntryViewModel(private val tasksRepository: TasksRepository) : ViewModel() {
//
//    /**
//     * Holds current item ui state
//     */
//    var taskUiState by mutableStateOf(TaskUiState())
//        private set
//
//    var dismissalWarningAccepted by mutableStateOf(false)
//
//    var hasChanged by mutableStateOf(false)
//
//    init {
//        Log.i("initialized!", "Initialized the task entry view model!")
//    }
////
////    /**
////     * Updates the [itemUiState] with the value provided in the argument. This method also triggers
////     * a validation for input values.
////     */
////    fun updateUiState(taskDetails: TaskDetails) {
////        hasChanged = true
////        taskUiState =
////            TaskUiState(isDetailsVisible = taskUiState.isDetailsVisible, taskDetails = taskDetails, isEntryValid = validateInput(taskDetails))
////    }
//
////    fun updateTitle(title: String) {
////        taskUiState = taskUiState.taskDetails.copy()
////    }
//
//    fun clearTaskUiState() {
//        hasChanged = false
//        taskUiState = TaskUiState()
//        dismissalWarningAccepted = false
//    }
//
//    fun toggleDismissalWarning() {
//        dismissalWarningAccepted = !dismissalWarningAccepted
//    }
//
//    fun toggleFavorite() {
//        val newTaskDetails = taskUiState.taskDetails.copy(isFavorited = !taskUiState.taskDetails.isFavorited)
//        taskUiState =
//            TaskUiState(taskDetails = newTaskDetails, isEntryValid = validateInput(newTaskDetails))
//    }
//
////    fun toggleDetails() {
////        Log.i("Toggling details", "supposedly")
////        sheetUi
////    }
//
//    /**
//     * Inserts an [Item] in the Room database
//     */
//    suspend fun saveItem() {
//        if (validateInput()) {
//            tasksRepository.insertItem(taskUiState.taskDetails.toTask())
//        }
//    }
//
//    private fun validateInput(uiState: TaskDetails = taskUiState.taskDetails): Boolean {
//        return with(uiState) {
//            taskTitle.isNotBlank()
//        }
//    }
//}
//
///**
// * Represents Ui State for an Item.
// */
//data class TaskUiState(
//    val taskDetails: TaskDetails = TaskDetails(),
//    val isEntryValid: Boolean = false
//)
//
//data class TaskDetails(
//    val taskId: Int = 0,
//    val projectId: Int = 1,
//    val taskTitle: String = "",
//    val taskDetails: String = "",
//    val taskPriority: String = "",
//    val isFavorited: Boolean = false
//)
//
///**
// * Extension function to convert [ItemUiState] to [Item]. If the value of [ItemDetails.price] is
// * not a valid [Double], then the price will be set to 0.0. Similarly if the value of
// * [ItemUiState] is not a valid [Int], then the quantity will be set to 0
// */
//fun TaskDetails.toTask(): Task = Task(
//    taskId = taskId,
//    taskTitle = taskTitle,
//    taskDetails = taskDetails,
//    taskPriority = taskPriority,
//)
//
///**
// * Extension function to convert [Item] to [ItemUiState]
// */
//fun Task.toTaskUiState(isEntryValid: Boolean = false): TaskUiState = TaskUiState(
//    taskDetails = this.toTaskDetails2(),
//    isEntryValid = isEntryValid
//)
//
///**
// * Extension function to convert [Item] to [ItemDetails]
// */
//fun Task.toTaskDetails2(): TaskDetails = TaskDetails()
