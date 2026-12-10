package com.example.taskflow.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.taskflow.presentation.feature_dashboard.DashboardScreen
import com.example.taskflow.presentation.feature_profile.ProfileScreen
import com.example.taskflow.presentation.feature_tasks.TasksScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        modifier = modifier
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onClickViewAllTask = {
                    navController.navigate(Screen.Tasks.route) {
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Screen.Tasks.route) {
            TasksScreen()
        }

        composable(Screen.Profile.route) {
            ProfileScreen()
        }
    }
}
