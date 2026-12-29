package com.animewalls.app.domain.model

enum class WallpaperSource {
    CURATED,
    SAFEBOORU
}

enum class DataSourceMode(val label: String, val description: String) {
    ALL("All Sources", "Curated collection plus live Safebooru feed"),
    SAFEBOORU_ONLY("Live Feed Only", "Stream exclusively from Safebooru SFW API"),
    CURATED_ONLY("Offline Curated", "Use bundled original artwork with zero network")
}

enum class ImageQuality(val label: String, val description: String) {
    ORIGINAL("Original", "Highest resolution for downloads & full-screen preview"),
    OPTIMIZED("Balanced", "Faster loading samples for previews & smaller files")
}

enum class GridColumnsMode(val label: String) {
    AUTO("Auto"),
    TWO("2 Columns"),
    THREE("3 Columns")
}

data class Wallpaper(
    val id: String,
    val title: String,
    val category: String,
    val previewUrl: String,
    val fullUrl: String,
    val width: Int,
    val height: Int,
    val tags: List<String>,
    val author: String,
    val source: WallpaperSource,
    val sourcePageUrl: String? = null,
    val drawableResName: String? = null,
    val accentHex: String = "#A855F7",
    val score: Int = 0
) {
    val aspectRatio: Float
        get() = if (width > 0 && height > 0) {
            (width.toFloat() / height.toFloat()).coerceIn(0.45f, 1.8f)
        } else {
            9f / 16f
        }

    val resolutionLabel: String
        get() = if (width > 0 && height > 0) "${width} × ${height}" else "HD"

    val isPortrait: Boolean
        get() = height >= width
}

data class WallpaperCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val remoteTag: String,
    val previewDrawableName: String,
    val accentColorHex: Long
)

data class AppSettings(
    val dataSourceMode: DataSourceMode = DataSourceMode.ALL,
    val imageQuality: ImageQuality = ImageQuality.ORIGINAL,
    val gridColumnsMode: GridColumnsMode = GridColumnsMode.AUTO,
    val highContrastCards: Boolean = false,
    val wifiOnlyFullRes: Boolean = false,
    val downloadCount: Int = 0
)

data class WallpaperFeedResult(
    val items: List<Wallpaper>,
    val hasMoreRemote: Boolean,
    val networkError: String? = null
)
