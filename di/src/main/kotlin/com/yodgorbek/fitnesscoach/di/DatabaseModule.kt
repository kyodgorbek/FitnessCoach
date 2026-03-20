package com.yodgorbek.fitnesscoach.di

import android.content.Context
import androidx.room.Room
import com.yodgorbek.fitnesscoach.data.local.database.FitnessDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            FitnessDatabase::class.java,
            "fitness_coach.db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }
    single { get<FitnessDatabase>().chatDao() }
    single { get<FitnessDatabase>().workoutDao() }
    single { get<FitnessDatabase>().progressDao() }
    single { get<FitnessDatabase>().mealDao() }
}
