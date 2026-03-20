package com.yodgorbek.fitnesscoach.di

import com.yodgorbek.fitnesscoach.core.util.AudioRecorder
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val utilityModule = module {
    single { AudioRecorder(androidContext()) }
}
