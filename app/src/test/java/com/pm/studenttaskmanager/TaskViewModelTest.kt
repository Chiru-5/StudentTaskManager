package com.pm.studenttaskmanager

import com.pm.studenttaskmanager.model.Priority
import com.pm.studenttaskmanager.model.Task
import com.pm.studenttaskmanager.model.TaskCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskViewModelTest {

    @Test
    fun task_creation_default_values_correct() {
        val task = Task(
            id = 1,
            title = "Mobile Application Assignment 1",
            subject = "CS501",
            category = TaskCategory.ASSIGNMENT,
            priority = Priority.HIGH
        )

        assertEquals("Mobile Application Assignment 1", task.title)
        assertEquals("CS501", task.subject)
        assertEquals(TaskCategory.ASSIGNMENT, task.category)
        assertEquals(Priority.HIGH, task.priority)
        assertFalse(task.isCompleted)
    }

    @Test
    fun task_overdue_detection_calculated_properly() {
        val pastDueDate = System.currentTimeMillis() - 86400000L // Yesterday
        val overdueTask = Task(
            id = 2,
            title = "Overdue Assignment",
            subject = "Math",
            dueDate = pastDueDate,
            isCompleted = false
        )

        val isOverdue = !overdueTask.isCompleted && overdueTask.dueDate < System.currentTimeMillis()
        assertTrue(isOverdue)
    }

    @Test
    fun task_completion_status_toggle() {
        val initialTask = Task(
            id = 3,
            title = "Lab Exam Prep",
            subject = "Networks",
            isCompleted = false
        )

        val toggledTask = initialTask.copy(isCompleted = !initialTask.isCompleted)
        assertTrue(toggledTask.isCompleted)
    }

    @Test
    fun progress_percentage_calculation_correct() {
        val tasks = listOf(
            Task(id = 1, title = "T1", subject = "S1", isCompleted = true),
            Task(id = 2, title = "T2", subject = "S2", isCompleted = true),
            Task(id = 3, title = "T3", subject = "S3", isCompleted = false),
            Task(id = 4, title = "T4", subject = "S4", isCompleted = false)
        )

        val completedCount = tasks.count { it.isCompleted }
        val totalCount = tasks.size
        val percentage = completedCount.toFloat() / totalCount.toFloat()

        assertEquals(0.5f, percentage, 0.001f)
    }
}
