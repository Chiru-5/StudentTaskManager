package com.pm.studenttaskmanager.data.repository

import com.pm.studenttaskmanager.data.local.TaskDao
import com.pm.studenttaskmanager.data.local.TaskEntity
import com.pm.studenttaskmanager.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepository(private val taskDao: TaskDao) {

    fun getTasksForUser(userId: String): Flow<List<Task>> =
        taskDao.getTasksForUser(userId).map { entities ->
            entities.map { it.toDomain() }
        }

    fun getTaskById(id: Int, userId: String): Flow<Task?> =
        taskDao.getTaskById(id, userId).map { entity ->
            entity?.toDomain()
        }

    suspend fun insertTask(task: Task): Long {
        return taskDao.insertTask(TaskEntity.fromDomain(task))
    }

    suspend fun updateTask(task: Task): Int {
        return taskDao.updateTask(TaskEntity.fromDomain(task))
    }

    suspend fun deleteTask(task: Task): Int {
        return taskDao.deleteTask(TaskEntity.fromDomain(task))
    }

    suspend fun deleteTaskById(id: Int, userId: String): Int {
        return taskDao.deleteTaskById(id, userId)
    }

    suspend fun toggleTaskCompletion(id: Int, userId: String, isCompleted: Boolean): Int {
        return taskDao.updateTaskCompletion(id, userId, isCompleted)
    }
}
