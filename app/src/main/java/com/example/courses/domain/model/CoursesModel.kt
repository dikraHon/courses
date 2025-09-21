package com.example.courses.domain.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CoursesModel(
    @field:Json(name = "id")
    val id: Long,
    @field:Json(name = "title")
    val title: String? = null,
    @field:Json(name = "text")
    val text: String? = null,
    @field:Json(name = "price")
    val price: String? = null,
    @field:Json(name = "rate")
    val rate: String? = null,
    @field:Json(name = "startDate")
    val startDate: String? = null,
    @field:Json(name = "hasLike")
    val hasLike: Boolean? = null,
    @field:Json(name = "publishDate")
    val publishDate: String? = null,
)