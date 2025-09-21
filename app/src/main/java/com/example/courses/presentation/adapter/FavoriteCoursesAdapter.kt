package com.example.courses.presentation.adapter

import android.view.View
import androidx.recyclerview.widget.DiffUtil
import com.example.courses.presentation.vm.CoursesUiModel
import com.example.courses.presentation.vm.CoursesViewModel
import com.hannesdorfmann.adapterdelegates4.ListDelegationAdapter

class FavoriteCoursesAdapter(
    private val viewModel: CoursesViewModel,
    private val navigateToDetail: (view: View, course: CoursesUiModel) -> Unit
) : ListDelegationAdapter<List<CoursesUiModel>>(
    courseAdapterDelegate(
        onItemClicked = { view, course ->
            navigateToDetail(view, course)
        },
        onFavoriteClicked = { course ->
            viewModel.favoriteStatus(course.id, !course.isFavorite)
        }
    )
) {

    init {
        items = emptyList()
    }

    fun updateItems(newItems: List<CoursesUiModel>) {
        if (items == newItems) return
        val diffResult = DiffUtil.calculateDiff(CoursesDiffCallback(items!!, newItems))
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }
}
