package com.animewalls.app.data.remote

import com.animewalls.app.domain.model.Wallpaper
import com.animewalls.app.domain.model.WallpaperSource
import kotlinx.serialization.json.Json
import java.util.Locale

object SafebooruMapper {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val blockedTags = setOf(
        "nsfw", "ecchi", "bikini", "swimsuit", "underwear", "lingerie", "bra", "panties",
        "gore", "blood", "nude", "cleavage", "comic", "4koma", "manga", "text_focus",
        "speech_bubble", "english_text", "japanese_text", "chinese_text", "bad_id"
    )

    private val metaTags = setOf(
        "absurdres", "highres", "lowres", "incredibly_absurdres", "commentary",
        "commentary_request", "chinese_commentary", "korean_commentary", "translated",
        "translation_request", "original", "no_humans", "1girl", "1boy", "2girls", "2boys",
        "multiple_girls", "multiple_boys", "solo", "outdoors", "indoors", "scenery",
        "wide_shot", "depth_of_field", "official_art", "sample", "watermark",
        "signature", "artist_name", "dated", "tagme", "twitter_username", "weibo_username",
        "pixiv_id", "character_request", "check_commentary", "english_commentary"
    )

    private val categoryPalette = mapOf(
        "Cyberpunk" to "#E879F9",
        "Fantasy" to "#8B5CF6",
        "Scenery" to "#C084FC",
        "Night" to "#6366F1",
        "Action" to "#9333EA",
        "Mecha" to "#7C3AED",
        "Nature" to "#A78BFA"
    )

    fun parsePostsJson(rawBody: String): List<SafebooruPostDto> {
        val trimmed = rawBody.trim()
        if (trimmed.isEmpty() || trimmed == "null" || trimmed == "[]") return emptyList()
        return json.decodeFromString<List<SafebooruPostDto>>(trimmed)
    }

    fun toWallpaperOrNull(
        dto: SafebooruPostDto,
        preferredCategory: String? = null
    ): Wallpaper? {
        if (dto.id <= 0 || dto.directory.isBlank() || dto.image.isBlank()) return null
        if (!dto.rating.equals("general", ignoreCase = true)) return null
        if (dto.width < 500 || dto.height < 500) return null

        val lowerImage = dto.image.lowercase(Locale.ROOT)
        val supportedExtension = lowerImage.endsWith(".jpg") ||
            lowerImage.endsWith(".jpeg") ||
            lowerImage.endsWith(".png") ||
            lowerImage.endsWith(".webp")
        if (!supportedExtension) return null

        val rawTags = dto.tags
            .split(" ")
            .map { it.trim().lowercase(Locale.ROOT) }
            .filter { it.isNotBlank() }

        if (rawTags.any { it in blockedTags }) return null

        val fullUrl = "https://safebooru.org/images/${dto.directory}/${dto.image}"
        val stem = dto.image.substringBeforeLast('.')
        val previewUrl = if (dto.sample && stem.isNotBlank()) {
            "https://safebooru.org/samples/${dto.directory}/sample_${stem}.jpg"
        } else {
            fullUrl
        }

        val cleanTags = rawTags
            .filter { it !in metaTags && !it.contains("(") && it.length in 3..22 }
            .distinct()
            .take(8)

        val resolvedCategory = preferredCategory
            ?.takeIf { !it.equals("All", ignoreCase = true) }
            ?: inferCategory(rawTags)

        val title = buildTitle(cleanTags, resolvedCategory, dto.id)
        val author = when {
            !dto.owner.isNullOrBlank() && dto.owner.lowercase(Locale.ROOT) != "danbooru" ->
                dto.owner.replace('_', ' ').replaceFirstChar { it.titlecase(Locale.ROOT) }
            else -> "Safebooru Artist"
        }

        return Wallpaper(
            id = "sb_${dto.id}",
            title = title,
            category = resolvedCategory,
            previewUrl = previewUrl,
            fullUrl = fullUrl,
            width = dto.width,
            height = dto.height,
            tags = if (cleanTags.isNotEmpty()) cleanTags else listOf(resolvedCategory.lowercase(Locale.ROOT)),
            author = author,
            source = WallpaperSource.SAFEBOORU,
            sourcePageUrl = "https://safebooru.org/index.php?page=post&s=view&id=${dto.id}",
            drawableResName = null,
            accentHex = categoryPalette[resolvedCategory] ?: "#A855F7",
            score = dto.score
        )
    }

    internal fun inferCategory(tags: List<String>): String {
        val tagSet = tags.toSet()
        return when {
            tagSet.any { it in setOf("cyberpunk", "neon", "sci-fi", "science_fiction", "futuristic") } -> "Cyberpunk"
            tagSet.any { it in setOf("mecha", "robot", "gundam", "armor") } -> "Mecha"
            tagSet.any { it in setOf("samurai", "katana", "sword", "battle", "warrior", "ninja") } -> "Action"
            tagSet.any { it in setOf("magic", "fantasy", "dragon", "castle", "wizard", "mage") } -> "Fantasy"
            tagSet.any { it in setOf("cherry_blossoms", "sakura", "forest", "flower", "flowers", "mountain", "waterfall") } -> "Nature"
            tagSet.any { it in setOf("night", "moon", "starry_sky", "stars", "aurora", "milky_way") } -> "Night"
            else -> "Scenery"
        }
    }

    internal fun buildTitle(cleanTags: List<String>, category: String, id: Long): String {
        val titleParts = cleanTags
            .filter { it != category.lowercase(Locale.ROOT) }
            .take(2)
            .map { tag ->
                tag.split('_')
                    .filter { it.isNotBlank() }
                    .joinToString(" ") { word -> word.replaceFirstChar { it.titlecase(Locale.ROOT) } }
            }
        return if (titleParts.isNotEmpty()) {
            titleParts.joinToString(" ")
        } else {
            "$category Vista #${id % 1000}"
        }
    }

    fun sanitizeSearchQuery(query: String): String {
        val tokens = query
            .lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9_\\s-]"), " ")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() && it !in blockedTags }
            .take(3)
        return tokens.joinToString(" ")
    }
}
