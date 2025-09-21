package com.example.courses.di

import android.app.Application

class CoursesApp: Application() {

    lateinit var appComponent: AppComponent

    override fun onCreate() {
        super.onCreate()
        appComponent = DaggerAppComponent.factory()
            .create(context = this, application = this)
    }

}