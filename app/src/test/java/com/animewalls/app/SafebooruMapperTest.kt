package com.animewalls.app

import com.animewalls.app.data.remote.SafebooruMapper
import com.animewalls.app.data.remote.SafebooruPostDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SafebooruMapperTest {

    @Test
    fun parsePostsJson_handlesBlankAndEmpty() {
        assertTrue(SafebooruMapper.parsePostsJson("").isEmpty())
        assertTrue(SafebooruMapper.parsePostsJson("   ").isEmpty())
        assertTrue(SafebooruMapper.parsePostsJson("[]").isEmpty())
        assertTrue(SafebooruMapper.parsePostsJson("null").isEmpty())
    }

    @Test
    fun toWallpaperOrNull_mapsValidSfwPostWithSampleAndFullUrls() {
        val dto = SafebooruPostDto(
            id = 7472009,
            width = 1800,
            height = 3200,
            directory = "614",
            image = "abc123.png",
            rating = "general",
            score = 42,
            sample = true,
            tags = "absurdres highres cyberpunk cityscape neon_lights night"
        )
        val result = SafebooruMapper.toWallpaperOrNull(dto)
        assertNotNull(result)
        result!!
        assertEquals("sb_7472009", result.id)
        assertEquals("Cyberpunk", result.category)
        assertEquals("https://safebooru.org/images/614/abc123.png", result.fullUrl)
        assertEquals("https://safebooru.org/samples/614/sample_abc123.jpg", result.previewUrl)
        assertTrue(result.isPortrait)
        assertEquals("1800 × 3200", result.resolutionLabel)
    }

    @Test
    fun toWallpaperOrNull_rejectsNonGeneralOrBlockedTagsOrLowRes() {
        val nonGeneral = SafebooruPostDto(
            id = 1, width = 1080, height = 1920, directory = "1",
            image = "a.jpg", rating = "questionable", tags = "scenery"
        )
        assertNull(SafebooruMapper.toWallpaperOrNull(nonGeneral))

        val blocked = SafebooruPostDto(
            id = 2, width = 1080, height = 1920, directory = "1",
            image = "b.jpg", rating = "general", tags = "scenery bikini sunset"
        )
        assertNull(SafebooruMapper.toWallpaperOrNull(blocked))

        val lowRes = SafebooruPostDto(
            id = 3, width = 320, height = 480, directory = "1",
            image = "c.jpg", rating = "general", tags = "scenery night"
        )
        assertNull(SafebooruMapper.toWallpaperOrNull(lowRes))
    }

    @Test
    fun sanitizeSearchQuery_stripsBlockedWordsAndSpecialChars() {
        val cleaned = SafebooruMapper.sanitizeSearchQuery("Sakura!! nsfw moon@ night extra_word")
        assertEquals("sakura moon night", cleaned)
    }
}
