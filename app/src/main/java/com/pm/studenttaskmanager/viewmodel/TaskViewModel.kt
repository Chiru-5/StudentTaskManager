package com.pm.studenttaskmanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pm.studenttaskmanager.data.repository.TaskRepository
import com.pm.studenttaskmanager.model.Task
import com.pm.studenttaskmanager.model.TaskCategory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TaskUiState(
    val tasks: List<Task> = emptyList(),
    val filteredTasks: List<Task> = emptyList(),
    val searchQuery: String = "",
    val selectedTab: Int = 0, // 0: All, 1: Pending, 2: Completed, 3: Overdue
    val selectedCategory: TaskCategory? = null,
    val isLoading: Boolean = false,
    val userMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    private val _currentUserId = MutableStateFlow("")
    private val _searchQuery = MutableStateFlow("")
    private val _selectedTab = MutableStateFlow(0)
    private val _selectedCategory = MutableStateFlow<TaskCategory?>(null)
    private val _userMessage = MutableStateFlow<String?>(null)

    // Reactively switch user tasks stream whenever currentUserId changes
    private val _userTasks = _currentUserId.flatMapLatest { userId ->
        if (userId.isNotBlank()) {
            repository.getTasksForUser(userId)
        } else {
            flowOf(emptyList())
        }
    }

    val uiState: StateFlow<TaskUiState> = combine(
        _userTasks,
        _searchQuery,
        _selectedTab,
        _selectedCategory,
        _userMessage
    ) { tasks, query, tab, category, message ->

        val currentTime = System.currentTimeMillis()

        val filtered = tasks.filter { task ->
            // Search query filter
            val matchesQuery = query.isBlank() ||
                    task.title.contains(query, ignoreCase = true) ||
                    task.subject.contains(query, ignoreCase = true)

            // Category filter
            val matchesCategory = category == null || task.category == category

            // Status tab filter
            val isOverdue = !task.isCompleted && task.dueDate < currentTime
            val matchesTab = when (tab) {
                1 -> !task.isCompleted // Pending
                2 -> task.isCompleted  // Completed
                3 -> isOverdue         // Overdue
                else -> true           // All
            }

            matchesQuery && matchesCategory && matchesTab
        }

        TaskUiState(
            tasks = tasks,
            filteredTasks = filtered,
            searchQuery = query,
            selectedTab = tab,
            selectedCategory = category,
            userMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TaskUiState(isLoading = true)
    )

    fun setUserId(userId: String) {
        if (_currentUserId.value != userId) {
            _currentUserId.value = userId
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onTabSelected(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    fun onCategorySelected(category: TaskCategory?) {
        _selectedCategory.value = category
    }

    fun addTask(task: Task) {
        viewModelScope.launch {
            try {
                val scopedTask = task.copy(userId = _currentUserId.value)
                repository.insertTask(scopedTask)
                _userMessage.value = "Task created successfully!"
            } catch (e: Exception) {
                _userMessage.value = "Failed to create task: ${e.localizedMessage}"
            }
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            try {
                val scopedTask = task.copy(userId = _currentUserId.value)
                repository.updateTask(scopedTask)
                _userMessage.value = "Task updated successfully!"
            } catch (e: Exception) {
                _userMessage.value = "Failed to update task: ${e.localizedMessage}"
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            try {
                repository.deleteTask(task)
                _userMessage.value = "Task deleted"
            } catch (e: Exception) {
                _userMessage.value = "Failed to delete task: ${e.localizedMessage}"
            }
        }
    }

    fun deleteTaskById(id: Int) {
        viewModelScope.launch {
            try {
                repository.deleteTaskById(id, _currentUserId.value)
                _userMessage.value = "Task deleted"
            } catch (e: Exception) {
                _userMessage.value = "Failed to delete task: ${e.localizedMessage}"
            }
        }
    }

    fun toggleTaskCompletion(id: Int, currentCompletedState: Boolean) {
        viewModelScope.launch {
            try {
                repository.toggleTaskCompletion(id, _currentUserId.value, !currentCompletedState)
            } catch (e: Exception) {
                _userMessage.value = "Failed to update task status"
            }
        }
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }
}

class TaskViewModelFactory(
    private val repository: TaskRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            return TaskViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
