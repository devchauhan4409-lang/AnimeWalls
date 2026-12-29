package com.animewalls.app.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.animewalls.app.data.repository.WallpaperRepository
import com.animewalls.app.domain.model.AppSettings
import com.animewalls.app.domain.model.Wallpaper
import com.animewalls.app.domain.model.WallpaperCategory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val categories: List<WallpaperCategory> = emptyList(),
    val selectedCategoryId: String = "all",
    val results: List<Wallpaper> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val settings: AppSettings = AppSettings(),
    val hasSearched: Boolean = false,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val networkError: String? = null,
    val page: Int = 0
)

class SearchViewModel(
    private val repository: WallpaperRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SearchUiState(categories = repository.categories)
    )
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    val trendingTags: List<String> = listOf(
        "sakura", "cyberpunk", "moon", "aurora", "samurai", "mecha", "rain", "sunset", "fantasy", "stars"
    )

    private var searchJob: Job? = null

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

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        scheduleSearch(debounceMs = 420L)
    }

    fun submitQuery(customQuery: String? = null) {
        if (customQuery != null) {
            _uiState.update { it.copy(query = customQuery) }
        }
        scheduleSearch(debounceMs = 0L)
    }

    fun selectCategory(categoryId: String) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
        if (_uiState.value.query.isNotBlank() || categoryId != "all") {
            scheduleSearch(debounceMs = 0L)
        }
    }

    fun clearQuery() {
        searchJob?.cancel()
        _uiState.update {
            it.copy(
                query = "",
                selectedCategoryId = "all",
                results = emptyList(),
                hasSearched = false,
                isLoading = false,
                hasMore = false,
                networkError = null,
                page = 0
            )
        }
    }

    fun retry() = scheduleSearch(debounceMs = 0L)

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || !state.hasMore) return
        val nextPage = state.page + 1
        _uiState.update { it.copy(isLoadingMore = true) }
        viewModelScope.launch {
            val res = repository.search(state.query, state.selectedCategoryId, nextPage)
            _uiState.update { current ->
                current.copy(
                    results = (current.results + res.items).distinctBy { it.id },
                    page = if (res.networkError == null) nextPage else current.page,
                    hasMore = res.hasMoreRemote,
                    isLoadingMore = false,
                    networkError = res.networkError
                )
            }
        }
    }

    fun toggleFavorite(wallpaper: Wallpaper) {
        viewModelScope.launch { repository.toggleFavorite(wallpaper) }
    }

    private fun scheduleSearch(debounceMs: Long) {
        searchJob?.cancel()
        val querySnapshot = _uiState.value.query
        val categorySnapshot = _uiState.value.selectedCategoryId

        if (querySnapshot.isBlank() && categorySnapshot == "all") {
            _uiState.update {
                it.copy(results = emptyList(), hasSearched = false, isLoading = false, networkError = null)
            }
            return
        }

        searchJob = viewModelScope.launch {
            if (debounceMs > 0) delay(debounceMs)
            _uiState.update { it.copy(isLoading = true, hasSearched = true, networkError = null, page = 0) }
            val result = repository.search(querySnapshot, categorySnapshot, 0)
            _uiState.update {
                it.copy(
                    results = result.items,
                    hasMore = result.hasMoreRemote,
                    isLoading = false,
                    networkError = result.networkError,
                    page = 0
                )
            }
        }
    }

    companion object {
        fun factory(repository: WallpaperRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    SearchViewModel(repository) as T
            }
    }
}
