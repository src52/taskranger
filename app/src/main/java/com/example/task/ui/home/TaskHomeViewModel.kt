package com.example.task.ui.home

import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.task.data.Project
import com.example.task.data.Task
import com.example.task.data.TasksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel to retrieve all items in the Room database.
 */
class TaskHomeViewModel(
    savedStateHandle: SavedStateHandle,
    val tasksRepository: TasksRepository
) : ViewModel() {

    val selectedProjectId = mutableIntStateOf(0)

//    val selectedProject: Flow<Project> =
//        tasksRepository.getProjectStream(selectedProjectId.intValue)
//            .catch { emit(Project(-2)) }
//            .shareIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 1)

    var newTaskUiState by mutableStateOf(NewTaskUiState())
        private set

    var hasChanged by mutableStateOf(false)

    /**
     * Holds home ui state. The list of items are retrieved from [TasksRepository] and mapped to
     * [HomeUiState]
     */
    private val _taskHomeUiState = MutableStateFlow(TaskHomeUiState())

    val taskHomeUiState: StateFlow<TaskHomeUiState> = _taskHomeUiState

    private val _filteredTasks = MutableStateFlow(listOf<Task>())

    val filteredTasks: StateFlow<List<Task>> = _filteredTasks
//        tasksRepository.getAllItemsStream().map { TaskHomeUiState(taskList = it) }
//            .stateIn(
//                scope = viewModelScope,
//                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
//                initialValue = TaskHomeUiState()
//            )

    private val _projectsUiState = MutableStateFlow(ProjectsUiState())

    val projectsUiState: StateFlow<ProjectsUiState> = _projectsUiState

    init {
        viewModelScope.launch {
            tasksRepository.getAllItemsStream().map { TaskHomeUiState(taskList = it) }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                    initialValue = TaskHomeUiState()
                ).collect { state ->
                    _taskHomeUiState.value = state
                    _filteredTasks.value = filterTasks(projectId = selectedProjectId.intValue)
                }
        }

        viewModelScope.launch {
            tasksRepository.getAllProjectsStream().map { projects ->
                val newList = projects.toMutableList()
                val star = Character.toChars(0x2605)
                newList.add(Project(0, 0, star.toString()))
                newList.add(Project(Short.MAX_VALUE.toInt(), Long.MAX_VALUE, "+  New List"))
                newList.sortBy { it.projectId }
                val map = newList.withIndex().associateBy ({ it.index }, {it.value})
                return@map ProjectsUiState(map)
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = ProjectsUiState()
            ).collect { project ->
                _projectsUiState.value = project
            }
        }
    }

    private fun filterTasks(projectId: Int): List<Task> {
        return when (projectId) {
            0 -> taskHomeUiState.value.taskList.filter { it.isFavorited }
            else -> taskHomeUiState.value.taskList.filter { it.projectId == projectId }
        }
    }

    fun filterTaskList(projectId: Int) {
        _taskHomeUiState.value = TaskHomeUiState(taskList = taskHomeUiState.value.taskList)
        _filteredTasks.value = _taskHomeUiState.value.taskList.filter { it.projectId == projectId }
        // { it.projectId == projectId }
    }

    fun filterByFavorites() {
//        setActiveTab(0)
        Log.i("Filters:", "${taskHomeUiState.value.taskList.size}")
        _taskHomeUiState.value = TaskHomeUiState(taskList = taskHomeUiState.value.taskList)
        _filteredTasks.value = _taskHomeUiState.value.taskList.filter { it.isFavorited }
    }

    fun filterByTabId(tabId: Int) {
        if (tabId == (projectsUiState.value.projectsList.size - 1)) {
            Log.i("Clicked", "You clicked new task!")
            return
        }
        setActiveTab(tabId)
        if (tabId == 0) {
            Log.i("Filtering by favorites", "Filtering!")
            filterByFavorites()
        } else {
            filterTaskList(tabId)
        }
    }

    val sheetUiState: MutableState<TaskSheetUiState> = mutableStateOf(TaskSheetUiState())

    fun updateUiState(taskDetails: TaskDetails) {
        hasChanged = true
        newTaskUiState = newTaskUiState.copy(
            taskDetails = taskDetails,
            isEntryValid = validateInput(taskDetails)
        )
    }

    fun updateTitle(title: String) {
        hasChanged = true
        newTaskUiState.taskDetails.taskTitle = title
    }

    fun updateProjectId(newId: Int) {
        newTaskUiState.taskDetails.projectId = newId
    }

//    fun setName(name: String) {
//        _name.value = name
//    }

    fun clearTaskUiState() {
        hasChanged = false
        Log.i("Clearing", "Clearing task ui state.")
        newTaskUiState = NewTaskUiState()
    }

    fun setActiveTab(tabId: Int) {
        selectedProjectId.intValue = tabId
        updateProjectId(tabId)
    }

    fun toggleFavorite() {
        var oldTaskDetails = newTaskUiState.taskDetails
        Log.i("is fave before?", "${oldTaskDetails.isFavorited}")
        oldTaskDetails = oldTaskDetails.copy(isFavorited = !oldTaskDetails.isFavorited)
        Log.i("is fave now?", "${oldTaskDetails.isFavorited}")
        newTaskUiState = newTaskUiState.copy(taskDetails = oldTaskDetails)
        Log.i("finally: fave now?", "${newTaskUiState.taskDetails.isFavorited}")
//        newTaskUiState = NewTaskUiState(isDetailsVisible = newTaskUiState.isDetailsVisible,
//            taskDetails = newTaskUiState.taskDetails.copy(isFavorited = !newTaskUiState.taskDetails.isFavorited),
//            isEntryValid = true)
    }

    fun toggleDetails() {
        Log.i("Toggling details", "supposedly")
        newTaskUiState = newTaskUiState.copy(isDetailsVisible = !newTaskUiState.isDetailsVisible)
    }

    /**
     * Inserts an [Item] in the Room database
     */
    suspend fun saveItem() {
        Log.i("Saving", "Saving task ${newTaskUiState.taskDetails.toTask()}")
        if (validateInput()) {
            tasksRepository.insertItem(newTaskUiState.taskDetails.toTask())
        }
    }

    private fun validateInput(uiState: TaskDetails = newTaskUiState.taskDetails): Boolean {
        return with(uiState) {
            taskTitle.isNotBlank()
        }
    }

    suspend fun deleteProject() {
        val projectToDelete = projectsUiState.value.projectsList[selectedProjectId.intValue] ?: return
        Log.i("proj", "$projectToDelete")
        if(projectToDelete.isDefault
            || projectToDelete.projectId == 0
            || projectToDelete.projectId == Short.MAX_VALUE.toInt()) {
            Log.i("Silly!", "You can't delete those!")
            return
        }
        tasksRepository.deleteProject(projectToDelete.projectId)
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}

/**
 * Ui State for HomeScreen
 */
data class TaskHomeUiState(val taskList: List<Task> = listOf())

data class ProjectsUiState(val projectsList: Map<Int, Project> = mapOf(pair = Pair(1, Project(0, 1, "Star"))))

data class TaskSheetUiState(
    val isBottomSheetVisible: Boolean = false,
    val showDismissDialog: Boolean = false
)

data class NewTaskUiState(
    val isDetailsVisible: Boolean = false,
    val taskDetails: TaskDetails = TaskDetails(),
    val isEntryValid: Boolean = false
)

data class TaskDetails(
    val taskId: Int = 0,
    var projectId: Int = 1,
    var taskTitle: String = "",
    val taskDetails: String = "",
    val taskPriority: String = "",
    val isFavorited: Boolean = false
)

fun TaskDetails.toTask(): Task = Task(
    taskId = taskId,
    projectId = projectId,
    taskTitle = taskTitle,
    taskDetails = taskDetails,
    taskPriority = taskPriority,
    isFavorited = isFavorited
)
