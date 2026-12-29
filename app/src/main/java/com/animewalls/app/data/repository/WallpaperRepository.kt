package com.animewalls.app.data.repository

import com.animewalls.app.data.local.CuratedCatalog
import com.animewalls.app.data.local.FavoriteDao
import com.animewalls.app.data.local.FavoriteEntity
import com.animewalls.app.data.local.SettingsDataStore
import com.animewalls.app.data.remote.SafebooruApi
import com.animewalls.app.data.remote.SafebooruMapper
import com.animewalls.app.domain.model.AppSettings
import com.animewalls.app.domain.model.DataSourceMode
import com.animewalls.app.domain.model.GridColumnsMode
import com.animewalls.app.domain.model.ImageQuality
import com.animewalls.app.domain.model.Wallpaper
import com.animewalls.app.domain.model.WallpaperCategory
import com.animewalls.app.domain.model.WallpaperFeedResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

interface WallpaperRepository {
    val categories: List<WallpaperCategory>
    val settingsFlow: Flow<AppSettings>
    fun observeFavorites(): Flow<List<Wallpaper>>
    fun observeFavoriteIds(): Flow<Set<String>>

    suspend fun getFeed(categoryId: String, page: Int): WallpaperFeedResult
    suspend fun search(query: String, categoryId: String, page: Int): WallpaperFeedResult
    suspend fun getWallpaperById(id: String): Wallpaper?
    suspend fun toggleFavorite(wallpaper: Wallpaper): Boolean
    suspend fun clearFavorites()

    suspend fun setDataSourceMode(mode: DataSourceMode)
    suspend fun setImageQuality(quality: ImageQuality)
    suspend fun setGridColumnsMode(mode: GridColumnsMode)
    suspend fun setHighContrastCards(enabled: Boolean)
    suspend fun setWifiOnlyFullRes(enabled: Boolean)
    suspend fun incrementDownloadCount()
}

class DefaultWallpaperRepository(
    packageName: String,
    private val api: SafebooruApi,
    private val favoriteDao: FavoriteDao,
    private val settingsDataStore: SettingsDataStore
) : WallpaperRepository {

    override val categories: List<WallpaperCategory> = CuratedCatalog.categories
    override val settingsFlow: Flow<AppSettings> = settingsDataStore.settingsFlow

    private val curatedList: List<Wallpaper> = CuratedCatalog.curatedWallpapers(packageName)
    private val wallpaperCache = ConcurrentHashMap<String, Wallpaper>().apply {
        curatedList.forEach { put(it.id, it) }
    }

    override fun observeFavorites(): Flow<List<Wallpaper>> =
        favoriteDao.observeAll().map { entities ->
            entities.map { entity ->
                val domain = entity.toDomain()
                wallpaperCache[domain.id] = domain
                domain
            }
        }

    override fun observeFavoriteIds(): Flow<Set<String>> =
        favoriteDao.observeAllIds().map { it.toSet() }

    override suspend fun getFeed(categoryId: String, page: Int): WallpaperFeedResult {
        val settings = settingsFlow.first()
        val category = CuratedCatalog.categoryById(categoryId)
        val curatedMatches = if (page == 0 && settings.dataSourceMode != DataSourceMode.SAFEBOORU_ONLY) {
            filterCurated(query = "", categoryId = category.id)
        } else {
            emptyList()
        }

        if (settings.dataSourceMode == DataSourceMode.CURATED_ONLY) {
            return WallpaperFeedResult(
                items = curatedMatches,
                hasMoreRemote = false,
                networkError = null
            )
        }

        return fetchRemoteWithFallback(
            tags = "${category.remoteTag} rating:general",
            preferredCategory = category.title,
            page = page,
            curatedItems = curatedMatches
        )
    }

    override suspend fun search(query: String, categoryId: String, page: Int): WallpaperFeedResult {
        val settings = settingsFlow.first()
        val category = CuratedCatalog.categoryById(categoryId)
        val curatedMatches = if (page == 0 && settings.dataSourceMode != DataSourceMode.SAFEBOORU_ONLY) {
            filterCurated(query = query, categoryId = category.id)
        } else {
            emptyList()
        }

        if (settings.dataSourceMode == DataSourceMode.CURATED_ONLY) {
            return WallpaperFeedResult(
                items = curatedMatches,
                hasMoreRemote = false,
                networkError = null
            )
        }

        val sanitized = SafebooruMapper.sanitizeSearchQuery(query)
        val remoteTags = buildString {
            if (sanitized.isNotBlank()) {
                append(sanitized)
            } else {
                append(category.remoteTag)
            }
            if (sanitized.isNotBlank() && category.id != "all") {
                val catTag = category.remoteTag.substringBefore(' ')
                if (!sanitized.contains(catTag)) {
                    append(' ')
                    append(catTag)
                }
            }
            append(" rating:general")
        }

        return fetchRemoteWithFallback(
            tags = remoteTags,
            preferredCategory = if (category.id == "all") null else category.title,
            page = page,
            curatedItems = curatedMatches
        )
    }

    private suspend fun fetchRemoteWithFallback(
        tags: String,
        preferredCategory: String?,
        page: Int,
        curatedItems: List<Wallpaper>
    ): WallpaperFeedResult = withContext(Dispatchers.IO) {
        try {
            val responseBody = api.fetchPostsRaw(
                tags = tags,
                limit = PAGE_SIZE,
                pageIndex = page
            )
            val rawString = responseBody.use { it.string() }
            val dtos = SafebooruMapper.parsePostsJson(rawString)
            val mapped = dtos
                .mapNotNull { SafebooruMapper.toWallpaperOrNull(it, preferredCategory) }
                .distinctBy { it.id }

            mapped.forEach { wallpaperCache[it.id] = it }

            WallpaperFeedResult(
                items = (curatedItems + mapped).distinctBy { it.id },
                hasMoreRemote = dtos.size >= PAGE_SIZE,
                networkError = null
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (io: IOException) {
            WallpaperFeedResult(
                items = curatedItems,
                hasMoreRemote = false,
                networkError = "Unable to reach wallpaper server. Check your connection and try again."
            )
        } catch (t: Throwable) {
            WallpaperFeedResult(
                items = curatedItems,
                hasMoreRemote = false,
                networkError = t.localizedMessage ?: "Failed to load online wallpapers."
            )
        }
    }

    private fun filterCurated(query: String, categoryId: String): List<Wallpaper> {
        val byCategory = if (categoryId.equals("all", ignoreCase = true)) {
            curatedList
        } else {
            curatedList.filter { it.category.equals(categoryId, ignoreCase = true) }
        }
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) return byCategory
        val terms = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }
        return byCategory.filter { item ->
            val searchable = buildString {
                append(item.title.lowercase())
                append(' ')
                append(item.category.lowercase())
                append(' ')
                append(item.tags.joinToString(" ").lowercase())
                append(' ')
                append(item.author.lowercase())
            }
            terms.all { searchable.contains(it) }
        }
    }

    override suspend fun getWallpaperById(id: String): Wallpaper? {
        wallpaperCache[id]?.let { return it }
        return favoriteDao.getById(id)?.toDomain()?.also { wallpaperCache[it.id] = it }
    }

    override suspend fun toggleFavorite(wallpaper: Wallpaper): Boolean {
        wallpaperCache[wallpaper.id] = wallpaper
        val existing = favoriteDao.getById(wallpaper.id)
        return if (existing != null) {
            favoriteDao.deleteById(wallpaper.id)
            false
        } else {
            favoriteDao.upsert(FavoriteEntity.fromDomain(wallpaper))
            true
        }
    }

    override suspend fun clearFavorites() {
        favoriteDao.clearAll()
    }

    override suspend fun setDataSourceMode(mode: DataSourceMode) = settingsDataStore.setDataSourceMode(mode)
    override suspend fun setImageQuality(quality: ImageQuality) = settingsDataStore.setImageQuality(quality)
    override suspend fun setGridColumnsMode(mode: GridColumnsMode) = settingsDataStore.setGridColumnsMode(mode)
    override suspend fun setHighContrastCards(enabled: Boolean) = settingsDataStore.setHighContrastCards(enabled)
    override suspend fun setWifiOnlyFullRes(enabled: Boolean) = settingsDataStore.setWifiOnlyFullRes(enabled)
    override suspend fun incrementDownloadCount() = settingsDataStore.incrementDownloadCount()

    companion object {
        const val PAGE_SIZE = 24
    }
}
