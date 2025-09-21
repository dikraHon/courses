package com.example.courses.presentation.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.courses.data.impl.UserPreferencesRepository
import com.example.courses.domain.useCase.GetCoursesUseCase
import javax.inject.Inject

class CoursesViewModelFactory @Inject constructor(
    private val getCoursesUseCase: GetCoursesUseCase,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(/* cls = */ CoursesViewModel::class.java)) {
            return CoursesViewModel(
                getCoursesUseCase = getCoursesUseCase,
                userPreferencesRepository = userPreferencesRepository
                ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}