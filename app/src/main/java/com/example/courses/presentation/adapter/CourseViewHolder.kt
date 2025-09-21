package com.example.courses.presentation.adapter

import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.courses.R
import com.example.courses.presentation.vm.CoursesUiModel
import com.example.courses.data.mapper.CoursesMapper

class CourseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private val titleTextView: TextView = itemView.findViewById(R.id.textViewCourseTitle)
    private val textTextView: TextView = itemView.findViewById(R.id.textViewCourseText)
    private val priceTextView: TextView = itemView.findViewById(R.id.textViewCoursePrice)
    private val coverImageView: ImageView = itemView.findViewById(R.id.imageViewCourseCover)
    private val singleDateOnImageTextView: TextView = itemView.findViewById(R.id.textViewCourseSingleDateOnImage)
    private val rateOnImageTextView: TextView = itemView.findViewById(R.id.textViewCourseRateOnImage)
    private val favoriteImageButton: ImageButton = itemView.findViewById(R.id.imageButtonFavorite)

    fun bind(
        course: CoursesUiModel,
        onItemClicked: (CoursesUiModel) -> Unit,
        onFavoriteClicked: (CoursesUiModel) -> Unit
    ) {
        @DrawableRes val imageResource: Int = when (course.id) {
            100L -> R.drawable.course_java
            101L -> R.drawable.course_3d
            102L -> R.drawable.courses_python
            103L -> R.drawable.course_java
            104L -> R.drawable.course_3d
            else -> R.drawable.placeholder
        }
        coverImageView.setImageResource(imageResource)

        val formattedDate = course.startDate?.let { CoursesMapper.formatDateForDisplay(it) } ?: ""
        singleDateOnImageTextView.text = formattedDate
        singleDateOnImageTextView.visibility = if (formattedDate.isNotBlank()) View.VISIBLE else View.GONE

        rateOnImageTextView.text = course.rating.toString()
        rateOnImageTextView.visibility = if (course.rating > 0) View.VISIBLE else View.GONE

        if (course.isFavorite) {
            favoriteImageButton.setImageResource(R.drawable.baseline_bookmark_24)
            favoriteImageButton.setColorFilter(ContextCompat.getColor(itemView.context, R.color.green))
        } else {
            favoriteImageButton.setImageResource(R.drawable.favorite)
             favoriteImageButton.setColorFilter(ContextCompat.getColor(itemView.context, R.color.white))
        }

        favoriteImageButton.setOnClickListener {
            onFavoriteClicked(course)
        }

        titleTextView.text = course.title
        textTextView.text = course.description
        priceTextView.text = course.formattedPrice

        itemView.setOnClickListener {
            onItemClicked(course)
        }
    }
}