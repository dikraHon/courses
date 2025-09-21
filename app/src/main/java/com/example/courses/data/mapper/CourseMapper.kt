    package com.example.courses.data.mapper

    import com.example.courses.domain.model.CoursesModel
    import com.example.courses.presentation.vm.CoursesUiModel
    import java.text.SimpleDateFormat
    import java.util.Date
    import java.util.Locale

    object CoursesMapper {
        fun mapToUiModel(course: CoursesModel, isInitiallyFavorite: Boolean? = null): CoursesUiModel {
            return CoursesUiModel(
                id = course.id,
                title = course.title ?: "Без названия",
                description = course.text ?: "Нет описания",
                price = formatPrice(course.price),
                formattedPrice = formatPriceForDisplay(course.price),
                rating = formatRating(course.rate),
                startDate = formatDate(course.startDate),
                isFavorite = isInitiallyFavorite ?: (course.hasLike ?: false),
                publishDate = formatDate(course.publishDate),
            )
        }

        private fun formatPrice(price: String?): Double {
            return try {
                price
                    ?.replace(oldValue = " ", newValue = "")
                    ?.replace(",", ".")
                    ?.toDoubleOrNull() ?: 0.0
            } catch (e: Exception) {
                0.0
            }
        }

        private fun formatPriceForDisplay(price: String?): String {
            return if (price.isNullOrEmpty()) "Бесплатно" else "$price руб."
        }

        private fun formatRating(rating: String?): Float {
            return try {
                rating
                    ?.replace(oldValue = ",", newValue = ".")
                    ?.toFloatOrNull() ?: 0f
            } catch (e: Exception) {
                0f
            }
        }

        private fun formatDate(dateString: String?): Date? {
            if (dateString.isNullOrEmpty()) return null

            return try {
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateString)
            } catch (e: Exception) {
                null
            }
        }

        fun formatDateForDisplay(date: Date?): String {
            if (date == null) return ""
            return SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(date)
        }
    }