package com.zouviro.core.common.content

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameContentJsonParserTest {

    @Test
    fun parseSingleItem_returnsCorrectGameContent() {
        val json = """
            [
              {
                "id": "ak-47",
                "category": "weapon",
                "title": {
                  "en": "AK-47",
                  "fa": "ای‌کی ۴۷"
                },
                "description": {
                  "en": "A powerful rifle.",
                  "fa": "یک تفنگ قدرتمند."
                },
                "tags": ["rifle", "automatic"],
                "fields": {
                  "type": "Rifle",
                  "side": "Terrorist"
                }
              }
            ]
        """.trimIndent()

        val result = GameContentJsonParser.parse(json)

        assertEquals(1, result.size)
        assertEquals("ak-47", result[0].id)
        assertEquals("weapon", result[0].category)
        assertEquals("AK-47", result[0].title.en)
        assertEquals("ای‌کی ۴۷", result[0].title.fa)
        assertEquals(2, result[0].tags.size)
        assertEquals("Rifle", result[0].fields["type"])
    }

    @Test
    fun parseEmptyArray_returnsEmptyList() {
        val result = GameContentJsonParser.parse("[]")

        assertTrue(result.isEmpty())
    }

    @Test
    fun parseItemWithoutOptionalFields_usesDefaults() {
        val json = """
            [
              {
                "id": "test-item",
                "category": "weapon",
                "title": {
                  "en": "Test",
                  "fa": "تست"
                },
                "description": {
                  "en": "Description",
                  "fa": "توضیحات"
                }
              }
            ]
        """.trimIndent()

        val result = GameContentJsonParser.parse(json)

        assertEquals(1, result.size)
        assertNull(result[0].image)
        assertTrue(result[0].tags.isEmpty())
        assertTrue(result[0].fields.isEmpty())
    }
}