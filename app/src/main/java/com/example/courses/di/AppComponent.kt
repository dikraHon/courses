package com.example.courses.di

import android.app.Application
import android.content.Context
import com.example.courses.MainActivity
import com.example.courses.presentation.ui.DetailFragment
import com.example.courses.presentation.ui.FavoriteFragment
import com.example.courses.presentation.ui.MainFragment
import dagger.BindsInstance
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(
    modules = [
        NetworkModule::class,
        RepositoryModule::class,
        ViewModelModule::class,
        AppModule::class,
    ]
)
interface AppComponent {
    @Component.Factory
    interface Factory {
        fun create(
            @BindsInstance context: Context,
            @BindsInstance application: Application
        ): AppComponent
    }

    fun inject(activity: MainActivity)
    fun inject(fragment: MainFragment)
    fun inject(fragment: FavoriteFragment)
    fun inject(fragment: DetailFragment)
}