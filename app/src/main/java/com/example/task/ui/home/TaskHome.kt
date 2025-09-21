package com.example.task.ui.home

import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.OnBackPressedDispatcherOwner
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.AbsoluteCutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role.Companion.Button
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.task.R
import com.example.task.data.Project
import com.example.task.data.Task
import com.example.task.ui.AppViewModelProvider
import com.example.task.ui.navigation.NavigationDestination
import com.example.task.ui.task.DeleteConfirmationDialog
import com.example.task.ui.task.NewProjectViewModel
import kotlinx.coroutines.launch

object TaskHomeDestination : NavigationDestination {
    override val route = "home"
    override val titleRes = R.string.app_name
    const val idArg = "newProjectName"
    val routeWithArgs = "$route/{$idArg}"
}

val localBackPressedDispatcher = staticCompositionLocalOf<OnBackPressedDispatcherOwner?> { null }

@Composable
fun OnBackButtonPress(onBackPressed: () -> kotlin.Unit) {
    CompositionLocalProvider(localBackPressedDispatcher provides LocalLifecycleOwner.current as ComponentActivity) {
        Handler (onBackPressed)
    }
}

@Composable
fun Handler(onBackPressed: () -> Unit) {
    val dispatcher = (localBackPressedDispatcher.current ?: return).onBackPressedDispatcher

    DisposableEffect(dispatcher) {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                onBackPressed()
            }
        }
        dispatcher.addCallback(callback)

        onDispose() {
            callback.remove()
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectOptions(
    projectsSheetState: SheetState,
    dismissSheet: () -> Unit,
    deleteProject: () -> Unit
) {
    val context = LocalContext.current
    val bodyLarge = MaterialTheme.typography.bodyLarge
    val modifier = Modifier
        .padding(horizontal = 8.dp, vertical = 0.dp)
    ModalBottomSheet(
        onDismissRequest = dismissSheet,
        sheetState = projectsSheetState,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.padding(0.dp)
    ) {
        Spacer(modifier = Modifier.padding(vertical = 8.dp))

        //.padding(4.dp) on Text element
        TextButton(shape = RectangleShape, modifier = Modifier.padding(horizontal = 4.dp),
            onClick = {},
        ) {
            Text("Rename list", modifier =
            Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 4.dp),
                textAlign = TextAlign.Start,
                fontSize = bodyLarge.fontSize,
                fontWeight = bodyLarge.fontWeight,
                fontStyle = bodyLarge.fontStyle)
        }

        TextButton(shape = RectangleShape, modifier = Modifier.padding(horizontal = 4.dp),
            onClick = deleteProject) {
            Text(
                "Delete list", fontSize = bodyLarge.fontSize,
                modifier =
                Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 4.dp),
                fontWeight = bodyLarge.fontWeight,
                fontStyle = bodyLarge.fontStyle
            )
        }
        TextButton(shape = RectangleShape, modifier = Modifier.padding(horizontal = 4.dp), enabled = false, onClick = {
            Toast.makeText(context, "Click!", Toast.LENGTH_SHORT).show()
        }) {
            Text(
                "Delete all completed tasks", fontSize = bodyLarge.fontSize,
                modifier =
                Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 4.dp),
                fontWeight = bodyLarge.fontWeight,
                fontStyle = bodyLarge.fontStyle,
            )
        }
        Spacer(modifier = Modifier.padding(vertical = 8.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun TaskHomeScreen(
    state: LazyListState = rememberLazyListState(),
    navigateBack: () -> Unit,
    navigateToNewList: () -> Unit,
    navigateToTaskDetails: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TaskHomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    //val navController = rememberNavController()
    val topAppBarScrollBehavior = TopAppBarDefaults
        .enterAlwaysScrollBehavior(rememberTopAppBarState())
    val coroutineScope = rememberCoroutineScope()

    var savingTask by remember { mutableStateOf(false) }
    val projectsUiState by viewModel.projectsUiState.collectAsState()

    val sortedFilteredTasks = viewModel.filteredTasks.collectAsState()
    var showConfirmChanges by remember { mutableStateOf(false) }
    var showDeleteListConfirmation by remember { mutableStateOf(false) }

    var showBottomSheet by remember { mutableStateOf(false) }
    var showProjectSheetState by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

//    val pagerState = rememberPagerState(pageCount = {
//        projectsUiState.projectsList.size
//    }, initialPage = 0)

    val projectOptionsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = false,
        confirmValueChange = {
            if (it == SheetValue.Hidden) {
                if (!savingTask) {
                    showConfirmChanges = true
                }
                false
            } else {
                true
            }
        }
    )

    Scaffold(modifier = Modifier
        .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
        .fillMaxSize(),
        floatingActionButtonPosition = FabPosition.End,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    scrollBehavior = topAppBarScrollBehavior,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = MaterialTheme.colorScheme.surface,
                    ), title = {
                        Text(
                            "Tasks",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        IconButton(onClick = {}) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Localized description"
                            )
                        }
                    }
                )
                ScrollingTextTabs(
                    selectedProjectId = viewModel.selectedProjectId.intValue,
                    filterByTabId = { tabId ->
                        viewModel.filterByTabId(tabId)
                    },
                    navigateToNewList = navigateToNewList,
                    projects = projectsUiState.projectsList
                )
            }
        },
        bottomBar = {
            BottomAppBarWithFAB(enableProjectOptionsSheet = { showProjectSheetState = true }) {
                coroutineScope.launch {
                    sheetState.show()
                }.invokeOnCompletion {
                    showBottomSheet = true
                }
            }
        },
        content = { innerPadding ->

            ScaffoldContent(
                modifier = Modifier.padding(innerPadding),
                content = {

                    if (sortedFilteredTasks.value.isNotEmpty()) {
                        LazyColumn(
                            modifier = modifier.fillMaxSize(),
                            state = state,
                            userScrollEnabled = true,
                            content = {
                                stickyHeader {

                                }
                                items(
                                    items = sortedFilteredTasks.value,
                                    key = { it.taskId }) { task ->
                                    TaskListItem(task = task,
                                        modifier = Modifier
                                            .padding(dimensionResource(id = R.dimen.padding_small))
                                            .fillMaxWidth()
                                            .fillMaxHeight()
                                            .clickable {
                                                navigateToTaskDetails(task.taskId)
                                            }
                                    )
                                }
                            }
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                modifier = Modifier.padding(12.dp), text = "No tasks yet",
                                fontSize = MaterialTheme.typography.titleLarge.fontSize,
                            )
                            Text(text = "Add your to-dos to keep track of them")
                        }
                    }
                }
            )
            if (showBottomSheet) {
                ModalBottomSheet(
                    onDismissRequest = {
                        Log.i("Dismiss?", "Ok.")
//                        viewModel.setShowDismissDialog(false)
//                        viewModel.setBottomSheetVisible(false)
                    },
                    sheetState = sheetState,
                    dragHandle = null,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    //scrimColor = Color.Black.copy(alpha = .5f),
                ) {
                    TaskEntryBody(
                        newTaskUiState = viewModel.newTaskUiState,
                        onTaskValueChange = {
                            viewModel.updateUiState(it)
                        },
                        onDetailsClick = {
                            coroutineScope.launch {
                                Log.i("Details are toggling now!", "yes!")
                                viewModel.toggleDetails()
                            }
                        },
                        onFavoriteClick = {
                            viewModel.toggleFavorite()
                        },
                        onSaveClick = {
                            // Note: If the user rotates the screen very fast, the operation may get cancelled
                            // and the task may not be saved in the Database. This is because when config
                            // change occurs, the Activity will be recreated and the rememberCoroutineScope will
                            // be cancelled - since the scope is bound to composition.
                            savingTask = true
                            coroutineScope.launch {
                                viewModel.saveItem()
                                //viewModel.filterByTabId(viewModel.selectedProjectId.intValue)
                                sheetState.hide()
                            }.invokeOnCompletion {
                                showBottomSheet = false
                                savingTask = false
                                viewModel.clearTaskUiState()
//                            navController.popBackStack()
                            }
                        },
                        modifier = Modifier
                            .padding(0.dp)
                            .verticalScroll(rememberScrollState())
                            .fillMaxWidth()
                    )
                }
            }

            if(showDeleteListConfirmation) {
                DeleteConfirmationDialog("Delete this list?",
                    "All tasks in this list will be permanently deleted",
                    "Cancel", "Delete",
                    onDeleteConfirm = {
                        showDeleteListConfirmation = false
                        coroutineScope.launch {
                            viewModel.deleteProject()
                        }.invokeOnCompletion {
                            coroutineScope.launch {
                                navigateBack()
                                snackbarHostState.showSnackbar("List deleted")
                            }
                        }
                    },
                    onDeleteCancel = {
                        showDeleteListConfirmation = false
                    })
            }
            if (showProjectSheetState) {
                ProjectOptions(projectsSheetState = projectOptionsSheetState,
                    deleteProject = {
                        val projectHasTasks = (sortedFilteredTasks.value.isNotEmpty())
                        if(projectHasTasks) {
                            showDeleteListConfirmation = true
                        } else {
                            coroutineScope.launch {
                                viewModel.deleteProject()
                            }.invokeOnCompletion {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("List deleted")
                                }
                            }
                        }
                    },
                    dismissSheet = {
                        Log.i("Goodbye sheet!", "goodbye!!")
                        coroutineScope.launch {
                            projectOptionsSheetState.hide()
                        }.invokeOnCompletion {
                            showProjectSheetState = false
                        }
                    })
            }

            if (showConfirmChanges) {
                AlertDialog(
                    onDismissRequest = { },
                    title = { Text("Discard") },
                    text = { Text("Are you sure you want to discard this note? $showConfirmChanges") },
                    confirmButton = {

                        TextButton(onClick = {
                            // Close the ModalBottomSheet
                            coroutineScope.launch {
                                viewModel.clearTaskUiState()
                                sheetState.hide()
                            }.invokeOnCompletion {
                                showBottomSheet = false
                                showConfirmChanges = false
                            }
                            // Close the confirm changes AlertDialog
                        }) {
                            Text("Confirm")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showConfirmChanges = false
                        }) {
                            Text("Dismiss")
                        }
                    },
                    properties = DialogProperties(
                        dismissOnBackPress = false,
                        dismissOnClickOutside = false
                    )
                )
            }
        }
    )
}

@Composable
private fun TaskBody(
    taskList: List<Task>, onItemClick: (Int) -> Unit, modifier: Modifier = Modifier
) {
//    Column(
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center,
////        modifier = modifier
//    ) {
    if (taskList.isEmpty()) {
        Text(
            text = stringResource(R.string.no_item_description),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleLarge
        )
    } else {
        val nestedScrollInterop = rememberNestedScrollInteropConnection()
        LazyColumn(
            modifier = modifier
//            .verticalScroll(rememberScrollState())
//            modifier = modifier.fillMaxSize()
        ) {

            items(items = taskList, key = { it.taskId }) { task ->
                TaskListItem(task = task,
                    modifier = Modifier
                        .padding(dimensionResource(id = R.dimen.padding_small))
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .clickable {
                            onItemClick(task.taskId)
                        }
                )
            }
        }

    }
//    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomAppBarWithFAB(
    enableProjectOptionsSheet: () -> Unit,
    onActivate: () -> Unit
) {
    BottomAppBar(
        actions = {
            IconButton(onClick = { /* doSomething() */ }) {
                Icon(
                    Icons.AutoMirrored.Filled.List, contentDescription = "Localized description"
                )
            }
            IconButton(onClick = { /* doSomething() */ }) {
                Icon(
                    painter = painterResource(R.drawable.baseline_swap_vert_24),
                    contentDescription = "Localized description",
                )
            }
            IconButton(onClick = enableProjectOptionsSheet) {
                Icon(
                    painter = painterResource(R.drawable.baseline_more_horiz_24),
                    contentDescription = "Localized description",
                )
            }
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = onActivate,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation()
            ) {
                Icon(Icons.Filled.Add, "Localized description")
            }
        }
    )
}

@Composable
fun FavoriteButton(
    isChecked: Boolean,
    onClick: () -> Unit
) {
    IconToggleButton(
        checked = isChecked,
        onCheckedChange = { onClick() }
    ) {

        Icon(
            painter = if (isChecked) {
                painterResource(id = R.drawable.baseline_star_24)
            } else {
                painterResource(R.drawable.baseline_star_border_24)
            },
            contentDescription = null
        )
    }
}

@Composable
fun TaskEntryBody(
    newTaskUiState: NewTaskUiState,
    onTaskValueChange: (TaskDetails) -> Unit,
    onSaveClick: () -> Unit,
    onDetailsClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column {
        TaskInputForm(
            taskDetails = newTaskUiState,
            onValueChange = onTaskValueChange,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 0.dp)
        ) {
            IconButton(onClick = onDetailsClick) {
                Icon(
                    painter = painterResource(R.drawable.baseline_notes_24),
                    contentDescription = "Details button"
                )
            }
            IconButton(onClick = { /* doSomething() */ }) {
                Icon(
                    painter = painterResource(R.drawable.baseline_access_time_24),
                    contentDescription = "Localized description",
                )
            }
            FavoriteButton(
                isChecked = newTaskUiState.taskDetails.isFavorited,
                onClick = onFavoriteClick,
            )
            Spacer(
                modifier = Modifier
                    .height(1.dp)
                    .weight(1f)
            )
            TextButton(
                onClick = onSaveClick,
                enabled = newTaskUiState.isEntryValid,
            ) {
                Text("Save")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskInputForm(
    taskDetails: NewTaskUiState,
    modifier: Modifier = Modifier,
    onValueChange: (TaskDetails) -> Unit = {},
    enabled: Boolean = true
) {
    val focusRequester = remember { FocusRequester() }
    Column(modifier = modifier) {
        TextField(
            value = taskDetails.taskDetails.taskTitle,
            maxLines = 1,
            onValueChange = { onValueChange(taskDetails.taskDetails.copy(taskTitle = it)) },
            placeholder = {
                Text(
                    text = "New Task",
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .padding(horizontal = 6.dp, vertical = 0.dp),
            enabled = enabled,
            singleLine = true
        )
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }

        if (taskDetails.isDetailsVisible) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 0.dp)
            )
            TextField(
                value = taskDetails.taskDetails.taskDetails,
                maxLines = 1,
                onValueChange = { onValueChange(taskDetails.taskDetails.copy(taskDetails = it)) },
                placeholder = {
                    Text(
                        text = "Details",
                    )
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .padding(horizontal = 6.dp, vertical = 0.dp),
                enabled = enabled,
                singleLine = true
            )
        }
    }
}

@Composable
fun ScaffoldContent(
    content: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        content = content
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun ScrollingTextTabs(
    selectedProjectId: Int,
    filterByTabId: (Int) -> Unit,
    navigateToNewList: () -> Unit,
    projects: Map<Int, Project>
) {
    var state by remember { mutableIntStateOf(selectedProjectId) }
    val sortedProjects = projects.values.withIndex().sortedBy { it.index }
    Column {
        PrimaryScrollableTabRow(selectedTabIndex = state, indicator = @Composable { tabPositions ->
            if (state < tabPositions.size) {
                val width by animateDpAsState(
                    targetValue = tabPositions[state].contentWidth, label = ""
                )
                TabRowDefaults.PrimaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[state]), width = width
                )
            }
        }) {
            sortedProjects.forEach { project ->
                Tab(selected = state == (project.index),
                    onClick = {
                        state = project.index
                        when (project.index) {
                            (sortedProjects.size - 1) -> navigateToNewList()
                            else -> filterByTabId(project.index)
                        }
                    },
                    text = {
                        if (project.value.projectId == 0) {
                            Icon(Icons.Filled.Star, contentDescription = null)
                        } else {
                            Text(project.value.projectName)
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewListPage(
    createNewProject: (String) -> Unit,
    navigateBack: () -> Unit,
    navigateToHome: () -> Unit,
    newProjectViewModel: NewProjectViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    var listName by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()
    Column {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
                scrolledContainerColor = MaterialTheme.colorScheme.surface,
            ), title = {
                Text(
                    "Create new list",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            navigationIcon = {
                IconButton(onClick = {
                    navigateBack()
                }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            actions = {
                TextButton(onClick = {
                    coroutineScope.launch {
                        newProjectViewModel.createProject(listName)
                        navigateBack()
//                        navigateToHome()
                    }
                }) {
                    Text(
                        "Done",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

            }
        )
        OutlinedTextField(modifier = Modifier
            .padding(12.dp)
            .fillMaxWidth(),
            value = listName,
            onValueChange = { listName = it },
            label = { Text("New List") }
        )

    }
}

@Composable
fun TaskListItem(task: Task, modifier: Modifier) {
    Column(
        modifier = modifier
    ) {
        ListItem(headlineContent = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Text(
                    text = task.taskId.toString(),
                    modifier = Modifier.align(Alignment.CenterVertically),
                    fontWeight = FontWeight.Light
                )
                Text(
                    text = task.taskTitle, fontWeight = FontWeight.Bold
                )
            }
        }, supportingContent = {
            SupportingContent()
        }, trailingContent = {
//                Row(
//                    horizontalArrangement = Arrangement.spacedBy(8.dp),
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Icon(
//                        Icons.Filled.Notifications, "Priority",
//                        modifier = Modifier.size(MaterialTheme.typography.labelLarge.fontSize.value.dp)
//                            .align(Alignment.CenterVertically)
//                    )
//                    Text("H", fontSize = MaterialTheme.typography.labelLarge.fontSize)
//                }
        })
        HorizontalDivider(
            modifier = Modifier.padding(4.dp),
            thickness = 1.dp
        )
    }
}


@Composable
fun ListItemDate() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            Icons.Filled.DateRange,
            "Date range",
            modifier = Modifier
                .size(MaterialTheme.typography.labelLarge.fontSize.value.dp)
                .align(Alignment.CenterVertically)
        )
        Text("Feb 28, 2024 at 12:00 PM")
    }
}

@Composable
fun ListItemProject() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.AutoMirrored.Filled.List,
            "Project",
            modifier = Modifier
                .size(MaterialTheme.typography.labelLarge.fontSize.value.dp)
                .align(Alignment.CenterVertically)
        )
        Text("Wedding")
    }
}

@Composable
fun ListItemTags() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Filled.Edit,
            "Tags",
            modifier = Modifier
                .size(MaterialTheme.typography.labelLarge.fontSize.value.dp)
                .align(Alignment.CenterVertically)
        )
        Text("Email")
    }
}

@Composable
fun SupportingContent() {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.Start
    ) {
        ListItemDate()
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ListItemProject()
            ListItemTags()
        }
    }
}