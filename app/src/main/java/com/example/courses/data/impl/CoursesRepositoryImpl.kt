package com.example.courses.data.impl

import com.example.courses.util.Result
import com.example.courses.data.remote.ApiService
import com.example.courses.domain.model.CoursesModel
import com.example.courses.domain.repository.CoursesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CoursesRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : CoursesRepository {
    private val coursesFileUrl =
        "https://drive.usercontent.google.com/u/0/uc?id=15arTK7XT2b7Yv4BJsmDctA4Hg-BbS8-q&export=download"

    override suspend fun getAllCourses(): Result<List<CoursesModel>> {
        return withContext(context = Dispatchers.IO) {
            try {
                val response = apiService.getCourses(coursesFileUrl)
                if (response.isSuccessful) {
                    val coursesList = response.body()?.courses
                    if (coursesList != null) {
                        Result
                            .Success(data = coursesList)
                    } else {
                        Result
                            .Error(
                                Exception(
                                    "Courses list is null in the response body"
                                )
                            )
                    }
                } else {
                    Result
                        .Error(
                            Exception(
                                "Network request failed with code: " +
                                        "${response.code()} - ${response.message()}"
                            )
                        )
                }
            } catch (e: Exception) {
                Result.Error(exception = e)
            }
        }
    }
}