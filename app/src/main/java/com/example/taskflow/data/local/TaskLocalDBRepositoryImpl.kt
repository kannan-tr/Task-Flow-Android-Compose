package com.example.taskflow.data.local

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskLocalDBRepositoryImpl @Inject constructor(
    private val taskDAO: TaskDAO
) {
    val tasks = taskDAO.getAllTasks()

    suspend fun addTask(task: TaskEntity) {
        taskDAO.addTask(task)
    }

    suspend fun updateTask(task: TaskEntity) {
        taskDAO.updateTask(task)
    }

    suspend fun deleteTask(taskId: Int) {
        taskDAO.deleteTask(taskId)
    }

    fun searchTasks(query: String): Flow<List<TaskEntity>> {
        return taskDAO.searchTasks(query)
    }
}