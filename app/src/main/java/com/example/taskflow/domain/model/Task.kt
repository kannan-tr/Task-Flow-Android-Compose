package com.example.taskflow.domain.model

data class Task(
    val taskId: Int,
    val taskTitle: String,
    val taskDescription: String,
    val taskPriority: Priority,
    val taskStatus: TaskStatus
)