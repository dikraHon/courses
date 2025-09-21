package com.example.courses.domain.repository

import com.example.courses.util.Result
import com.example.courses.domain.model.CoursesModel

interface CoursesRepository {
    suspend fun getAllCourses(): Result<List<CoursesModel>>
}

