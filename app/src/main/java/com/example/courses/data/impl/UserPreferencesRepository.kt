package com.example.courses.data.impl

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferencesRepository @Inject constructor(
    private val context: Context
) {

    private object PreferencesKeys {val FAVORITE_COURSE_IDS = stringSetPreferencesKey("favorite_course_ids")
    }

    val favoriteCourseIdsFlow: Flow<Set<Long>> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.FAVORITE_COURSE_IDS]?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet()
        }

    suspend fun updateFavoriteCourseId(courseId: Long, isFavorite: Boolean) {
        context.dataStore.edit { preferences ->
            val currentFavoriteIds = preferences[PreferencesKeys.FAVORITE_COURSE_IDS]?.toMutableSet() ?: mutableSetOf()
            if (isFavorite) {
                currentFavoriteIds.add(courseId.toString())
            } else {
                currentFavoriteIds.remove(courseId.toString())
            }
            preferences[PreferencesKeys.FAVORITE_COURSE_IDS] = currentFavoriteIds
        }
    }
}