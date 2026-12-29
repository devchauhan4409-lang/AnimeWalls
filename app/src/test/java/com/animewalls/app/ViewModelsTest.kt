package com.animewalls.app

import com.animewalls.app.data.local.CuratedCatalog
import com.animewalls.app.data.repository.WallpaperRepository
import com.animewalls.app.domain.model.AppSettings
import com.animewalls.app.domain.model.DataSourceMode
import com.animewalls.app.domain.model.GridColumnsMode
import com.animewalls.app.domain.model.ImageQuality
import com.animewalls.app.domain.model.Wallpaper
import com.animewalls.app.domain.model.WallpaperCategory
import com.animewalls.app.domain.model.WallpaperFeedResult
import com.animewalls.app.ui.screens.home.HomeViewModel
import com.animewalls.app.ui.screens.search.SearchViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun homeViewModel_handlesNetworkErrorAndRetryAndFavorites() = runTest {
        val fakeRepo = FakeWallpaperRepository().apply {
            nextError = "No internet connection"
        }
        val vm = HomeViewModel(fakeRepo)
        advanceUntilIdle()

        assertNotNull(vm.uiState.value.networkError)
        assertTrue(vm.uiState.value.wallpapers.isNotEmpty()) // curated fallback shown

        // Recover on retry
        fakeRepo.nextError = null
        vm.retry()
        advanceUntilIdle()
        assertNull(vm.uiState.value.networkError)

        // Toggle favorite
        val target = vm.uiState.value.wallpapers.first()
        vm.toggleFavorite(target)
        advanceUntilIdle()
        assertTrue(target.id in vm.uiState.value.favoriteIds)
    }

    @Test
    fun searchViewModel_filtersByQueryAndCategory() = runTest {
        val fakeRepo = FakeWallpaperRepository()
        val vm = SearchViewModel(fakeRepo)
        vm.submitQuery("sakura")
        advanceUntilIdle()

        assertTrue(vm.uiState.value.hasSearched)
        assertTrue(vm.uiState.value.results.any { it.title.contains("Sakura", ignoreCase = true) })
        assertEquals(null, vm.uiState.value.networkError)

        vm.clearQuery()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.results.isEmpty())
    }

    private class FakeWallpaperRepository : WallpaperRepository {
        private val curated = CuratedCatalog.curatedWallpapers("com.animewalls.app")
        private val favorites = MutableStateFlow<List<Wallpaper>>(emptyList())
        private val settings = MutableStateFlow(AppSettings())
        var nextError: String? = null

        override val categories: List<WallpaperCategory> = CuratedCatalog.categories
        override val settingsFlow: Flow<AppSettings> = settings

        override fun observeFavorites(): Flow<List<Wallpaper>> = favorites
        override fun observeFavoriteIds(): Flow<Set<String>> =
            favorites.map { list -> list.map { it.id }.toSet() }

        override suspend fun getFeed(categoryId: String, page: Int): WallpaperFeedResult {
            val filtered = if (categoryId == "all") curated else curated.filter {
                it.category.equals(categoryId, ignoreCase = true)
            }
            return WallpaperFeedResult(items = filtered, hasMoreRemote = false, networkError = nextError)
        }

        override suspend fun search(query: String, categoryId: String, page: Int): WallpaperFeedResult {
            val filtered = curated.filter {
                (categoryId == "all" || it.category.equals(categoryId, ignoreCase = true)) &&
                    (query.isBlank() || it.title.contains(query, ignoreCase = true) ||
                        it.tags.any { tag -> tag.contains(query, ignoreCase = true) })
            }
            return WallpaperFeedResult(items = filtered, hasMoreRemote = false, networkError = nextError)
        }

        override suspend fun getWallpaperById(id: String): Wallpaper? = curated.firstOrNull { it.id == id }

        override suspend fun toggleFavorite(wallpaper: Wallpaper): Boolean {
            val current = favorites.value.toMutableList()
            val existing = current.indexOfFirst { it.id == wallpaper.id }
            return if (existing >= 0) {
                current.removeAt(existing)
                favorites.value = current
                false
            } else {
                current.add(wallpaper)
                favorites.value = current
                true
            }
        }

        override suspend fun clearFavorites() {
            favorites.value = emptyList()
        }

        override suspend fun setDataSourceMode(mode: DataSourceMode) {
            settings.value = settings.value.copy(dataSourceMode = mode)
        }

        override suspend fun setImageQuality(quality: ImageQuality) {
            settings.value = settings.value.copy(imageQuality = quality)
        }

        override suspend fun setGridColumnsMode(mode: GridColumnsMode) {
            settings.value = settings.value.copy(gridColumnsMode = mode)
        }

        override suspend fun setHighContrastCards(enabled: Boolean) {
            settings.value = settings.value.copy(highContrastCards = enabled)
        }

        override suspend fun setWifiOnlyFullRes(enabled: Boolean) {
            settings.value = settings.value.copy(wifiOnlyFullRes = enabled)
        }

        override suspend fun incrementDownloadCount() {
            settings.value = settings.value.copy(downloadCount = settings.value.downloadCount + 1)
        }
    }
}
