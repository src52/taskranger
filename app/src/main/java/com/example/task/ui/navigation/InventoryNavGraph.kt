package com.example.task.ui.navigation

import android.util.Log
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.task.ui.home.NewListPage
import com.example.task.ui.home.TaskHomeDestination
import com.example.task.ui.home.TaskHomeScreen
import com.example.task.ui.task.TaskDetailsDestination
import com.example.task.ui.task.TaskDetailsScreen
import com.example.task.ui.task.TaskEditDestination


/**
 * Provides Navigation graph for the application.
 */
@Composable
fun TasksNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        enterTransition = { fadeIn(tween(300)) },
        exitTransition = { fadeOut(tween(300)) },
        popEnterTransition = { fadeIn(tween(300)) },
        popExitTransition = { fadeOut(tween(300)) },

        navController = navController,
        startDestination = TaskHomeDestination.route,
        modifier = modifier,

        ) {
        composable(route = "NewList",
            arguments = listOf(navArgument(TaskHomeDestination.idArg) {
                type = NavType.StringType
                defaultValue = "DefaultProject"
            })) {
            NewListPage(createNewProject = { newProjectName ->
                navController.navigate("${TaskHomeDestination.route}/${newProjectName}") {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    // Restore state when reselecting a previously selected item
                    restoreState = true
                }
            },
                navigateToHome = {
                navController.navigateUp()
            }, navigateBack = {
                navController.navigateUp()
            })
        }
        composable(
            route = TaskHomeDestination.routeWithArgs,
            arguments = listOf(navArgument(TaskHomeDestination.idArg) {
                type = NavType.StringType
                defaultValue = "DefaultProject"
            })
        ) {
            TaskHomeScreen(
                navigateBack = {
                    navController.popBackStack()
                },
                navigateToNewList = {
                    navController.navigate("NewList")
                }, navigateToTaskDetails = { value ->
                    Log.i("Nav to task details!", "Value is: $value")
                    navController.navigate("${TaskHomeDestination.route}/${value}") {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                })
        }
        composable(
            route = TaskHomeDestination.route,
//            arguments = listOf(navArgument("taskId") {  })
            arguments = listOf(navArgument(TaskDetailsDestination.taskIdArg) {
                type = NavType.IntType
            })
        ) {
            TaskHomeScreen(navigateToNewList = {
                navController.navigate("NewList")
            },
                navigateBack = {
                    navController.popBackStack()
                },
                navigateToTaskDetails = { value ->
                    Log.i("Nav to task details!", "Value is: $value")
                    navController.navigate("${TaskDetailsDestination.route}/${value}") {
                        // Pop up to the start destination of the graph to
                        // avoid building up a large stack of destinations
                        // on the back stack as users select items
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        // Avoid multiple copies of the same destination when
                        // reselecting the same item
                        launchSingleTop = true
                        // Restore state when reselecting a previously selected item
                        restoreState = true
                    }
                })

        }

        composable(
            route = TaskDetailsDestination.routeWithArgs,
            arguments = listOf(navArgument(TaskDetailsDestination.taskIdArg) {
                type = NavType.IntType
            })
        ) {
            TaskDetailsScreen(navigateToEditItem = { navController.navigate("${TaskEditDestination.route}/${it}") },
                navigateBack = { navController.navigateUp() })
        }
    }
}
