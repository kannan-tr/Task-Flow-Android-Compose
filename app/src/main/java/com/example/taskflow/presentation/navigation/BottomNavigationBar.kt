package com.example.taskflow.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun BottomNavigationBar(
    navController: NavHostController
) {
    val screens = listOf(
        Screen.Dashboard,
        Screen.Tasks,
        Screen.Profile
    )

    NavigationBar {
        val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

        screens.forEach { screen ->
            NavigationBarItem(
                selected = currentRoute == screen.route,
                onClick = { navController.navigate(screen.route) },
                icon = {
                    Icon(
                        imageVector = when (screen) {
                            Screen.Dashboard -> Icons.Default.Home
                            Screen.Tasks -> Icons.Default.Menu
                            Screen.Profile -> Icons.Default.Face
                        },
                        contentDescription = screen.route
                    )
                },
                label = {
                    Text(
                        screen.route.uppercase()
                    )
                }
            )
        }
    }
}