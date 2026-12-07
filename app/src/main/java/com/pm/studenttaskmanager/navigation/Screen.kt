package com.pm.studenttaskmanager.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector? = null
) {
    object Login : Screen("login", "Login")
    object SignUp : Screen("signup", "Sign Up")

    object Home : Screen("home", "Home", Icons.Default.Home)
    object Tasks : Screen("tasks", "Tasks", Icons.Default.Checklist)
    object AddTask : Screen("add_task", "Add Task", Icons.Default.AddCircle)
    object Calendar : Screen("calendar", "Calendar", Icons.Default.CalendarMonth)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)

    object TaskDetails : Screen("task_details/{taskId}", "Task Details") {
        fun createRoute(taskId: Int) = "task_details/$taskId"
    }

    object EditTask : Screen("edit_task/{taskId}", "Edit Task") {
        fun createRoute(taskId: Int) = "edit_task/$taskId"
    }

    companion object {
        val bottomNavItems = listOf(Home, Tasks, AddTask, Calendar, Profile)
    }
}
