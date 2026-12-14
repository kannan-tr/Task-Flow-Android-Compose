package com.example.taskflow.presentation.feature_tasks

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskflow.data.local.TaskEntity
import com.example.taskflow.domain.model.TaskFilter
import com.example.taskflow.domain.model.TaskStatus
import com.example.taskflow.presentation.components.AlertDialogAddTask
import com.example.taskflow.presentation.components.AlertDialogUpdateTask
import com.example.taskflow.presentation.components.ConfirmAlertDialog
import com.example.taskflow.presentation.components.EmptyState
import com.example.taskflow.presentation.components.ProgressIndicator
import com.example.taskflow.presentation.components.TaskItem
import com.example.taskflow.presentation.components.TaskSnackBarHost
import com.example.taskflow.presentation.components.TaskTopAppBar
import com.example.taskflow.presentation.components.UIState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import androidx.compose.runtime.collectAsState

@Composable
fun TasksScreen(
    modifier: Modifier = Modifier,
    taskViewModel: ViewAllTaskViewModel = hiltViewModel()
) {
    val uiState by taskViewModel.taskUiState.collectAsStateWithLifecycle()

    val taskData = uiState

    var showAddTaskDialog by remember {
        mutableStateOf(false)
    }

    var showUpdateTaskDialog by remember {
        mutableStateOf(false)
    }

    var selectedTask by remember {
        mutableStateOf<TaskEntity?>(null)
    }

    var showDeleteConfirmDialog by remember {
        mutableStateOf(false)
    }

    var searchTask by remember {
        mutableStateOf("")
    }

    val searchQuery by taskViewModel.searchQuery.collectAsStateWithLifecycle()

    val snackBarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    if (showDeleteConfirmDialog) {
        ConfirmAlertDialog(
            onDismiss = { showDeleteConfirmDialog = false },
            onConfirm = {
                taskViewModel.deleteTask(selectedTask?.taskId ?: 0)
                showDeleteConfirmDialog = false
                coroutineScope.launch {
                    snackBarHostState.showSnackbar("Task (${selectedTask?.taskId} - ${selectedTask?.taskTitle}) Deleted")
                }
            },
            message = "Are you sure you want to delete this task?"
        )
    }

    if (showAddTaskDialog) {
        AlertDialogAddTask(
            onDismiss = { showAddTaskDialog = false },
            onSave = { title, description, priority ->
                taskViewModel.addTask(
                    TaskEntity(
                        taskId = 0,
                        taskTitle = title,
                        taskDescription = description,
                        taskPriority = priority,
                        taskStatus = TaskStatus.PENDING
                    )
                )
                coroutineScope.launch {
                    snackBarHostState.showSnackbar("Task ($title) has been Created!")
                }
                showAddTaskDialog = false
            }
        )
    }

    if (showUpdateTaskDialog && selectedTask != null) {
        AlertDialogUpdateTask(
            task = selectedTask,
            onDismiss = {
                showUpdateTaskDialog = false
                selectedTask = null
            },
            onSave = { title, description, status ->
                selectedTask?.let { task ->
                    taskViewModel.updateTask(
                        task.copy(
                            taskTitle = title,
                            taskDescription = description,
                            taskStatus = status
                        )
                    )
                }
                coroutineScope.launch {
                    snackBarHostState.showSnackbar("Task (${selectedTask?.taskId} - ${selectedTask?.taskTitle}) Updated")
                    delay(3000.milliseconds)
                    selectedTask = null
                }
                showUpdateTaskDialog = false
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TaskTopAppBar(title = "View All Task Screen")
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddTaskDialog = true }
            ) {
                Text("+", fontSize = 28.sp)
            }
        },
        snackbarHost = {
            TaskSnackBarHost(snackBarHostState)
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = searchQuery,
                onValueChange = taskViewModel::setSearchQuery,
                placeholder = {
                    Text("Search Task")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search"
                    )
                },
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            TaskFilterChips(
                selectedFilter = taskViewModel.selectedFilter.collectAsState().value,
                onFilterChange = taskViewModel::onFilterChange
            )

            Spacer(Modifier.height(12.dp))

            when (taskData) {
                is UIState.Empty -> {
                    EmptyState(
                        "No Tasks Available",
                        "You haven't created any tasks yet.\nStart by adding your first task."
                    )
                }

                is UIState.Error -> {
                    EmptyState(
                        "No Tasks Available",
                        "You haven't created any tasks yet.\nStart by adding your first task."
                    )
                }

                is UIState.Idle -> {
                    Text(text = "Idle")
                }

                is UIState.Loading -> {
                    ProgressIndicator("Loading Tasks, Please wait...")
                }

                is UIState.Success -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                    ) {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(taskData.tasks, key = { it.taskId }) { task ->
                                TaskItem(
                                    task = task,
                                    onUpdate = {
                                        selectedTask = task
                                        showUpdateTaskDialog = true
                                    },
                                    onDelete = {
                                        selectedTask = task
                                        showDeleteConfirmDialog = true
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TaskFilterChips(
    selectedFilter: TaskFilter,
    onFilterChange: (TaskFilter) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(state = rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TaskFilter.entries.forEach { filterTask ->
            FilterChip(
                selected = selectedFilter == filterTask,
                onClick = { onFilterChange(filterTask) },
                label = {
                    Text(text = filterTask.name)
                }
            )
        }
    }
}