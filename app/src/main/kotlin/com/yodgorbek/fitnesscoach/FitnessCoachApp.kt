package com.yodgorbek.fitnesscoach

import android.app.Application
import com.yodgorbek.fitnesscoach.di.databaseModule
import com.yodgorbek.fitnesscoach.di.networkModule
import com.yodgorbek.fitnesscoach.di.repositoryModule
import com.yodgorbek.fitnesscoach.di.utilityModule
import com.yodgorbek.fitnesscoach.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class FitnessCoachApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@FitnessCoachApp)
            // Pass the API key as a Koin property so modules can also use getProperty()
            properties(mapOf("GROQ_API_KEY" to BuildConfig.GROQ_API_KEY))
            modules(networkModule, databaseModule, repositoryModule, viewModelModule, utilityModule)
        }
    }
}
