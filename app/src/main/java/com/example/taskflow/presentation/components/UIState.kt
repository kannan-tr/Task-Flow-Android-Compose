package com.example.taskflow.presentation.components

import com.example.taskflow.data.local.TaskEntity

sealed interface UIState {
    data object Idle : UIState
    data object Loading : UIState
    data object Empty : UIState
    data class Success(val tasks: List<TaskEntity>) : UIState
    data class Error(val error: String) : UIState
}