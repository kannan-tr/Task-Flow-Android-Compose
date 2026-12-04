package com.example.taskflow.presentation.ui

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskflow.domain.model.Task
import com.example.taskflow.domain.model.TaskStatus
import com.example.taskflow.presentation.viewmodel.TaskViewModel

@Composable
fun TaskListScreen(
    modifier: Modifier = Modifier,
    taskViewModel: TaskViewModel
) {
    val tasks by taskViewModel.tasks.collectAsStateWithLifecycle()

    var showAddTaskDialog by remember {
        mutableStateOf(false)
    }

    var showUpdateTaskDialog by remember {
        mutableStateOf(false)
    }

    var selectedTask by remember {
        mutableStateOf<Task?>(null)
    }

    var showDeleteConfirmDialog by remember {
        mutableStateOf(false)
    }

    if (showDeleteConfirmDialog) {
        ConfirmAlertDialog(
            onDismiss = { showDeleteConfirmDialog = false },
            onConfirm = {
                taskViewModel.deleteTask(selectedTask?.taskId ?: 0)
                showDeleteConfirmDialog = false
            },
            message = "Are you sure you want to delete this task?"
        )
    }

    if (showAddTaskDialog) {
        AlertDialogAddTask(
            onDismiss = { showAddTaskDialog = false },
            onSave = { title, description, priority ->
                taskViewModel.addTask(
                    Task(
                        taskId = 0,
                        taskTitle = title,
                        taskDescription = description,
                        taskPriority = priority,
                        taskStatus = TaskStatus.PENDING
                    )
                )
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
            onSave = { title, description, priority ->
                selectedTask?.let { task ->
                    taskViewModel.updateTask(
                        task.copy(
                            taskTitle = title,
                            taskDescription = description,
                            taskPriority = priority
                        )
                    )
                }
                showUpdateTaskDialog = false
                selectedTask = null
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TaskTopAppBar(title = "Task List Screen")
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddTaskDialog = true }
            ) {
                Text("+", fontSize = 28.sp)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
        ) {
            Text("My Task List: ${tasks.size}", fontSize = 28.sp)

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tasks, key = { it.taskId }) { task ->
                    TaskItem(
                        task = task,
                        onUpdate = {
                            selectedTask = task
                            showUpdateTaskDialog = true
                        },
                        onDelete = {
                            selectedTask = task
                            showDeleteConfirmDialog = true

//                            taskViewModel.deleteTask(task.taskId)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TaskItem(
    task: Task,
    onUpdate: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(16.dp)
        ) {
            Text(
                text = task.taskTitle,
                fontSize = 24.sp
            )

            Text(
                text = task.taskDescription,
                fontSize = 18.sp
            )

            Text(
                text = task.taskPriority.toString(),
                color = if (task.taskPriority.toString() == "HIGH") Color.Red else Color.Black,
                fontSize = 18.sp
            )

            Text(
                text = task.taskStatus.toString(),
                fontSize = 18.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(onClick = {
                    onUpdate()
                }) {
                    Text("Update")
                }

                Button(onClick = {
                    onDelete()
                }) {
                    Text("Delete")
                }
            }
        }
    }
}
