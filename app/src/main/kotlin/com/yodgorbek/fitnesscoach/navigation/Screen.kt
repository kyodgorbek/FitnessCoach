package com.yodgorbek.fitnesscoach.navigation

sealed class Screen(val route: String) {
    object Home     : Screen("home")
    object Chat     : Screen("chat")
    object Workout  : Screen("workout")
    object Progress : Screen("progress")
    object Nutrition : Screen("nutrition")
    object Library : Screen("library")
    object Profile  : Screen("profile")
}
