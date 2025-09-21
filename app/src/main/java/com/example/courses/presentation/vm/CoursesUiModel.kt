package com.example.courses.presentation.vm

import java.util.Date

data class CoursesUiModel(
    val id: Long,
    val title: String,
    val description: String,
    val price: Double,
    val formattedPrice: String,
    val rating: Float,
    val startDate: Date?,
    val isFavorite: Boolean,
    val publishDate: Date?
)