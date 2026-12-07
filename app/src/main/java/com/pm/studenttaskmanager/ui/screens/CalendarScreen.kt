package com.pm.studenttaskmanager.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pm.studenttaskmanager.model.Task
import com.pm.studenttaskmanager.ui.components.EmptyTaskView
import com.pm.studenttaskmanager.ui.components.TaskCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    tasks: List<Task> = emptyList(),
    onNavigateToTaskDetails: (Int) -> Unit = {}
) {
    val pendingTasks = remember(tasks) {
        tasks.filter { !it.isCompleted }.sortedBy { it.dueDate }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calendar & Deadlines", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (pendingTasks.isEmpty()) {
                EmptyTaskView(
                    message = "No upcoming deadlines",
                    subtitle = "All your pending tasks will be listed here chronologically by due date."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(pendingTasks, key = { it.id }) { task ->
                        TaskCard(
                            task = task,
                            onTaskClick = { onNavigateToTaskDetails(task.id) }
                        )
                    }
                }
            }
        }
    }
}
