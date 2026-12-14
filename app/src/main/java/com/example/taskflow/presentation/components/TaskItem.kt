package com.example.taskflow.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskflow.data.local.TaskEntity


@Composable
fun TaskItem(
    task: TaskEntity,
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