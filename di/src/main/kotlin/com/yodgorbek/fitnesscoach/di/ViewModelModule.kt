package com.yodgorbek.fitnesscoach.di

import com.yodgorbek.fitnesscoach.feature_chat.viewmodel.ChatViewModel
import com.yodgorbek.fitnesscoach.feature_nutrition.viewmodel.NutritionViewModel
import com.yodgorbek.fitnesscoach.feature_progress.viewmodel.ProgressViewModel
import com.yodgorbek.fitnesscoach.feature_workout.viewmodel.ExerciseLibraryViewModel
import com.yodgorbek.fitnesscoach.feature_workout.viewmodel.WorkoutViewModel
import com.yodgorbek.fitnesscoach.core.ui.theme.ThemeViewModel

import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { ChatViewModel(get(), get(), get(), get(), androidContext()) }
    viewModel { WorkoutViewModel(get(), get(), get()) }
    viewModel { ProgressViewModel(get(), get()) }
    viewModel { NutritionViewModel(get(), get(), androidContext()) }
    viewModel { ExerciseLibraryViewModel(get()) }
    viewModel { ThemeViewModel() }
}
