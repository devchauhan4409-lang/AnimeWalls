# AnimeWalls

A modern, dark-themed Android anime wallpaper app built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **MVVM architecture**.

## Visual Design

- **Obsidian black & deep purple cosmic palette** with ambient radial glow backdrop.
- **Rounded glassmorphic wallpaper cards** with smooth press-scale feedback, shimmer loading placeholders, and spring-animated favorite hearts.
- **Adaptive navigation**: Floating glass bottom navigation bar on phones, automatically switching to a `NavigationRail` and expanded multi-column grid on tablets and foldables (`WindowWidthSizeClass`).

## Screens

1. **Home** — Branded header, featured spotlight carousel, category filter chips, pull-to-refresh, infinite pagination, and offline/network error banner with retry.
2. **Categories (Explore)** — Visual category cards (`Cyberpunk`, `Fantasy`, `Scenery`, `Night`, `Action`, `Mecha`, `Nature`) with animated drill-down wallpaper grids.
3. **Search** — Debounced search across titles, tags, and categories with trending tags, category filter chips, loading skeletons, and empty/error states.
4. **Full-Screen Preview** — Edge-to-edge pinch-to-zoom & double-tap zoom viewer, tap-to-hide overlays, Favorite toggle, MediaStore Download, Set Wallpaper sheet (`Home`, `Lock`, `Both`), and Android Share sheet.
5. **Favorites (Saved)** — Offline-persistent Room database collection with live updates and clear-all confirmation dialog.
6. **Settings** — DataStore-backed preferences (`Content Source`, `Image Quality`, `Grid Columns`, `Wi-Fi Only Full Resolution`, `Luminous Card Borders`), real Coil cache size + Clear Cache action, Favorites reset, download counter, and image source attribution.

## Image Sources

- **Bundled Original Art (`AnimeWalls Studio`)**: 8 original high-resolution 9:16 portrait wallpapers included offline in `res/drawable-nodpi/`.
- **Live Feed (`Safebooru`)**: Strictly general-rated (`rating:general`) SFW anime artwork fetched from `https://safebooru.org/` with tag sanitization and artist/source attribution.

## Build & Test

Requirements: JDK 17+, Android SDK 35 (`compileSdk 35`, `minSdk 26`).

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build release APK (R8 minified, debug-signed for easy sideloading)
./gradlew assembleRelease
```

APKs are generated at:
- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release.apk`

## Project Structure

```text
app/src/main/java/com/animewalls/app/
├── AnimeWallsApp.kt
├── MainActivity.kt
├── data/
│   ├── local/        # CuratedCatalog, Room DB (FavoriteEntity/Dao), SettingsDataStore
│   ├── remote/       # SafebooruApi, SafebooruDto, SafebooruMapper
│   └── repository/   # WallpaperRepository & DefaultWallpaperRepository
├── domain/
│   └── model/        # Wallpaper, WallpaperCategory, AppSettings, enums
├── ui/
│   ├── components/   # CosmicBackdrop, WallpaperCard, ShimmerBox, NavBar, StateViews
│   ├── navigation/   # TopLevelDestination, AppRoutes
│   ├── screens/      # home, categories, search, preview, favorites, settings
│   ├── theme/        # Color, Type, Theme
│   └── AnimeWallsRoot.kt
└── util/             # AppContainer, WallpaperDownloader, WallpaperSetter
```
