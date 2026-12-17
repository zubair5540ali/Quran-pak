package com.example.ui.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.catalog.RecitersCatalog
import com.example.data.local.AppLanguage
import com.example.data.local.AppThemeMode
import com.example.data.local.FavoriteEntity
import com.example.ui.AppViewModel
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.localizedStrings
import com.example.ui.screens.AsmaDetailScreen
import com.example.ui.screens.AsmaUlHusnaScreen
import com.example.ui.screens.AudioPlayerFullScreen
import com.example.ui.screens.BookmarksAndNotesScreen
import com.example.ui.screens.BooksHubScreen
import com.example.ui.screens.DuasAzkarScreen
import com.example.ui.screens.HadithCollectionDetailScreen
import com.example.ui.screens.HadithReaderScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IslamicAudioLibraryScreen
import com.example.ui.screens.OfflineDownloadsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QiblaCompassScreen
import com.example.ui.screens.QuranLibraryScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.screens.ReciterDetailScreen
import com.example.ui.screens.RecitersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SukoonScreen
import com.example.ui.screens.TasbeehScreen
import com.example.ui.theme.QuranAndHadithTheme

private data class TopLevelDestination(
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun QuranHadithRoot(viewModel: AppViewModel) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val cachedAyahCount by viewModel.cachedAyahCount.collectAsStateWithLifecycle()
    val quranDownloadProgress by viewModel.quranDownloadProgress.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val lastProgress by viewModel.lastReadingProgress.collectAsStateWithLifecycle()
    val readingHistory by viewModel.readingHistory.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val tasbeehState by viewModel.tasbeehState.collectAsStateWithLifecycle()
    val tasbeehHistory by viewModel.tasbeehHistory.collectAsStateWithLifecycle()
    val duaCompletionsToday by viewModel.duaCompletionsToday.collectAsStateWithLifecycle()
    val playbackHistory by viewModel.playbackHistory.collectAsStateWithLifecycle()
    val downloadedAudio by viewModel.downloadedAudio.collectAsStateWithLifecycle()
    val downloadingIds by viewModel.audioDownloadingIds.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val isDarkTheme = when (prefs.themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val layoutDirection = if (prefs.language == AppLanguage.URDU) LayoutDirection.Rtl else LayoutDirection.Ltr
    val strings = remember(prefs.language) { localizedStrings(prefs.language) }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    val topLevelDestinations = remember(strings) {
        listOf(
            TopLevelDestination(
                route = AppRoute.Home,
                label = strings.navHome,
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                testTag = "nav_home"
            ),
            TopLevelDestination(
                route = AppRoute.QuranLibrary,
                label = strings.navQuran,
                selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
                unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
                testTag = "nav_quran"
            ),
            TopLevelDestination(
                route = AppRoute.Reciters,
                label = strings.navReciters,
                selectedIcon = Icons.Filled.Headphones,
                unselectedIcon = Icons.Outlined.Headphones,
                testTag = "nav_reciters"
            ),
            TopLevelDestination(
                route = AppRoute.BooksHub,
                label = strings.navBooks,
                selectedIcon = Icons.AutoMirrored.Filled.LibraryBooks,
                unselectedIcon = Icons.AutoMirrored.Outlined.LibraryBooks,
                testTag = "nav_books"
            ),
            TopLevelDestination(
                route = AppRoute.Settings,
                label = strings.navSettings,
                selectedIcon = Icons.Filled.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                testTag = "nav_settings"
            )
        )
    }

    val showTopLevelNav = currentDestination != null && topLevelDestinations.any {
        currentDestination.hasRoute(it.route::class)
    }
    val hideMiniPlayer = currentDestination?.hasRoute(AppRoute.Splash::class) == true ||
        currentDestination?.hasRoute(AppRoute.Onboarding::class) == true ||
        currentDestination?.hasRoute(AppRoute.AudioPlayer::class) == true

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        QuranAndHadithTheme(darkTheme = isDarkTheme) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 600.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        Column {
                            if (!hideMiniPlayer) {
                                MiniAudioPlayerBar(
                                    state = audioState,
                                    onTogglePlayPause = viewModel.audioController::togglePlayPause,
                                    onNext = {
                                        if (audioState.hasAyahSync) viewModel.audioController.nextAyah()
                                        else viewModel.audioController.nextSurah()
                                    },
                                    onOpenFullPlayer = { navController.navigate(AppRoute.AudioPlayer) },
                                    onDismissError = viewModel.audioController::dismissError
                                )
                            }
                            if (showTopLevelNav && !useNavigationRail) {
                                NavigationBar {
                                    topLevelDestinations.forEach { dest ->
                                        val selected = currentDestination?.hasRoute(dest.route::class) == true
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = {
                                                navController.navigate(dest.route) {
                                                    popUpTo(AppRoute.Home) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = dest.label
                                                )
                                            },
                                            label = { Text(dest.label) },
                                            modifier = Modifier.testTag(dest.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (showTopLevelNav && useNavigationRail) {
                            NavigationRail(modifier = Modifier.fillMaxHeight()) {
                                topLevelDestinations.forEach { dest ->
                                    val selected = currentDestination?.hasRoute(dest.route::class) == true
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(dest.route) {
                                                popUpTo(AppRoute.Home) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = { Text(dest.label) },
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            NavHost(
                                navController = navController,
                                startDestination = AppRoute.Splash
                            ) {
                                composable<AppRoute.Splash> {
                                    SplashScreen(
                                        onboardingCompleted = prefs.onboardingCompleted,
                                        onNavigateToHome = {
                                            navController.navigate(AppRoute.Home) {
                                                popUpTo(AppRoute.Splash) { inclusive = true }
                                            }
                                        },
                                        onNavigateToOnboarding = {
                                            navController.navigate(AppRoute.Onboarding) {
                                                popUpTo(AppRoute.Splash) { inclusive = true }
                                            }
                                        }
                                    )
                                }

                                composable<AppRoute.Onboarding> {
                                    OnboardingScreen(
                                        selectedLanguage = prefs.language,
                                        onSelectLanguage = viewModel::setLanguage,
                                        onLocationGranted = viewModel::refreshDeviceLocation,
                                        onFinish = {
                                            viewModel.completeOnboarding()
                                            navController.navigate(AppRoute.Home) {
                                                popUpTo(AppRoute.Onboarding) { inclusive = true }
                                            }
                                        }
                                    )
                                }

                                composable<AppRoute.Home> {
                                    HomeScreen(
                                        strings = strings,
                                        prefs = prefs,
                                        lastProgress = lastProgress,
                                        playbackHistory = playbackHistory,
                                        bookmarks = bookmarks,
                                        favorites = favorites,
                                        onOpenQuranReader = { s, a ->
                                            navController.navigate(AppRoute.QuranReader(s, a))
                                        },
                                        onOpenPrayerTimes = { navController.navigate(AppRoute.PrayerTimes) },
                                        onOpenQibla = { navController.navigate(AppRoute.QiblaCompass) },
                                        onOpenSukoon = { navController.navigate(AppRoute.Sukoon) },
                                        onOpenDuas = { navController.navigate(AppRoute.DuasAzkar) },
                                        onOpenNames99 = { navController.navigate(AppRoute.AsmaUlHusna) },
                                        onOpenTasbeeh = { navController.navigate(AppRoute.Tasbeeh) },
                                        onOpenReciter = { id -> navController.navigate(AppRoute.ReciterDetail(id)) },
                                        onPlaySurah = { surahNum, reciter ->
                                            viewModel.playSurah(surahNum, 1, reciter)
                                        },
                                        onOpenHadithReader = { colId, ch ->
                                            navController.navigate(AppRoute.HadithReader(colId, ch))
                                        },
                                        onOpenBookmarksNotes = { navController.navigate(AppRoute.BookmarksNotes) },
                                        onOpenOfflineDownloads = { navController.navigate(AppRoute.OfflineDownloads) }
                                    )
                                }

                                composable<AppRoute.QuranLibrary> {
                                    QuranLibraryScreen(
                                        surahs = surahs,
                                        cachedAyahCount = cachedAyahCount,
                                        downloadProgress = quranDownloadProgress,
                                        onSearchAyahs = viewModel.quranRepo::searchAyahs,
                                        onRecordSearch = { q -> viewModel.recordSearch(q, "QURAN") },
                                        onOpenSurah = { s, a, juz ->
                                            navController.navigate(AppRoute.QuranReader(s, a, juz))
                                        },
                                        onOpenBookmarksNotes = { navController.navigate(AppRoute.BookmarksNotes) },
                                        onOpenOfflineDownloads = { navController.navigate(AppRoute.OfflineDownloads) }
                                    )
                                }

                                composable<AppRoute.QuranReader> { entry ->
                                    val args = entry.toRoute<AppRoute.QuranReader>()
                                    val ayahs by viewModel.quranRepo.observeAyahsBySurah(args.surahNumber)
                                        .collectAsStateWithLifecycle(initialValue = emptyList())
                                    val surahNotes by viewModel.libraryRepo.observeNotesForSurah(args.surahNumber)
                                        .collectAsStateWithLifecycle(initialValue = emptyList())

                                    QuranReaderScreen(
                                        surahNumber = args.surahNumber,
                                        scrollToAyah = args.scrollToAyah,
                                        ayahs = ayahs,
                                        prefs = prefs,
                                        bookmarks = bookmarks,
                                        favorites = favorites,
                                        notes = surahNotes,
                                        audioState = audioState,
                                        onLoadSurah = viewModel::loadSurah,
                                        onSaveProgress = viewModel::saveReadingProgress,
                                        onPlayFromAyah = { s, a -> viewModel.playSurah(s, a) },
                                        onToggleBookmark = viewModel::toggleBookmarkAyah,
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onSaveNote = viewModel::saveNote,
                                        onShareAyah = viewModel::shareText,
                                        onUpdateFontSize = viewModel::setArabicFontSize,
                                        onUpdateTranslations = viewModel::setTranslationVisibility,
                                        onNavigateToSurah = { nextS ->
                                            navController.navigate(AppRoute.QuranReader(nextS, 1)) {
                                                popUpTo(AppRoute.QuranReader(args.surahNumber, args.scrollToAyah, args.juzNumber)) {
                                                    inclusive = true
                                                }
                                            }
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AppRoute.Reciters> {
                                    RecitersScreen(
                                        favorites = favorites,
                                        playbackHistory = playbackHistory,
                                        onOpenReciter = { id -> navController.navigate(AppRoute.ReciterDetail(id)) },
                                        onPlaySample = { rec -> viewModel.playSurah(1, 1, rec) },
                                        onToggleFavoriteReciter = { rec ->
                                            viewModel.toggleFavorite(
                                                FavoriteEntity(
                                                    id = "reciter:${rec.id}",
                                                    category = "RECITER",
                                                    title = rec.name,
                                                    subtitle = "${rec.country} • ${rec.style}",
                                                    arabicText = rec.arabicName,
                                                    refKey = rec.id
                                                )
                                            )
                                        }
                                    )
                                }

                                composable<AppRoute.ReciterDetail> { entry ->
                                    val args = entry.toRoute<AppRoute.ReciterDetail>()
                                    ReciterDetailScreen(
                                        reciterId = args.reciterId,
                                        favorites = favorites,
                                        downloadedAudio = downloadedAudio,
                                        downloadingIds = downloadingIds,
                                        onPlaySurah = { s, rec -> viewModel.playSurahFullStream(s, rec) },
                                        onDownloadSurah = viewModel::downloadSurahAudio,
                                        onDeleteDownloadedAudio = viewModel::deleteDownloadedAudio,
                                        onToggleFavorite = { rec ->
                                            viewModel.toggleFavorite(
                                                FavoriteEntity(
                                                    id = "reciter:${rec.id}",
                                                    category = "RECITER",
                                                    title = rec.name,
                                                    subtitle = "${rec.country} • ${rec.style}",
                                                    arabicText = rec.arabicName,
                                                    refKey = rec.id
                                                )
                                            )
                                        },
                                        onSetDefaultReciter = { id ->
                                            viewModel.setSelectedReciter(id)
                                            viewModel.showStatus("Set as default reciter")
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AppRoute.BooksHub> {
                                    BooksHubScreen(
                                        onOpenCollection = { id -> navController.navigate(AppRoute.HadithCollection(id)) },
                                        onOpenDuas = { navController.navigate(AppRoute.DuasAzkar) },
                                        onOpenNames99 = { navController.navigate(AppRoute.AsmaUlHusna) },
                                        onOpenSukoon = { navController.navigate(AppRoute.Sukoon) },
                                        onOpenTasbeeh = { navController.navigate(AppRoute.Tasbeeh) },
                                        onOpenIslamicAudio = { navController.navigate(AppRoute.IslamicAudio) },
                                        onOpenOfflineDownloads = { navController.navigate(AppRoute.OfflineDownloads) }
                                    )
                                }

                                composable<AppRoute.HadithCollection> { entry ->
                                    val args = entry.toRoute<AppRoute.HadithCollection>()
                                    val cachedCount by viewModel.hadithRepo.observeCachedCount(args.collectionId)
                                        .collectAsStateWithLifecycle(initialValue = 0)
                                    HadithCollectionDetailScreen(
                                        collectionId = args.collectionId,
                                        cachedCount = cachedCount,
                                        onSearchInCollection = viewModel.hadithRepo::searchInCollection,
                                        onOpenChapter = { colId, ch, num ->
                                            navController.navigate(AppRoute.HadithReader(colId, ch, num))
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AppRoute.HadithReader> { entry ->
                                    val args = entry.toRoute<AppRoute.HadithReader>()
                                    val hadiths by viewModel.hadithRepo
                                        .observeHadithsByChapter(args.collectionId, args.chapterNumber)
                                        .collectAsStateWithLifecycle(initialValue = emptyList())
                                    HadithReaderScreen(
                                        collectionId = args.collectionId,
                                        chapterNumber = args.chapterNumber,
                                        hadiths = hadiths,
                                        prefs = prefs,
                                        bookmarks = bookmarks,
                                        favorites = favorites,
                                        onLoadChapter = viewModel::loadHadithChapter,
                                        onToggleBookmark = viewModel::toggleBookmarkHadith,
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onShareHadith = viewModel::shareText,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AppRoute.PrayerTimes> {
                                    PrayerTimesScreen(
                                        prefs = prefs,
                                        onRefreshGps = viewModel::refreshDeviceLocation,
                                        onSelectCity = viewModel::selectPresetCity,
                                        onTogglePrayerAzan = viewModel::togglePrayerAzan,
                                        onOpenSettings = { navController.navigate(AppRoute.Settings) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AppRoute.QiblaCompass> {
                                    QiblaCompassScreen(
                                        prefs = prefs,
                                        onRefreshGps = viewModel::refreshDeviceLocation,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AppRoute.Sukoon> {
                                    SukoonScreen(
                                        favorites = favorites,
                                        onPlayAyah = { s, a -> viewModel.playSurah(s, a) },
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onShare = viewModel::shareText,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AppRoute.AsmaUlHusna> {
                                    AsmaUlHusnaScreen(
                                        favorites = favorites,
                                        onOpenDetail = { num -> navController.navigate(AppRoute.AsmaDetail(num)) },
                                        onToggleFavorite = { name ->
                                            viewModel.toggleFavorite(
                                                FavoriteEntity(
                                                    id = "name:${name.number}",
                                                    category = "NAME",
                                                    title = "${name.transliteration} (${name.arabic})",
                                                    subtitle = name.englishMeaning,
                                                    arabicText = name.arabic,
                                                    refPrimary = name.number
                                                )
                                            )
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AppRoute.AsmaDetail> { entry ->
                                    val args = entry.toRoute<AppRoute.AsmaDetail>()
                                    AsmaDetailScreen(
                                        nameNumber = args.nameNumber,
                                        favorites = favorites,
                                        onToggleFavorite = { name ->
                                            viewModel.toggleFavorite(
                                                FavoriteEntity(
                                                    id = "name:${name.number}",
                                                    category = "NAME",
                                                    title = "${name.transliteration} (${name.arabic})",
                                                    subtitle = name.englishMeaning,
                                                    arabicText = name.arabic,
                                                    refPrimary = name.number
                                                )
                                            )
                                        },
                                        onShare = viewModel::shareText,
                                        onNavigateToNumber = { next ->
                                            navController.navigate(AppRoute.AsmaDetail(next)) {
                                                popUpTo(AppRoute.AsmaDetail(args.nameNumber)) { inclusive = true }
                                            }
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AppRoute.DuasAzkar> {
                                    DuasAzkarScreen(
                                        favorites = favorites,
                                        completionsToday = duaCompletionsToday,
                                        onRecordStep = viewModel::recordDuaStep,
                                        onToggleFavorite = { dua ->
                                            viewModel.toggleFavorite(
                                                FavoriteEntity(
                                                    id = "dua:${dua.id}",
                                                    category = "DUA",
                                                    title = dua.title,
                                                    subtitle = dua.english,
                                                    arabicText = dua.arabic,
                                                    refKey = dua.id
                                                )
                                            )
                                        },
                                        onShare = viewModel::shareText,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AppRoute.Tasbeeh> {
                                    TasbeehScreen(
                                        tasbeehState = tasbeehState,
                                        tasbeehHistory = tasbeehHistory,
                                        hapticEnabled = prefs.hapticTasbeehEnabled,
                                        onIncrement = {
                                            viewModel.incrementTasbeeh {
                                                viewModel.showStatus("Tasbeeh target completed!")
                                            }
                                        },
                                        onReset = viewModel::resetTasbeeh,
                                        onSelectPreset = viewModel::selectTasbeehPreset,
                                        onSelectTarget = viewModel::setTasbeehTarget,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AppRoute.IslamicAudio> {
                                    IslamicAudioLibraryScreen(
                                        favorites = favorites,
                                        playbackHistory = playbackHistory,
                                        onPlayAudio = viewModel::playIslamicAudio,
                                        onToggleFavoriteAudio = { item ->
                                            viewModel.toggleFavorite(
                                                FavoriteEntity(
                                                    id = "audio:${item.id}",
                                                    category = "AUDIO",
                                                    title = item.title,
                                                    subtitle = item.reciterOrSpeaker,
                                                    arabicText = "",
                                                    refKey = item.id
                                                )
                                            )
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AppRoute.AudioPlayer> {
                                    AudioPlayerFullScreen(
                                        audioState = audioState,
                                        onTogglePlayPause = viewModel.audioController::togglePlayPause,
                                        onSeekTo = viewModel.audioController::seekTo,
                                        onPrevAyah = viewModel.audioController::previousAyah,
                                        onNextAyah = viewModel.audioController::nextAyah,
                                        onPrevSurah = viewModel.audioController::previousSurah,
                                        onNextSurah = viewModel.audioController::nextSurah,
                                        onCycleRepeat = viewModel.audioController::cycleRepeatMode,
                                        onSetSpeed = viewModel.audioController::setPlaybackSpeed,
                                        onSwitchReciter = { rec ->
                                            viewModel.setSelectedReciter(rec.id)
                                            if (audioState.surahNumber > 0) {
                                                viewModel.playSurah(
                                                    audioState.surahNumber,
                                                    audioState.currentAyahInSurah ?: 1,
                                                    rec
                                                )
                                            }
                                        },
                                        onDownloadSurah = viewModel::downloadSurahAudio,
                                        onOpenReader = { s, a -> navController.navigate(AppRoute.QuranReader(s, a)) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AppRoute.BookmarksNotes> {
                                    BookmarksAndNotesScreen(
                                        bookmarks = bookmarks,
                                        favorites = favorites,
                                        notes = notes,
                                        readingHistory = readingHistory,
                                        searchHistory = searchHistory,
                                        onOpenQuran = { s, a -> navController.navigate(AppRoute.QuranReader(s, a)) },
                                        onOpenHadith = { col, ch -> navController.navigate(AppRoute.HadithReader(col, ch)) },
                                        onRemoveBookmark = viewModel::removeBookmark,
                                        onRemoveFavorite = viewModel::toggleFavorite,
                                        onDeleteNote = viewModel::deleteNote,
                                        onClearSearchHistory = viewModel::clearSearchHistory,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AppRoute.OfflineDownloads> {
                                    OfflineDownloadsScreen(
                                        surahs = surahs,
                                        cachedAyahCount = cachedAyahCount,
                                        quranProgress = quranDownloadProgress,
                                        downloadedAudio = downloadedAudio,
                                        onDownloadFullQuran = viewModel::downloadFullQuran,
                                        onCancelQuranDownload = viewModel::cancelFullQuranDownload,
                                        onClearOptionalQuranCache = viewModel::clearOptionalQuranCache,
                                        onDeleteAudio = viewModel::deleteDownloadedAudio,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AppRoute.Settings> {
                                    SettingsScreen(
                                        prefs = prefs,
                                        onLanguageChange = viewModel::setLanguage,
                                        onThemeChange = viewModel::setThemeMode,
                                        onFontSizeChange = viewModel::setArabicFontSize,
                                        onTranslationsChange = viewModel::setTranslationVisibility,
                                        onReciterChange = viewModel::setSelectedReciter,
                                        onPreferAyahSyncChange = viewModel::setPreferAyahSync,
                                        onPrayerMethodChange = viewModel::setPrayerMethod,
                                        onAsrMethodChange = viewModel::setAsrMethod,
                                        onSelectCity = viewModel::selectPresetCity,
                                        onAzanSoundChange = viewModel::setAzanSound,
                                        onAzanVibrateChange = viewModel::setAzanVibrate,
                                        onWifiOnlyChange = viewModel::setWifiOnlyDownloads,
                                        onHapticTasbeehChange = viewModel::setHapticTasbeeh,
                                        onOpenOfflineManager = { navController.navigate(AppRoute.OfflineDownloads) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
