package com.example.courses.di

import android.app.Application
import android.content.Context
import com.example.courses.data.impl.UserPreferencesRepository
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
object AppModule {

    @Provides
    @Singleton
    fun provideUserPreferencesRepository(context: Context): UserPreferencesRepository {
        return UserPreferencesRepository(context)
    }

}

