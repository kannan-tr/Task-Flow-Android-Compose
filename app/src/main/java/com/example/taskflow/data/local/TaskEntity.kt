package com.example.taskflow.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.taskflow.domain.model.Priority
import com.example.taskflow.domain.model.TaskStatus

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val taskId: Int,
    val taskTitle: String,
    val taskDescription: String,
    val taskPriority: Priority,
    val taskStatus: TaskStatus,
    val taskCreatedAt: Long = System.currentTimeMillis(),
    val taskUpdatedAt: Long = System.currentTimeMillis()
)
