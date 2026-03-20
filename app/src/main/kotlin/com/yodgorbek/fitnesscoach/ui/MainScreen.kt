package com.yodgorbek.fitnesscoach.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yodgorbek.fitnesscoach.navigation.FitnessCoachNavGraph
import com.yodgorbek.fitnesscoach.navigation.Screen

@Composable
fun MainScreen() {
    val navController = rememberNavController()

    val tabs = listOf(
        Pair(Screen.Workout, Icons.Default.List),
        Pair(Screen.Library, Icons.Default.VideoLibrary),
        Pair(Screen.Nutrition, Icons.Default.Restaurant),
        Pair(Screen.Chat, Icons.Default.Send),
        Pair(Screen.Progress, Icons.Default.Star),
        Pair(Screen.Profile, Icons.Default.Person)
    )

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination

            NavigationBar {
                tabs.forEach { (screen, icon) ->
                    val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        icon = { Icon(icon, contentDescription = screen.route.replaceFirstChar { it.uppercase() }) },
                        label = { Text(screen.route.replaceFirstChar { it.uppercase() }) },
                        selected = isSelected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        FitnessCoachNavGraph(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
