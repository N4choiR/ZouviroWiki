package com.zouviro.games.cs2.content

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Cs2ContentRepositoryTest {

    private val repository by lazy {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        Cs2ContentRepository(context)
    }

    @Test
    fun getAll_returnsAll38Items() = runBlocking {
        val result = repository.getAll()

        assertEquals(38, result.size)
    }

    @Test
    fun getByCategory_returnsOnlyMatchingItems() = runBlocking {
        val weapons = repository.getByCategory("weapon")
        val maps = repository.getByCategory("map")
        val ranks = repository.getByCategory("rank")
        val guides = repository.getByCategory("guide")

        assertEquals(10, weapons.size)
        assertEquals(5, maps.size)
        assertEquals(18, ranks.size)
        assertEquals(5, guides.size)

        assertTrue(weapons.all { it.category == "weapon" })
        assertTrue(maps.all { it.category == "map" })
    }

    @Test
    fun getByCategory_isCaseInsensitive() = runBlocking {
        val result = repository.getByCategory("WEAPON")

        assertEquals(10, result.size)
    }

    @Test
    fun getById_returnsMatchingItem() = runBlocking {
        val result = repository.getById("ak-47")

        assertNotNull(result)
        assertEquals("AK-47", result?.title?.en)
    }

    @Test
    fun getById_returnsNullForUnknownId() = runBlocking {
        val result = repository.getById("unknown-item")

        assertNull(result)
    }

    @Test
    fun search_findsEnglishAndPersianTitles() = runBlocking {
        val englishResult = repository.search("AK-47")
        val persianResult = repository.search("داست")

        assertTrue(englishResult.any { it.id == "ak-47" })
        assertTrue(persianResult.any { it.id == "dust2" })
    }

    @Test
    fun search_returnsEmptyListForBlankQuery() = runBlocking {
        val result = repository.search("   ")

        assertTrue(result.isEmpty())
    }
}