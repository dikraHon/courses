package com.example.courses.presentation.adapter

import android.view.View
import com.example.courses.R
import com.example.courses.presentation.vm.CoursesUiModel
import com.hannesdorfmann.adapterdelegates4.dsl.adapterDelegate


fun courseAdapterDelegate(
    onItemClicked: (view: View, course: CoursesUiModel) -> Unit,
    onFavoriteClicked: (course: CoursesUiModel) -> Unit
) = adapterDelegate<CoursesUiModel, CoursesUiModel>(
    R.layout.item_course
) {
    val holder = CourseViewHolder(itemView)
    bind {
        holder.bind(
            course = item,
            onItemClicked = { courseModel ->
                onItemClicked(itemView, courseModel)
            },
            onFavoriteClicked = { courseModel ->
                onFavoriteClicked(courseModel)
            }
        )
    }
}
