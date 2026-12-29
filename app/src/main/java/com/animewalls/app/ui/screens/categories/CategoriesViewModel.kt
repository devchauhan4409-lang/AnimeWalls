package com.animewalls.app.ui.screens.categories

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

data class CategoriesUiState(
    val categories: List<WallpaperCategory> = emptyList(),
    val selectedCategory: WallpaperCategory? = null,
    val wallpapers: List<Wallpaper> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val settings: AppSettings = AppSettings(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val networkError: String? = null,
    val page: Int = 0
)

class CategoriesViewModel(
    private val repository: WallpaperRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CategoriesUiState(
            categories = repository.categories.filter { it.id != "all" }
        )
    )
    val uiState: StateFlow<CategoriesUiState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null

    init {
        viewModelScope.launch {
            repository.observeFavoriteIds().collect { ids ->
                _uiState.update { it.copy(favoriteIds = ids) }
            }
        }
        viewModelScope.launch {
            repository.settingsFlow.collect { s ->
                _uiState.update { it.copy(settings = s) }
            }
        }
    }

    fun openCategory(category: WallpaperCategory) {
        fetchJob?.cancel()
        _uiState.update {
            it.copy(
                selectedCategory = category,
                wallpapers = emptyList(),
                isLoading = true,
                networkError = null,
                page = 0,
                hasMore = false
            )
        }
        fetchJob = viewModelScope.launch {
            val result = repository.getFeed(category.id, 0)
            _uiState.update {
                it.copy(
                    wallpapers = result.items,
                    hasMore = result.hasMoreRemote,
                    isLoading = false,
                    networkError = result.networkError
                )
            }
        }
    }

    fun closeCategory() {
        fetchJob?.cancel()
        _uiState.update {
            it.copy(
                selectedCategory = null,
                wallpapers = emptyList(),
                isLoading = false,
                networkError = null
            )
        }
    }

    fun retry() {
        _uiState.value.selectedCategory?.let { openCategory(it) }
    }

    fun loadMore() {
        val state = _uiState.value
        val category = state.selectedCategory ?: return
        if (state.isLoading || state.isLoadingMore || !state.hasMore) return
        val nextPage = state.page + 1
        _uiState.update { it.copy(isLoadingMore = true) }
        viewModelScope.launch {
            val result = repository.getFeed(category.id, nextPage)
            _uiState.update { current ->
                current.copy(
                    wallpapers = (current.wallpapers + result.items).distinctBy { it.id },
                    page = if (result.networkError == null) nextPage else current.page,
                    hasMore = result.hasMoreRemote,
                    isLoadingMore = false,
                    networkError = result.networkError
                )
            }
        }
    }

    fun toggleFavorite(wallpaper: Wallpaper) {
        viewModelScope.launch { repository.toggleFavorite(wallpaper) }
    }

    companion object {
        fun factory(repository: WallpaperRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    CategoriesViewModel(repository) as T
            }
    }
}
