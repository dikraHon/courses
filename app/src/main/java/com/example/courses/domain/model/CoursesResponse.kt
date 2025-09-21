package com.example.courses.domain.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CoursesResponse(
    @field:Json(name = "courses")
    val courses: List<CoursesModel>? = null
)