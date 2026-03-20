package com.yodgorbek.fitnesscoach.di

import com.yodgorbek.fitnesscoach.data.repository.*
import com.yodgorbek.fitnesscoach.domain.repository.*
import com.yodgorbek.fitnesscoach.domain.usecase.*
import org.koin.dsl.module

val repositoryModule = module {
    single<ChatRepository>     { ChatRepositoryImpl(get(), get()) }
    single<WorkoutRepository>  { WorkoutRepositoryImpl(get(), get()) }
    single<ProgressRepository> { ProgressRepositoryImpl(get()) }
    single<NutritionRepository> { NutritionRepositoryImpl(get(), get()) }
    single<ExerciseRepository> { StaticExerciseRepository() }

    factory { SendChatMessageUseCase(get()) }
    factory { ObserveMessagesUseCase(get()) }
    factory { GenerateWorkoutPlanUseCase(get()) }
    factory { ObserveProgressUseCase(get()) }
}
