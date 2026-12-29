package com.animewalls.app.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.animewalls.app.ui.components.AnimeWallsNavigationRail
import com.animewalls.app.ui.components.CosmicBackdrop
import com.animewalls.app.ui.components.FloatingBottomNavBar
import com.animewalls.app.ui.navigation.AppRoutes
import com.animewalls.app.ui.navigation.TopLevelDestination
import com.animewalls.app.ui.screens.categories.CategoriesScreen
import com.animewalls.app.ui.screens.categories.CategoriesViewModel
import com.animewalls.app.ui.screens.favorites.FavoritesScreen
import com.animewalls.app.ui.screens.favorites.FavoritesViewModel
import com.animewalls.app.ui.screens.home.HomeScreen
import com.animewalls.app.ui.screens.home.HomeViewModel
import com.animewalls.app.ui.screens.preview.PreviewScreen
import com.animewalls.app.ui.screens.preview.PreviewViewModel
import com.animewalls.app.ui.screens.search.SearchScreen
import com.animewalls.app.ui.screens.search.SearchViewModel
import com.animewalls.app.ui.screens.settings.SettingsScreen
import com.animewalls.app.ui.screens.settings.SettingsViewModel
import com.animewalls.app.util.AppContainer

@Composable
fun AnimeWallsRoot(
    container: AppContainer,
    widthSizeClass: WindowWidthSizeClass
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val useNavRail = widthSizeClass != WindowWidthSizeClass.Compact
    val defaultColumns = when (widthSizeClass) {
        WindowWidthSizeClass.Compact -> 2
        WindowWidthSizeClass.Medium -> 3
        WindowWidthSizeClass.Expanded -> 4
        else -> 2
    }
    val bottomBarSpace = if (useNavRail) 16.dp else 94.dp

    val topLevelRoutes = TopLevelDestination.entries.map { it.route }.toSet()
    val showNavigationChrome = currentRoute in topLevelRoutes

    val navigateToTab: (TopLevelDestination) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openPreview: (String) -> Unit = { id ->
        navController.navigate(AppRoutes.preview(id))
    }

    CosmicBackdrop {
        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail && showNavigationChrome) {
                AnimeWallsNavigationRail(
                    currentRoute = currentRoute,
                    onSelect = navigateToTab
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = TopLevelDestination.HOME.route,
                    enterTransition = { fadeIn(animationSpec = tween(220)) },
                    exitTransition = { fadeOut(animationSpec = tween(180)) }
                ) {
                    composable(TopLevelDestination.HOME.route) {
                        val vm: HomeViewModel = viewModel(
                            factory = HomeViewModel.factory(container.wallpaperRepository)
                        )
                        val state by vm.uiState.collectAsStateWithLifecycle()
                        HomeScreen(
                            uiState = state,
                            defaultColumns = defaultColumns,
                            bottomContentPadding = bottomBarSpace,
                            onSelectCategory = vm::selectCategory,
                            onRefresh = vm::refresh,
                            onRetry = vm::retry,
                            onLoadMore = vm::loadMore,
                            onWallpaperClick = { openPreview(it.id) },
                            onToggleFavorite = vm::toggleFavorite
                        )
                    }

                    composable(TopLevelDestination.CATEGORIES.route) {
                        val vm: CategoriesViewModel = viewModel(
                            factory = CategoriesViewModel.factory(container.wallpaperRepository)
                        )
                        val state by vm.uiState.collectAsStateWithLifecycle()
                        CategoriesScreen(
                            uiState = state,
                            defaultColumns = defaultColumns,
                            bottomContentPadding = bottomBarSpace,
                            onOpenCategory = vm::openCategory,
                            onCloseCategory = vm::closeCategory,
                            onRetry = vm::retry,
                            onLoadMore = vm::loadMore,
                            onWallpaperClick = { openPreview(it.id) },
                            onToggleFavorite = vm::toggleFavorite
                        )
                    }

                    composable(TopLevelDestination.SEARCH.route) {
                        val vm: SearchViewModel = viewModel(
                            factory = SearchViewModel.factory(container.wallpaperRepository)
                        )
                        val state by vm.uiState.collectAsStateWithLifecycle()
                        SearchScreen(
                            uiState = state,
                            trendingTags = vm.trendingTags,
                            defaultColumns = defaultColumns,
                            bottomContentPadding = bottomBarSpace,
                            onQueryChange = vm::onQueryChange,
                            onSubmitQuery = vm::submitQuery,
                            onSelectCategory = vm::selectCategory,
                            onClear = vm::clearQuery,
                            onRetry = vm::retry,
                            onLoadMore = vm::loadMore,
                            onWallpaperClick = { openPreview(it.id) },
                            onToggleFavorite = vm::toggleFavorite
                        )
                    }

                    composable(TopLevelDestination.FAVORITES.route) {
                        val vm: FavoritesViewModel = viewModel(
                            factory = FavoritesViewModel.factory(container.wallpaperRepository)
                        )
                        val state by vm.uiState.collectAsStateWithLifecycle()
                        FavoritesScreen(
                            uiState = state,
                            defaultColumns = defaultColumns,
                            bottomContentPadding = bottomBarSpace,
                            onWallpaperClick = { openPreview(it.id) },
                            onRemoveFavorite = vm::removeFavorite,
                            onRequestClearAll = vm::requestClearAll,
                            onDismissClearAll = vm::dismissClearAll,
                            onConfirmClearAll = vm::confirmClearAll,
                            onExploreHome = { navigateToTab(TopLevelDestination.HOME) }
                        )
                    }

                    composable(TopLevelDestination.SETTINGS.route) {
                        val vm: SettingsViewModel = viewModel(
                            factory = SettingsViewModel.factory(
                                repository = container.wallpaperRepository,
                                getCacheSizeBytes = container::getCacheSizeBytes,
                                clearCache = container::clearImageCache
                            )
                        )
                        val state by vm.uiState.collectAsStateWithLifecycle()
                        SettingsScreen(
                            uiState = state,
                            messages = vm.messages,
                            bottomContentPadding = bottomBarSpace,
                            onSelectDataSource = vm::setDataSourceMode,
                            onSelectQuality = vm::setImageQuality,
                            onSelectGridColumns = vm::setGridColumnsMode,
                            onToggleHighContrast = vm::setHighContrastCards,
                            onToggleWifiOnly = vm::setWifiOnlyFullRes,
                            onClearCache = vm::clearImageCache,
                            onRequestResetFavorites = vm::openResetFavoritesDialog,
                            onDismissResetFavorites = vm::dismissResetFavoritesDialog,
                            onConfirmResetFavorites = vm::confirmResetFavorites,
                            onRefreshCacheSize = vm::refreshCacheSize
                        )
                    }

                    composable(
                        route = AppRoutes.PREVIEW,
                        arguments = listOf(navArgument("wallpaperId") { type = NavType.StringType }),
                        enterTransition = {
                            slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.Up,
                                animationSpec = tween(280)
                            ) + fadeIn(tween(240))
                        },
                        exitTransition = {
                            slideOutOfContainer(
                                AnimatedContentTransitionScope.SlideDirection.Down,
                                animationSpec = tween(240)
                            ) + fadeOut(tween(200))
                        }
                    ) { entry ->
                        val wallpaperId = entry.arguments?.getString("wallpaperId").orEmpty()
                        val vm: PreviewViewModel = viewModel(
                            key = "preview_$wallpaperId",
                            factory = PreviewViewModel.factory(
                                wallpaperId = wallpaperId,
                                repository = container.wallpaperRepository,
                                downloader = container.wallpaperDownloader,
                                setter = container.wallpaperSetter,
                                isOnUnmeteredWifi = container::isOnUnmeteredWifi
                            )
                        )
                        val state by vm.uiState.collectAsStateWithLifecycle()
                        PreviewScreen(
                            uiState = state,
                            messages = vm.messages,
                            onBack = { navController.popBackStack() },
                            onToggleFavorite = vm::toggleFavorite,
                            onDownload = vm::downloadWallpaper,
                            onOpenSetSheet = vm::openSetSheet,
                            onDismissSetSheet = vm::dismissSetSheet,
                            onApplyTarget = vm::applyAsWallpaper
                        )
                    }
                }

                if (!useNavRail && showNavigationChrome) {
                    FloatingBottomNavBar(
                        currentRoute = currentRoute,
                        onSelect = navigateToTab,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}
