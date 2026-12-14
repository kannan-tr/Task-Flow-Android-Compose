package com.example.taskflow.presentation.feature_tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskflow.data.local.TaskEntity
import com.example.taskflow.data.local.TaskLocalDBRepositoryImpl
import com.example.taskflow.domain.model.TaskFilter
import com.example.taskflow.presentation.components.UIState
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEmpty
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class ViewAllTaskViewModel @Inject constructor(
    private val localDBRepository: TaskLocalDBRepositoryImpl
) : ViewModel() {
    private val _uiState = MutableStateFlow<UIState>(UIState.Idle)
    val uiState: StateFlow<UIState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow(TaskFilter.ALL)
    val selectedFilter = _selectedFilter.asStateFlow()

    val taskUiState: StateFlow<UIState> = combine(
        _searchQuery
            .debounce(300L.milliseconds)
            .distinctUntilChanged(),
        _selectedFilter
    ) { query, filter ->
        Pair(query, filter)
    }.flatMapLatest { (query, filter) ->
        localDBRepository.searchTasks(query)
            .map<List<TaskEntity>, UIState> { tasks ->
                val filteredTasks = if (filter == TaskFilter.ALL) {
                    tasks
                } else {
                    tasks.filter { it.taskStatus.toString() == filter.name }
                }
                if (filteredTasks.isEmpty()) {
                    UIState.Empty
                } else {
                    UIState.Success(filteredTasks)
                }
            }
            .onStart { emit(UIState.Loading) }
            .catch { e -> emit(UIState.Error(e.message ?: "Unknown error")) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UIState.Loading
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun onFilterChange(filter: TaskFilter) {
        _selectedFilter.value = filter
    }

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