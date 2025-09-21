package com.example.courses.di

import android.content.Context
import com.example.courses.data.impl.CoursesRepositoryImpl
import com.example.courses.domain.repository.CoursesRepository
import dagger.Binds
import dagger.Module
import javax.inject.Singleton

@Module
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCoursesRepository(
        coursesRepositoryImpl: CoursesRepositoryImpl
    ): CoursesRepository


}