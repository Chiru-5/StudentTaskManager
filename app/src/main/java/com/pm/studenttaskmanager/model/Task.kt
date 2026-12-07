package com.pm.studenttaskmanager.model

enum class Priority(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High")
}

enum class TaskCategory(val label: String) {
    ASSIGNMENT("Assignment"),
    PROJECT("Project"),
    EXAM("Exam"),
    PERSONAL("Personal")
}

data class Task(
    val id: Int = 0,
    val userId: String = "",
    val title: String,
    val description: String = "",
    val subject: String = "",
    val category: TaskCategory = TaskCategory.ASSIGNMENT,
    val priority: Priority = Priority.MEDIUM,
    val dueDate: Long = System.currentTimeMillis() + 86400000L, // Default tomorrow
    val dueTime: String = "17:00",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
