package com.pm.studenttaskmanager.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pm.studenttaskmanager.data.local.TaskDatabase
import com.pm.studenttaskmanager.data.repository.AuthRepository
import com.pm.studenttaskmanager.data.repository.TaskRepository
import com.pm.studenttaskmanager.ui.screens.AddTaskScreen
import com.pm.studenttaskmanager.ui.screens.CalendarScreen
import com.pm.studenttaskmanager.ui.screens.EditTaskScreen
import com.pm.studenttaskmanager.ui.screens.HomeScreen
import com.pm.studenttaskmanager.ui.screens.LoginScreen
import com.pm.studenttaskmanager.ui.screens.ProfileScreen
import com.pm.studenttaskmanager.ui.screens.SignUpScreen
import com.pm.studenttaskmanager.ui.screens.TaskDetailsScreen
import com.pm.studenttaskmanager.ui.screens.TasksScreen
import com.pm.studenttaskmanager.viewmodel.AuthViewModel
import com.pm.studenttaskmanager.viewmodel.AuthViewModelFactory
import com.pm.studenttaskmanager.viewmodel.TaskViewModel
import com.pm.studenttaskmanager.viewmodel.TaskViewModelFactory

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current

    // Auth ViewModel Setup
    val authRepository = AuthRepository(context)
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(authRepository))
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

    // Task ViewModel Setup
    val taskRepository = TaskRepository(TaskDatabase.getDatabase(context).taskDao())
    val taskViewModel: TaskViewModel = viewModel(factory = TaskViewModelFactory(taskRepository))
    val taskUiState by taskViewModel.uiState.collectAsStateWithLifecycle()

    // Sync task data stream with logged in user UID
    val currentUserId = authUiState.currentUser?.uid ?: ""
    LaunchedEffect(currentUserId) {
        taskViewModel.setUserId(currentUserId)
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val shouldShowBottomBar = authUiState.currentUser != null && Screen.bottomNavItems.any { it.route == currentRoute }

    // Display user messages / toasts
    taskUiState.userMessage?.let { message ->
        LaunchedEffect(message) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            taskViewModel.clearUserMessage()
        }
    }

    authUiState.authSuccessMessage?.let { message ->
        LaunchedEffect(message) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            authViewModel.clearMessages()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (shouldShowBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Screen.bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = {
                                screen.icon?.let {
                                    Icon(
                                        imageVector = it,
                                        contentDescription = screen.title
                                    )
                                }
                            },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        val startDestination = if (authUiState.currentUser != null) Screen.Home.route else Screen.Login.route

        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Authentication Screens
            composable(Screen.Login.route) {
                LoginScreen(
                    uiState = authUiState,
                    onSignInClick = { email, password ->
                        authViewModel.signInWithEmail(email, password) {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        }
                    },
                    onGuestSignInClick = {
                        authViewModel.signInAnonymously {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        }
                    },
                    onNavigateToSignUp = {
                        navController.navigate(Screen.SignUp.route)
                    }
                )
            }

            composable(Screen.SignUp.route) {
                SignUpScreen(
                    uiState = authUiState,
                    onSignUpClick = { email, password, name ->
                        authViewModel.signUpWithEmail(email, password, name) {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.SignUp.route) { inclusive = true }
                            }
                        }
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            // Main App Screens
            composable(Screen.Home.route) {
                HomeScreen(
                    tasks = taskUiState.tasks,
                    onNavigateToTaskDetails = { taskId ->
                        navController.navigate(Screen.TaskDetails.createRoute(taskId))
                    },
                    onNavigateToAddTask = {
                        navController.navigate(Screen.AddTask.route)
                    }
                )
            }

            composable(Screen.Tasks.route) {
                TasksScreen(
                    uiState = taskUiState,
                    onSearchQueryChange = taskViewModel::onSearchQueryChange,
                    onTabSelected = taskViewModel::onTabSelected,
                    onCategorySelected = taskViewModel::onCategorySelected,
                    onToggleCompletion = { taskId, current ->
                        taskViewModel.toggleTaskCompletion(taskId, current)
                    },
                    onNavigateToTaskDetails = { taskId ->
                        navController.navigate(Screen.TaskDetails.createRoute(taskId))
                    },
                    onNavigateToAddTask = {
                        navController.navigate(Screen.AddTask.route)
                    }
                )
            }

            composable(Screen.AddTask.route) {
                AddTaskScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onSaveTask = { newTask ->
                        taskViewModel.addTask(newTask)
                    }
                )
            }

            composable(Screen.Calendar.route) {
                CalendarScreen(
                    tasks = taskUiState.tasks,
                    onNavigateToTaskDetails = { taskId ->
                        navController.navigate(Screen.TaskDetails.createRoute(taskId))
                    }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    user = authUiState.currentUser,
                    tasks = taskUiState.tasks,
                    onSignOutClick = {
                        authViewModel.signOut()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Screen.TaskDetails.route,
                arguments = listOf(navArgument("taskId") { type = NavType.IntType })
            ) { backStackEntry ->
                val taskId = backStackEntry.arguments?.getInt("taskId") ?: 0
                val task = taskUiState.tasks.find { it.id == taskId }

                TaskDetailsScreen(
                    task = task,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEditTask = { id ->
                        navController.navigate(Screen.EditTask.createRoute(id))
                    },
                    onToggleCompletion = { id, current ->
                        taskViewModel.toggleTaskCompletion(id, current)
                    },
                    onDeleteTask = { id ->
                        taskViewModel.deleteTaskById(id)
                    }
                )
            }

            composable(
                route = Screen.EditTask.route,
                arguments = listOf(navArgument("taskId") { type = NavType.IntType })
            ) { backStackEntry ->
                val taskId = backStackEntry.arguments?.getInt("taskId") ?: 0
                val task = taskUiState.tasks.find { it.id == taskId }

                EditTaskScreen(
                    task = task,
                    onNavigateBack = { navController.popBackStack() },
                    onUpdateTask = { updated ->
                        taskViewModel.updateTask(updated)
                    }
                )
            }
        }
    }
}
