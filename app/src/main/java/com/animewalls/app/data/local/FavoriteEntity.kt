package com.animewalls.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.animewalls.app.domain.model.Wallpaper
import com.animewalls.app.domain.model.WallpaperSource

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val previewUrl: String,
    val fullUrl: String,
    val width: Int,
    val height: Int,
    val tagsJoined: String,
    val author: String,
    val source: String,
    val sourcePageUrl: String?,
    val drawableResName: String?,
    val accentHex: String,
    val score: Int,
    val savedAtEpochMs: Long
) {
    fun toDomain(): Wallpaper = Wallpaper(
        id = id,
        title = title,
        category = category,
        previewUrl = previewUrl,
        fullUrl = fullUrl,
        width = width,
        height = height,
        tags = if (tagsJoined.isBlank()) emptyList() else tagsJoined.split(","),
        author = author,
        source = runCatching { WallpaperSource.valueOf(source) }.getOrDefault(WallpaperSource.SAFEBOORU),
        sourcePageUrl = sourcePageUrl,
        drawableResName = drawableResName,
        accentHex = accentHex,
        score = score
    )

    companion object {
        fun fromDomain(wallpaper: Wallpaper, timestampMs: Long = System.currentTimeMillis()): FavoriteEntity =
            FavoriteEntity(
                id = wallpaper.id,
                title = wallpaper.title,
                category = wallpaper.category,
                previewUrl = wallpaper.previewUrl,
                fullUrl = wallpaper.fullUrl,
                width = wallpaper.width,
                height = wallpaper.height,
                tagsJoined = wallpaper.tags.joinToString(","),
                author = wallpaper.author,
                source = wallpaper.source.name,
                sourcePageUrl = wallpaper.sourcePageUrl,
                drawableResName = wallpaper.drawableResName,
                accentHex = wallpaper.accentHex,
                score = wallpaper.score,
                savedAtEpochMs = timestampMs
            )
    }
}
