package com.example.taskflow.data.repository

import com.example.taskflow.domain.model.Priority
import com.example.taskflow.domain.model.Task
import com.example.taskflow.domain.model.TaskStatus
import com.example.taskflow.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor() : TaskRepository {
    private val tasklist = mutableListOf(
        Task(
            1,
            "1 - Learn Kotlin",
            "Learn Kotlin Fundamentals",
            Priority.HIGH,
            TaskStatus.PENDING
        ),
        Task(
            2,
            "2 - Learn Kotlin Advanced",
            "Learn Advanced Kotlin",
            Priority.HIGH,
            TaskStatus.PENDING
        ),
        Task(
            3,
            "3 - Learn Kotlin Collections",
            "Learn Kotlin Collections - List, Set, Map",
            Priority.MEDIUM,
            TaskStatus.PENDING
        )
    )

    private val tasksList = MutableStateFlow(tasklist.toList())

    override fun getAllTasks(): Flow<List<Task>> = tasksList

    override suspend fun addTask(
        task: Task
    ) {
        val newTask = task.copy(
            taskId = generateTaskId()
        )

        tasksList.update { currentTask ->
            currentTask + newTask
        }
    }

    override suspend fun updateTask(task: Task) {
        tasksList.update { currentTask ->
            currentTask.map { existingTask ->
                if (existingTask.taskId == task.taskId) {
                    task
                } else {
                    existingTask
                }
            }
        }
    }

    override suspend fun deleteTask(taskId: Int) {
        tasksList.update { currentTask ->
            currentTask.filterNot { task ->
                task.taskId == taskId
            }
        }
    }

    private fun generateTaskId(): Int {
        return (tasksList.value.maxOfOrNull { it.taskId } ?: 0) + 1
    }
}