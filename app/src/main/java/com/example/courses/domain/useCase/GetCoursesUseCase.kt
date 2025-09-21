package com.example.courses.domain.useCase

import com.example.courses.domain.model.CoursesModel
import com.example.courses.domain.repository.CoursesRepository
import javax.inject.Inject
import com.example.courses.util.Result

class GetCoursesUseCase @Inject constructor(
    private val coursesRepository: CoursesRepository
) {
    suspend operator fun invoke(): Result<List<CoursesModel>> {
        return coursesRepository.getAllCourses()
    }
}