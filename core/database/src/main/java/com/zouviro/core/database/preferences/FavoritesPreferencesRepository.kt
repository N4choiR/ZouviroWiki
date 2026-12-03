package com.zouviro.core.database.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.favoritesDataStore by preferencesDataStore(
    name = "favorites_preferences"
)

class FavoritesPreferencesRepository(
    private val context: Context
) {
    private object Keys {
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_ids")
    }

    val favoriteIds: Flow<Set<String>> =
        context.favoritesDataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences ->
                preferences[Keys.FAVORITE_IDS] ?: emptySet()
            }

    suspend fun addFavorite(id: String) {
        context.favoritesDataStore.edit { preferences ->
            val current = preferences[Keys.FAVORITE_IDS] ?: emptySet()
            preferences[Keys.FAVORITE_IDS] = current + id
        }
    }

    suspend fun removeFavorite(id: String) {
        context.favoritesDataStore.edit { preferences ->
            val current = preferences[Keys.FAVORITE_IDS] ?: emptySet()
            preferences[Keys.FAVORITE_IDS] = current - id
        }
    }

    suspend fun toggleFavorite(id: String) {
        context.favoritesDataStore.edit { preferences ->
            val current = preferences[Keys.FAVORITE_IDS] ?: emptySet()

            preferences[Keys.FAVORITE_IDS] = if (id in current) {
                current - id
            } else {
                current + id
            }
        }
    }
}