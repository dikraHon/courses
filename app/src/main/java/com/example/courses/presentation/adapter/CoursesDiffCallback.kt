package com.example.courses.presentation.adapter

import androidx.recyclerview.widget.DiffUtil
import com.example.courses.presentation.vm.CoursesUiModel

class CoursesDiffCallback(
    private val oldList: List<CoursesUiModel>,
    private val newList: List<CoursesUiModel>
) : DiffUtil.Callback() {

    override fun getOldListSize(): Int = oldList.size

    override fun getNewListSize(): Int = newList.size

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldList[oldItemPosition].id == newList[newItemPosition].id
    }

    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        val oldItem = oldList[oldItemPosition]
        val newItem = newList[newItemPosition]

        return oldItem.title == newItem.title &&
                oldItem.description == newItem.description &&
                oldItem.price == newItem.price &&
                oldItem.rating == newItem.rating &&
                oldItem.startDate == newItem.startDate &&
                oldItem.isFavorite == newItem.isFavorite
    }

    override fun getChangePayload(oldItemPosition: Int, newItemPosition: Int): Any? {
        val oldItem = oldList[oldItemPosition]
        val newItem = newList[newItemPosition]

        if (oldItem.isFavorite != newItem.isFavorite) {
            return newItem.isFavorite
        }

        return super.getChangePayload(oldItemPosition, newItemPosition)
    }
}