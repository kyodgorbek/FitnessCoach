package com.yodgorbek.fitnesscoach.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.yodgorbek.fitnesscoach.feature_chat.ui.ChatScreen
import com.yodgorbek.fitnesscoach.feature_progress.ui.ProgressScreen
import com.yodgorbek.fitnesscoach.feature_workout.ui.WorkoutPlanScreen
import com.yodgorbek.fitnesscoach.feature_nutrition.ui.NutritionScreen
import com.yodgorbek.fitnesscoach.feature_workout.ui.ExerciseLibraryScreen
import com.yodgorbek.fitnesscoach.ui.ProfileScreen

@Composable
fun FitnessCoachNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Workout.route,
        modifier = modifier
    ) {
        composable(Screen.Chat.route)     { ChatScreen() }
        composable(Screen.Workout.route)  { WorkoutPlanScreen() }
        composable(Screen.Progress.route) { ProgressScreen() }
        composable(Screen.Nutrition.route) { NutritionScreen() }
        composable(Screen.Library.route) { ExerciseLibraryScreen() }
        composable(Screen.Profile.route) { ProfileScreen() }
    }
}
