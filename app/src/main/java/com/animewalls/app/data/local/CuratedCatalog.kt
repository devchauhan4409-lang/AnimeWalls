package com.animewalls.app.data.local

import com.animewalls.app.domain.model.Wallpaper
import com.animewalls.app.domain.model.WallpaperCategory
import com.animewalls.app.domain.model.WallpaperSource

object CuratedCatalog {

    val categories: List<WallpaperCategory> = listOf(
        WallpaperCategory(
            id = "all",
            title = "All",
            subtitle = "Every curated & live artwork",
            remoteTag = "scenery",
            previewDrawableName = "wall_sakura_moon",
            accentColorHex = 0xFFA855F7
        ),
        WallpaperCategory(
            id = "cyberpunk",
            title = "Cyberpunk",
            subtitle = "Neon streets, rain & futuristic skylines",
            remoteTag = "cyberpunk cityscape",
            previewDrawableName = "wall_cyber_tokyo",
            accentColorHex = 0xFFE879F9
        ),
        WallpaperCategory(
            id = "fantasy",
            title = "Fantasy",
            subtitle = "Astral ruins, magic & mythical realms",
            remoteTag = "fantasy scenery",
            previewDrawableName = "wall_astral_mage",
            accentColorHex = 0xFF8B5CF6
        ),
        WallpaperCategory(
            id = "scenery",
            title = "Scenery",
            subtitle = "Dreamy skies, horizons & twilight vistas",
            remoteTag = "landscape clouds",
            previewDrawableName = "wall_sunset_rooftop",
            accentColorHex = 0xFFC084FC
        ),
        WallpaperCategory(
            id = "night",
            title = "Night",
            subtitle = "Moonlight, auroras & starry reflections",
            remoteTag = "night sky",
            previewDrawableName = "wall_starlight_train",
            accentColorHex = 0xFF6366F1
        ),
        WallpaperCategory(
            id = "action",
            title = "Action",
            subtitle = "Samurai silhouettes & dramatic eclipses",
            remoteTag = "samurai katana",
            previewDrawableName = "wall_void_samurai",
            accentColorHex = 0xFF9333EA
        ),
        WallpaperCategory(
            id = "mecha",
            title = "Mecha",
            subtitle = "Obsidian armor units & colossal hangars",
            remoteTag = "mecha science_fiction",
            previewDrawableName = "wall_mecha_hangar",
            accentColorHex = 0xFF7C3AED
        ),
        WallpaperCategory(
            id = "nature",
            title = "Nature",
            subtitle = "Sakura shrines, bamboo groves & spirits",
            remoteTag = "cherry_blossoms forest",
            previewDrawableName = "wall_kitsune_forest",
            accentColorHex = 0xFFA78BFA
        )
    )

    fun curatedWallpapers(packageName: String): List<Wallpaper> {
        fun resUri(name: String): String = "android.resource://$packageName/drawable/$name"
        return listOf(
            Wallpaper(
                id = "curated_cyber_tokyo",
                title = "Neon Rain Monorail",
                category = "Cyberpunk",
                previewUrl = resUri("wall_cyber_tokyo"),
                fullUrl = resUri("wall_cyber_tokyo"),
                width = 756,
                height = 1344,
                tags = listOf("cyberpunk", "tokyo", "neon", "rain", "monorail", "alley", "night", "purple"),
                author = "AnimeWalls Studio",
                source = WallpaperSource.CURATED,
                drawableResName = "wall_cyber_tokyo",
                accentHex = "#E879F9",
                score = 98
            ),
            Wallpaper(
                id = "curated_sakura_moon",
                title = "Midnight Sakura Shrine",
                category = "Nature",
                previewUrl = resUri("wall_sakura_moon"),
                fullUrl = resUri("wall_sakura_moon"),
                width = 756,
                height = 1344,
                tags = listOf("sakura", "torii", "shrine", "moon", "night", "nature", "lantern", "lavender"),
                author = "AnimeWalls Studio",
                source = WallpaperSource.CURATED,
                drawableResName = "wall_sakura_moon",
                accentHex = "#C084FC",
                score = 99
            ),
            Wallpaper(
                id = "curated_void_samurai",
                title = "Violet Eclipse Ronin",
                category = "Action",
                previewUrl = resUri("wall_void_samurai"),
                fullUrl = resUri("wall_void_samurai"),
                width = 756,
                height = 1344,
                tags = listOf("samurai", "eclipse", "katana", "dark", "action", "embers", "cloak", "night"),
                author = "AnimeWalls Studio",
                source = WallpaperSource.CURATED,
                drawableResName = "wall_void_samurai",
                accentHex = "#9333EA",
                score = 96
            ),
            Wallpaper(
                id = "curated_starlight_train",
                title = "Aurora Sea Express",
                category = "Night",
                previewUrl = resUri("wall_starlight_train"),
                fullUrl = resUri("wall_starlight_train"),
                width = 756,
                height = 1344,
                tags = listOf("train", "ocean", "aurora", "milky_way", "stars", "night", "scenery", "dreamy"),
                author = "AnimeWalls Studio",
                source = WallpaperSource.CURATED,
                drawableResName = "wall_starlight_train",
                accentHex = "#6366F1",
                score = 97
            ),
            Wallpaper(
                id = "curated_astral_mage",
                title = "Nebula Ruins Wanderer",
                category = "Fantasy",
                previewUrl = resUri("wall_astral_mage"),
                fullUrl = resUri("wall_astral_mage"),
                width = 756,
                height = 1344,
                tags = listOf("fantasy", "mage", "nebula", "ruins", "clouds", "magic", "moon", "crystal"),
                author = "AnimeWalls Studio",
                source = WallpaperSource.CURATED,
                drawableResName = "wall_astral_mage",
                accentHex = "#8B5CF6",
                score = 95
            ),
            Wallpaper(
                id = "curated_mecha_hangar",
                title = "Amethyst Hangar Unit",
                category = "Mecha",
                previewUrl = resUri("wall_mecha_hangar"),
                fullUrl = resUri("wall_mecha_hangar"),
                width = 756,
                height = 1344,
                tags = listOf("mecha", "robot", "hangar", "sci-fi", "obsidian", "violet", "moonlight", "futuristic"),
                author = "AnimeWalls Studio",
                source = WallpaperSource.CURATED,
                drawableResName = "wall_mecha_hangar",
                accentHex = "#7C3AED",
                score = 94
            ),
            Wallpaper(
                id = "curated_kitsune_forest",
                title = "Bamboo Spirit Kitsune",
                category = "Nature",
                previewUrl = resUri("wall_kitsune_forest"),
                fullUrl = resUri("wall_kitsune_forest"),
                width = 756,
                height = 1344,
                tags = listOf("kitsune", "fox", "bamboo", "forest", "fireflies", "lantern", "spirit", "night"),
                author = "AnimeWalls Studio",
                source = WallpaperSource.CURATED,
                drawableResName = "wall_kitsune_forest",
                accentHex = "#A78BFA",
                score = 93
            ),
            Wallpaper(
                id = "curated_sunset_rooftop",
                title = "Violet Dusk Overlook",
                category = "Scenery",
                previewUrl = resUri("wall_sunset_rooftop"),
                fullUrl = resUri("wall_sunset_rooftop"),
                width = 756,
                height = 1344,
                tags = listOf("sunset", "rooftop", "clouds", "city", "twilight", "scenery", "sky", "coastal"),
                author = "AnimeWalls Studio",
                source = WallpaperSource.CURATED,
                drawableResName = "wall_sunset_rooftop",
                accentHex = "#D8B4FE",
                score = 95
            )
        )
    }

    fun categoryById(id: String): WallpaperCategory =
        categories.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: categories.first()
}
