package com.example.courses.presentation.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.courses.data.impl.UserPreferencesRepository
import com.example.courses.data.mapper.CoursesMapper
import com.example.courses.domain.useCase.GetCoursesUseCase
import com.example.courses.util.Result
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

class CoursesViewModel @Inject constructor(
    private val getCoursesUseCase: GetCoursesUseCase,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {
    private val _allCourses = MutableStateFlow<List<CoursesUiModel>>(emptyList())
    val allCourses: StateFlow<List<CoursesUiModel>> = _allCourses.asStateFlow()
    private val _filteredCourses = MutableStateFlow<List<CoursesUiModel>>(emptyList())
    val filteredCourses: StateFlow<List<CoursesUiModel>> = _filteredCourses.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    private val _sortType = MutableStateFlow(SortType.NONE)
    private val _publishDateSortDirection = MutableStateFlow(PublishDateSortDirection.NONE)
    val publishDateSortDirection: StateFlow<PublishDateSortDirection> = _publishDateSortDirection.asStateFlow()
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    val favoriteCourses: StateFlow<List<CoursesUiModel>> = _allCourses
        .map { allCourses -> allCourses.filter { it.isFavorite } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        loadCourses()
    }

    private fun loadCourses() {
        if (_allCourses.value.isNotEmpty() && !_isLoading.value) return
        _isLoading.value = true
        viewModelScope.launch {
            val favoriteIds = userPreferencesRepository.favoriteCourseIdsFlow.firstOrNull() ?: emptySet()
            when (val result = getCoursesUseCase()) {
                is Result.Success -> {
                    val uiModels = result.data.map { domainModel ->
                        CoursesMapper.mapToUiModel(
                            course = domainModel,
                            isInitiallyFavorite = favoriteIds.contains(domainModel.id)
                        )
                    }
                    _allCourses.value = uiModels
                    _error.value = null
                }
                is Result.Error -> {
                    _error.value = result.exception.message ?: "An unknown error occurred"
                }
            }
            _isLoading.value = false
            applyFiltersAndSort()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        applyFiltersAndSort()
    }

    fun setSortType(sortType: SortType) {
        if (_publishDateSortDirection.value != PublishDateSortDirection.NONE) {
            _publishDateSortDirection.value = PublishDateSortDirection.NONE
        }
        _sortType.value = sortType
        applyFiltersAndSort()
    }

    fun publishDateSort() {
        if (_sortType.value != SortType.NONE) {
            _sortType.value = SortType.NONE
        }
        _publishDateSortDirection.value = when (_publishDateSortDirection.value) {
            PublishDateSortDirection.NONE -> PublishDateSortDirection.DESC
            PublishDateSortDirection.DESC -> PublishDateSortDirection.ASC
            PublishDateSortDirection.ASC -> PublishDateSortDirection.NONE
        }
        applyFiltersAndSort()
    }

    private fun applyFiltersAndSort() {
        var filtered = _allCourses.value

        if (_searchQuery.value.isNotBlank()) {
            val query = _searchQuery.value.lowercase()
            filtered = filtered.filter { course ->
                course.title.lowercase().contains(query) ||
                        course.description.lowercase().contains(query)
            }
        }

        val currentPublishSort = _publishDateSortDirection.value
        if (currentPublishSort != PublishDateSortDirection.NONE) {
            filtered = when (currentPublishSort) {
                PublishDateSortDirection.ASC -> {
                    filtered.sortedBy { it.publishDate?.time ?: Long.MAX_VALUE }
                }
                PublishDateSortDirection.DESC -> {
                    filtered.sortedByDescending { it.publishDate?.time ?: Long.MIN_VALUE }
                }
                PublishDateSortDirection.NONE -> {
                    filtered
                }

            }
        } else {
            filtered = when (_sortType.value) {
                SortType.PRICE_ASC -> filtered.sortedBy { it.price }
                SortType.PRICE_DESC -> filtered.sortedByDescending { it.price }
                SortType.RATING_ASC -> filtered.sortedBy { it.rating }
                SortType.RATING_DESC -> filtered.sortedByDescending { it.rating }
                SortType.NONE -> filtered
            }
        }
        _filteredCourses.value = filtered
    }

    fun favoriteStatus(courseId: Long, isFavorite: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.updateFavoriteCourseId(courseId, isFavorite)
            val currentList = _allCourses.value.toMutableList()
            val courseIndex = currentList.indexOfFirst { it.id == courseId }
            if (courseIndex != -1) {
                val updatedCourse = currentList[courseIndex].copy(isFavorite = isFavorite)
                currentList[courseIndex] = updatedCourse
                _allCourses.value = currentList
                applyFiltersAndSort()
            }
        }
    }
}
