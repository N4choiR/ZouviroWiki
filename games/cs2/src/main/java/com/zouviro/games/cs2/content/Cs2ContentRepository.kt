package com.zouviro.games.cs2.content

import android.content.Context
import com.zouviro.core.common.content.GameContentJsonParser
import com.zouviro.core.common.model.GameContent
import com.zouviro.core.common.repository.ContentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class Cs2ContentRepository(
    private val context: Context
) : ContentRepository {

    private val assetFiles = listOf(
        "content/weapons.json",
        "content/maps.json",
        "content/ranks.json",
        "content/guides.json"
    )

    private val cacheMutex = Mutex()

    @Volatile
    private var cachedContent: List<GameContent>? = null

    override suspend fun getAll(): List<GameContent> {
        cachedContent?.let { return it }

        return cacheMutex.withLock {
            cachedContent?.let { return@withLock it }

            withContext(Dispatchers.IO) {
                assetFiles.flatMap { fileName ->
                    readContentFile(fileName)
                }.also { content ->
                    cachedContent = content
                }
            }
        }
    }

    override suspend fun getByCategory(
        category: String
    ): List<GameContent> {
        return getAll().filter {
            it.category.equals(category, ignoreCase = true)
        }
    }

    override suspend fun getById(
        id: String
    ): GameContent? {
        return getAll().firstOrNull {
            it.id.equals(id, ignoreCase = true)
        }
    }

    override suspend fun search(
        query: String
    ): List<GameContent> {
        val normalizedQuery = query.trim()

        if (normalizedQuery.isBlank()) {
            return emptyList()
        }

        return getAll().filter { item ->
            item.title.en.contains(normalizedQuery, ignoreCase = true) ||
                item.title.fa.contains(normalizedQuery, ignoreCase = true) ||
                item.description.en.contains(normalizedQuery, ignoreCase = true) ||
                item.description.fa.contains(normalizedQuery, ignoreCase = true) ||
                item.category.contains(normalizedQuery, ignoreCase = true) ||
                item.tags.any {
                    it.contains(normalizedQuery, ignoreCase = true)
                }
        }
    }

    private fun readContentFile(
        fileName: String
    ): List<GameContent> {
        val json = context.assets.open(fileName).bufferedReader().use {
            it.readText()
        }

        return GameContentJsonParser.parse(json)
    }
}