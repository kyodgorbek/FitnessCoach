package com.yodgorbek.fitnesscoach.di

import com.yodgorbek.fitnesscoach.data.remote.GroqApiService
import org.koin.dsl.module

/**
 * GROQ_API_KEY is injected at two levels:
 *  1. Compile-time: BuildConfig.GROQ_API_KEY (from local.properties via app/build.gradle.kts)
 *  2. Runtime: passed as a Koin property from FitnessCoachApp.onCreate()
 *
 * getProperty() reads the runtime-injected value — no reflection needed.
 */
val networkModule = module {
    single {
        GroqApiService(apiKey = getProperty("GROQ_API_KEY", ""))
    }
}
