package com.pm.studenttaskmanager.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.pm.studenttaskmanager.model.Priority
import com.pm.studenttaskmanager.model.Task
import com.pm.studenttaskmanager.model.TaskCategory

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: String = "",
    val title: String,
    val description: String,
    val subject: String,
    val category: String,
    val priority: String,
    val dueDate: Long,
    val dueTime: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): Task {
        return Task(
            id = id,
            userId = userId,
            title = title,
            description = description,
            subject = subject,
            category = try { TaskCategory.valueOf(category) } catch (_: Exception) { TaskCategory.ASSIGNMENT },
            priority = try { Priority.valueOf(priority) } catch (_: Exception) { Priority.MEDIUM },
            dueDate = dueDate,
            dueTime = dueTime,
            isCompleted = isCompleted,
            createdAt = createdAt
        )
    }

    companion object {
        fun fromDomain(task: Task): TaskEntity {
            return TaskEntity(
                id = task.id,
                userId = task.userId,
                title = task.title,
                description = task.description,
                subject = task.subject,
                category = task.category.name,
                priority = task.priority.name,
                dueDate = task.dueDate,
                dueTime = task.dueTime,
                isCompleted = task.isCompleted,
                createdAt = task.createdAt
            )
        }
    }
}
