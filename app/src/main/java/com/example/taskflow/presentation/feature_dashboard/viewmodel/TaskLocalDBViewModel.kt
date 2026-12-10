package com.example.taskflow.presentation.feature_dashboard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskflow.data.local.TaskEntity
import com.example.taskflow.data.local.TaskLocalDBRepositoryImpl
import com.example.taskflow.presentation.components.UIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class TaskLocalDBViewModel @Inject constructor(
    private val localDBRepository: TaskLocalDBRepositoryImpl,
) : ViewModel() {
    private val _uiState = MutableStateFlow<UIState>(UIState.Idle)
    val uiState: StateFlow<UIState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = UIState.Loading

            localDBRepository.tasks
                .catch { e ->
                    _uiState.value = UIState.Error(e.message ?: "Load Task Error")
                }
                .collect { tasks ->
                    if (tasks.isEmpty()) {
                        _uiState.value = UIState.Empty
                    } else _uiState.value = UIState.Success(tasks)
                }
        }
    }

    fun addTask(task: TaskEntity) {
        viewModelScope.launch {
            _uiState.value = UIState.Loading
            try {
                localDBRepository.addTask(task)

                delay(2000.milliseconds)

                val data = localDBRepository.tasks.toList().first()

                _uiState.value = if (data.isEmpty()) UIState.Empty else
                    UIState.Success(data)
            } catch (e: Exception) {
                _uiState.value = UIState.Error(e.message ?: "Add Task Error!")
            }
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch {
            _uiState.value = UIState.Loading
            try {
                localDBRepository.updateTask(task)

                delay(2000.milliseconds)

                val data = localDBRepository.tasks.toList().first()
                _uiState.value = if (data.isEmpty()) UIState.Empty else
                    UIState.Success(data)
            } catch (e: Exception) {
                _uiState.value = UIState.Error(e.message ?: "Update Task Error!")
            }
        }
    }

    fun deleteTask(taskId: Int) {
        viewModelScope.launch {
            _uiState.value = UIState.Loading
            try {
                localDBRepository.deleteTask(taskId)

                delay(2000.milliseconds)

                val data = localDBRepository.tasks.toList().first()
                _uiState.value = if (data.isEmpty()) UIState.Empty else
                    UIState.Success(data)
            } catch (e: Exception) {
                _uiState.value = UIState.Error(e.message ?: "Delete Task Error!")
            }
        }
    }
}