package com.example.task.ui.task

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.task.MainTopAppBar
import com.example.task.R
import com.example.task.ui.AppViewModelProvider
import com.example.task.ui.home.TaskEntryBody
import com.example.task.ui.navigation.NavigationDestination
import com.example.task.ui.theme.JetpackTheme
import kotlinx.coroutines.launch

object TaskEditDestination : NavigationDestination {
    override val route = "task_edit"
    override val titleRes = R.string.edit_item_title
    const val taskIdArg = "taskId"
    val routeWithArgs = "$route/{$taskIdArg}"
}

//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun TaskEditScreen(
//    navigateBack: () -> Unit,
//    onNavigateUp: () -> Unit,
//    modifier: Modifier = Modifier,
//    viewModel: TaskEditViewModel = viewModel(factory = AppViewModelProvider.Factory)
//) {
//    val coroutineScope = rememberCoroutineScope()
//    Scaffold(
//        topBar = {
//            MainTopAppBar(
//                title = stringResource(TaskEditDestination.titleRes),
//                canNavigateBack = true,
//                navigateUp = onNavigateUp
//            )
//        },
//        modifier = modifier
//    ) { innerPadding ->
//        TaskEntryBody(
//            taskUiState = viewModel.taskUiState,
//            onTaskValueChange = viewModel::updateUiState,
//            onFavoriteClick = {
//                coroutineScope.launch {
//                    viewModel.toggleFavorite()
//                }
//            },
//            onFavoriteClick = {
//                coroutineScope.launch {
//                    viewModel.toggleFavorite()
//                }
//            },
//            onSaveClick = {
//                // Note: If the user rotates the screen very fast, the operation may get cancelled
//                // and the task may not be updated in the Database. This is because when config
//                // change occurs, the Activity will be recreated and the rememberCoroutineScope will
//                // be cancelled - since the scope is bound to composition.
//                coroutineScope.launch {
//                    viewModel.updateTask()
//                    navigateBack()
//                }
//            },
//            modifier = Modifier.padding(innerPadding)
//        )
//    }
//}
//
//@RequiresApi(Build.VERSION_CODES.S)
//@Preview(showBackground = true)
//@Composable
//fun TaskEditScreenPreview() {
//    JetpackTheme {
//        TaskEditScreen(navigateBack = { /*Do nothing*/ }, onNavigateUp = { /*Do nothing*/ })
//    }
//}
