package com.zouviro.core.common.repository

import com.zouviro.core.common.model.GameContent

interface ContentRepository {

    suspend fun getAll(): List<GameContent>

    suspend fun getByCategory(category: String): List<GameContent>

    suspend fun getById(id: String): GameContent?

    suspend fun search(query: String): List<GameContent>
}