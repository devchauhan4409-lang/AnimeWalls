package com.animewalls.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.animewalls.app.data.repository.WallpaperRepository
import com.animewalls.app.domain.model.AppSettings
import com.animewalls.app.domain.model.Wallpaper
import com.animewalls.app.domain.model.WallpaperCategory
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val categories: List<WallpaperCategory> = emptyList(),
    val selectedCategoryId: String = "all",
    val wallpapers: List<Wallpaper> = emptyList(),
    val featured: List<Wallpaper> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val settings: AppSettings = AppSettings(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val networkError: String? = null,
    val currentPage: Int = 0
)

class HomeViewModel(
    private val repository: WallpaperRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(categories = repository.categories)
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var lastDataSourceMode = _uiState.value.settings.dataSourceMode

    init {
        viewModelScope.launch {
            repository.observeFavoriteIds().collect { ids ->
                _uiState.update { it.copy(favoriteIds = ids) }
            }
        }
        viewModelScope.launch {
            repository.settingsFlow.collect { newSettings ->
                val modeChanged = newSettings.dataSourceMode != lastDataSourceMode
                lastDataSourceMode = newSettings.dataSourceMode
                _uiState.update { it.copy(settings = newSettings) }
                if (modeChanged) {
                    loadFeed(categoryId = _uiState.value.selectedCategoryId, reset = true)
                }
            }
        }
        loadFeed(categoryId = "all", reset = true)
    }

    fun selectCategory(categoryId: String) {
        if (_uiState.value.selectedCategoryId == categoryId && _uiState.value.wallpapers.isNotEmpty()) return
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
        loadFeed(categoryId = categoryId, reset = true)
    }

    fun refresh() {
        loadFeed(categoryId = _uiState.value.selectedCategoryId, reset = true, isPullRefresh = true)
    }

    fun retry() {
        loadFeed(categoryId = _uiState.value.selectedCategoryId, reset = true)
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || !state.hasMore) return
        val nextPage = state.currentPage + 1
        _uiState.update { it.copy(isLoadingMore = true, networkError = null) }
        viewModelScope.launch {
            val result = repository.getFeed(state.selectedCategoryId, nextPage)
            _uiState.update { current ->
                val merged = (current.wallpapers + result.items).distinctBy { it.id }
                current.copy(
                    wallpapers = merged,
                    currentPage = if (result.networkError == null) nextPage else current.currentPage,
                    hasMore = result.hasMoreRemote,
                    isLoadingMore = false,
                    networkError = result.networkError
                )
            }
        }
    }

    fun toggleFavorite(wallpaper: Wallpaper) {
        viewModelScope.launch {
            repository.toggleFavorite(wallpaper)
        }
    }

    private fun loadFeed(
        categoryId: String,
        reset: Boolean,
        isPullRefresh: Boolean = false
    ) {
        loadJob?.cancel()
        _uiState.update {
            it.copy(
                isLoading = reset && !isPullRefresh && it.wallpapers.isEmpty(),
                isRefreshing = isPullRefresh,
                networkError = null,
                currentPage = if (reset) 0 else it.currentPage
            )
        }
        loadJob = viewModelScope.launch {
            val result = repository.getFeed(categoryId = categoryId, page = 0)
            _uiState.update { current ->
                val featuredItems = if (categoryId == "all" && current.featured.isEmpty()) {
                    result.items.take(5)
                } else if (categoryId == "all" && result.items.isNotEmpty()) {
                    result.items.take(5)
                } else {
                    current.featured
                }
                current.copy(
                    wallpapers = result.items,
                    featured = featuredItems,
                    hasMore = result.hasMoreRemote,
                    isLoading = false,
                    isRefreshing = false,
                    isLoadingMore = false,
                    networkError = result.networkError,
                    currentPage = 0
                )
            }
        }
    }

    companion object {
        fun factory(repository: WallpaperRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    HomeViewModel(repository) as T
            }
    }
}
