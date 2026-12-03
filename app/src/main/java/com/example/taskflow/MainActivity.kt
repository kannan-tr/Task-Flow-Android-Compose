package com.example.taskflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.taskflow.presentation.ui.TaskListScreen
import com.example.taskflow.presentation.viewmodel.TaskViewModel
import com.example.taskflow.ui.theme.TaskManagerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val taskViewModel: TaskViewModel = hiltViewModel()

            TaskManagerTheme {
                TaskListScreen(
                    modifier = Modifier.fillMaxSize(),
                    taskViewModel = taskViewModel
                )
            }
        }
    }
}
