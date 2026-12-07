package com.pm.studenttaskmanager.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pm.studenttaskmanager.model.TaskCategory
import com.pm.studenttaskmanager.ui.components.EmptyTaskView
import com.pm.studenttaskmanager.ui.components.TaskCard
import com.pm.studenttaskmanager.viewmodel.TaskUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    uiState: TaskUiState = TaskUiState(),
    onSearchQueryChange: (String) -> Unit = {},
    onTabSelected: (Int) -> Unit = {},
    onCategorySelected: (TaskCategory?) -> Unit = {},
    onToggleCompletion: (Int, Boolean) -> Unit = { _, _ -> },
    onNavigateToTaskDetails: (Int) -> Unit = {},
    onNavigateToAddTask: () -> Unit = {}
) {
    val tabs = listOf("All", "Pending", "Completed", "Overdue")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Task Management", fontWeight = FontWeight.Bold) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddTask,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Task")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search Bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search by title or subject...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = if (uiState.searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                } else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true
            )

            // Status Tabs
            PrimaryTabRow(selectedTabIndex = uiState.selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = uiState.selectedTab == index,
                        onClick = { onTabSelected(index) },
                        text = { Text(title, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            // Category Filter Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedCategory == null,
                    onClick = { onCategorySelected(null) },
                    label = { Text("All Categories") }
                )
                TaskCategory.entries.forEach { category ->
                    FilterChip(
                        selected = uiState.selectedCategory == category,
                        onClick = {
                            onCategorySelected(if (uiState.selectedCategory == category) null else category)
                        },
                        label = { Text(category.label) }
                    )
                }
            }

            // Task List or Empty State
            if (uiState.filteredTasks.isEmpty()) {
                EmptyTaskView(
                    message = if (uiState.tasks.isEmpty()) "No tasks yet!" else "No matching tasks",
                    subtitle = if (uiState.tasks.isEmpty()) "Tap the '+' button to add your first student task." else "Try adjusting your search query or category filter.",
                    onAddTaskClick = if (uiState.tasks.isEmpty()) onNavigateToAddTask else null
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.filteredTasks, key = { it.id }) { task ->
                        TaskCard(
                            task = task,
                            onTaskClick = { taskId -> onNavigateToTaskDetails(taskId) },
                            onToggleCompletion = { taskId -> onToggleCompletion(taskId, task.isCompleted) }
                        )
                    }
                }
            }
        }
    }
}
