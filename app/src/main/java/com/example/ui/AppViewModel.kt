package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.QuranHadithApp
import com.example.audio.AudioPlaybackState
import com.example.audio.QuranAudioController
import com.example.data.catalog.IslamicAudioItem
import com.example.data.catalog.ReciterInfo
import com.example.data.catalog.RecitersCatalog
import com.example.data.catalog.SurahCatalog
import com.example.data.local.AppLanguage
import com.example.data.local.AppThemeMode
import com.example.data.local.AsrJuristicMethod
import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.DuaCompletionEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.HadithEntity
import com.example.data.local.NoteEntity
import com.example.data.local.PlaybackHistoryEntity
import com.example.data.local.PrayerCalcMethod
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.SurahEntity
import com.example.data.local.TasbeehHistoryEntity
import com.example.data.local.TasbeehStateEntity
import com.example.data.local.UserPreferences
import com.example.data.repository.QuranDownloadProgress
import com.example.prayer.CityPreset
import com.example.prayer.LocationHelper
import com.example.prayer.PrayerScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as QuranHadithApp
    private val container = app.container

    val prefsRepo = container.preferencesRepository
    val quranRepo = container.quranRepository
    val hadithRepo = container.hadithRepository
    val libraryRepo = container.libraryRepository
    val audioController: QuranAudioController = container.audioController

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val surahs: StateFlow<List<SurahEntity>> = quranRepo.allSurahs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SurahCatalog.allSurahs)

    val cachedAyahCount: StateFlow<Int> = quranRepo.cachedAyahCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val quranDownloadProgress: StateFlow<QuranDownloadProgress> = quranRepo.downloadProgress

    val bookmarks: StateFlow<List<BookmarkEntity>> = libraryRepo.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<FavoriteEntity>> = libraryRepo.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NoteEntity>> = libraryRepo.notes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lastReadingProgress: StateFlow<ReadingProgressEntity?> = libraryRepo.lastReadingProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val readingHistory: StateFlow<List<ReadingProgressEntity>> = libraryRepo.readingHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchHistory: StateFlow<List<SearchHistoryEntity>> = libraryRepo.searchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasbeehState: StateFlow<TasbeehStateEntity?> = libraryRepo.tasbeehState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val tasbeehHistory: StateFlow<List<TasbeehHistoryEntity>> = libraryRepo.tasbeehHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val duaCompletionsToday: StateFlow<List<DuaCompletionEntity>> = libraryRepo.observeDuaCompletionsToday()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playbackHistory: StateFlow<List<PlaybackHistoryEntity>> = libraryRepo.playbackHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloadedAudio: StateFlow<List<DownloadedAudioEntity>> = libraryRepo.downloadedAudio
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audioState: StateFlow<AudioPlaybackState> = audioController.state

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _audioDownloadingIds = MutableStateFlow<Set<String>>(emptySet())
    val audioDownloadingIds: StateFlow<Set<String>> = _audioDownloadingIds.asStateFlow()

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showStatus(msg: String) {
        _statusMessage.value = msg
    }

    // Preferences & Settings
    fun completeOnboarding() = viewModelScope.launch {
        prefsRepo.setOnboardingCompleted(true)
        PrayerScheduler.scheduleDailyPrayers(app, preferences.value)
    }

    fun setLanguage(lang: AppLanguage) = viewModelScope.launch {
        prefsRepo.setLanguage(lang)
    }

    fun setThemeMode(mode: AppThemeMode) = viewModelScope.launch {
        prefsRepo.setThemeMode(mode)
    }

    fun setArabicFontSize(sizeSp: Float) = viewModelScope.launch {
        prefsRepo.setArabicFontSize(sizeSp)
    }

    fun setTranslationVisibility(showEnglish: Boolean, showUrdu: Boolean) = viewModelScope.launch {
        prefsRepo.setTranslationVisibility(showEnglish, showUrdu)
    }

    fun setSelectedReciter(reciterId: String) = viewModelScope.launch {
        prefsRepo.setSelectedReciter(reciterId)
    }

    fun setPreferAyahSync(prefer: Boolean) = viewModelScope.launch {
        prefsRepo.setPreferAyahSyncPlayback(prefer)
    }

    fun setPrayerMethod(method: PrayerCalcMethod) = viewModelScope.launch {
        prefsRepo.setPrayerMethod(method)
        PrayerScheduler.scheduleDailyPrayers(app, preferences.value.copy(prayerMethod = method))
    }

    fun setAsrMethod(method: AsrJuristicMethod) = viewModelScope.launch {
        prefsRepo.setAsrMethod(method)
        PrayerScheduler.scheduleDailyPrayers(app, preferences.value.copy(asrMethod = method))
    }

    fun selectPresetCity(city: CityPreset) = viewModelScope.launch {
        prefsRepo.setLocation(city.latitude, city.longitude, city.displayLabel, fromGps = false)
        PrayerScheduler.scheduleDailyPrayers(
            app,
            preferences.value.copy(latitude = city.latitude, longitude = city.longitude, locationName = city.displayLabel)
        )
        showStatus("Location set to ${city.displayLabel}")
    }

    fun refreshDeviceLocation() = viewModelScope.launch {
        val result = LocationHelper.fetchCurrentLocation(app)
        result.onSuccess { (lat, lon, label) ->
            prefsRepo.setLocation(lat, lon, label, fromGps = true)
            PrayerScheduler.scheduleDailyPrayers(
                app,
                preferences.value.copy(latitude = lat, longitude = lon, locationName = label)
            )
            showStatus("Updated location: $label")
        }.onFailure { err ->
            showStatus(err.message ?: "Unable to read GPS location")
        }
    }

    fun togglePrayerAzan(prayerKey: String, enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setPrayerNotificationEnabled(prayerKey, enabled)
        val current = preferences.value
        val updated = when (prayerKey) {
            "Fajr" -> current.copy(fajrAzanEnabled = enabled)
            "Dhuhr" -> current.copy(dhuhrAzanEnabled = enabled)
            "Asr" -> current.copy(asrAzanEnabled = enabled)
            "Maghrib" -> current.copy(maghribAzanEnabled = enabled)
            "Isha" -> current.copy(ishaAzanEnabled = enabled)
            else -> current
        }
        PrayerScheduler.scheduleDailyPrayers(app, updated)
    }

    fun setAzanSound(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setAzanSoundEnabled(enabled)
    }

    fun setAzanVibrate(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setAzanVibrateEnabled(enabled)
    }

    fun setWifiOnlyDownloads(wifiOnly: Boolean) = viewModelScope.launch {
        prefsRepo.setWifiOnlyDownloads(wifiOnly)
    }

    fun setHapticTasbeeh(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setHapticTasbeehEnabled(enabled)
    }

    // Quran Actions
    fun loadSurah(surahNumber: Int) = viewModelScope.launch {
        val res = quranRepo.fetchSurahIfNeeded(surahNumber)
        if (res.isFailure) {
            showStatus(res.exceptionOrNull()?.message ?: "Offline mode: showing cached verses only.")
        }
    }

    fun downloadFullQuran() = viewModelScope.launch {
        quranRepo.downloadAllSurahsForOffline()
    }

    fun cancelFullQuranDownload() {
        quranRepo.cancelOfflineDownload()
    }

    fun clearOptionalQuranCache() = viewModelScope.launch {
        quranRepo.clearOptionalQuranCache()
        showStatus("Cleared optional downloaded Quran chapters.")
    }

    fun saveReadingProgress(surahNumber: Int, ayahNumber: Int) = viewModelScope.launch {
        val surah = SurahCatalog.getSurah(surahNumber) ?: return@launch
        libraryRepo.updateReadingProgress(surahNumber, surah.englishName, ayahNumber, surah.ayahCount)
    }

    fun toggleBookmarkAyah(ayah: AyahEntity, currentlyBookmarked: Boolean) = viewModelScope.launch {
        val surah = SurahCatalog.getSurah(ayah.surahNumber)
        val id = "quran:${ayah.surahNumber}:${ayah.numberInSurah}"
        libraryRepo.setBookmarked(
            BookmarkEntity(
                id = id,
                type = "QURAN",
                title = "${surah?.englishName ?: "Surah ${ayah.surahNumber}"} • Ayah ${ayah.numberInSurah}",
                subtitle = ayah.englishText.take(110),
                arabicPreview = ayah.arabicText,
                primaryNumber = ayah.surahNumber,
                secondaryNumber = ayah.numberInSurah
            ),
            !currentlyBookmarked
        )
    }

    fun toggleBookmarkHadith(hadith: HadithEntity, currentlyBookmarked: Boolean) = viewModelScope.launch {
        val id = "hadith:${hadith.collectionId}:${hadith.hadithNumber}"
        libraryRepo.setBookmarked(
            BookmarkEntity(
                id = id,
                type = "HADITH",
                title = hadith.reference,
                subtitle = hadith.englishText.take(110),
                arabicPreview = hadith.arabicText,
                primaryNumber = hadith.chapterNumber,
                secondaryNumber = hadith.hadithNumber,
                collectionId = hadith.collectionId
            ),
            !currentlyBookmarked
        )
    }

    fun removeBookmark(bookmark: BookmarkEntity) = viewModelScope.launch {
        libraryRepo.setBookmarked(bookmark, bookmarked = false)
    }

    fun toggleFavorite(favorite: FavoriteEntity) = viewModelScope.launch {
        val added = libraryRepo.toggleFavorite(favorite)
        showStatus(if (added) "Saved to Favorites" else "Removed from Favorites")
    }

    fun saveNote(surahNumber: Int, ayahNumber: Int, noteText: String) = viewModelScope.launch {
        val surah = SurahCatalog.getSurah(surahNumber)
        val label = "${surah?.englishName ?: "Surah $surahNumber"} $surahNumber:$ayahNumber"
        libraryRepo.saveNote(surahNumber, ayahNumber, label, noteText)
        showStatus("Reflection note saved")
    }

    fun deleteNote(noteId: Long) = viewModelScope.launch {
        libraryRepo.deleteNote(noteId)
    }

    fun recordSearch(query: String, scope: String) = viewModelScope.launch {
        libraryRepo.recordSearchQuery(query, scope)
    }

    fun clearSearchHistory() = viewModelScope.launch {
        libraryRepo.clearSearchHistory()
    }

    // Hadith Actions
    fun loadHadithChapter(collectionId: String, chapterNumber: Int, onDone: (Result<Int>) -> Unit = {}) =
        viewModelScope.launch {
            val res = hadithRepo.loadChapterOnDemand(collectionId, chapterNumber)
            if (res.isFailure) {
                showStatus(res.exceptionOrNull()?.message ?: "Offline: showing cached Hadiths.")
            }
            onDone(res)
        }

    // Audio Actions
    fun playSurah(surahNumber: Int, startAyah: Int = 1, reciter: ReciterInfo = RecitersCatalog.getReciter(preferences.value.selectedReciterId)) {
        if (preferences.value.preferAyahSyncPlayback) {
            audioController.playSurahAyahByAyah(surahNumber, startAyah, reciter)
        } else {
            audioController.playFullSurah(surahNumber, reciter)
        }
    }

    fun playSurahFullStream(surahNumber: Int, reciter: ReciterInfo) {
        audioController.playFullSurah(surahNumber, reciter)
    }

    fun playIslamicAudio(item: IslamicAudioItem) {
        audioController.playIslamicAudio(item)
    }

    fun downloadSurahAudio(surahNumber: Int, reciter: ReciterInfo) = viewModelScope.launch {
        val id = "${reciter.id}:$surahNumber"
        val surah = SurahCatalog.getSurah(surahNumber) ?: return@launch
        _audioDownloadingIds.value = _audioDownloadingIds.value + id
        val res = libraryRepo.downloadAudioFile(
            id = id,
            reciterId = reciter.id,
            reciterName = reciter.name,
            surahNumber = surahNumber,
            surahName = surah.englishName,
            url = reciter.surahStreamUrl(surahNumber)
        )
        _audioDownloadingIds.value = _audioDownloadingIds.value - id
        res.onSuccess {
            showStatus("Downloaded ${surah.englishName} (${reciter.name})")
        }.onFailure { err ->
            showStatus(err.message ?: "Audio download failed")
        }
    }

    fun deleteDownloadedAudio(id: String) = viewModelScope.launch {
        libraryRepo.deleteDownloadedAudio(id)
        showStatus("Removed offline audio")
    }

    // Tasbeeh & Azkar
    fun incrementTasbeeh(onTargetReached: () -> Unit = {}) = viewModelScope.launch {
        val reached = libraryRepo.incrementTasbeeh()
        if (reached) onTargetReached()
    }

    fun resetTasbeeh() = viewModelScope.launch {
        libraryRepo.resetTasbeeh(saveBeforeReset = true)
    }

    fun selectTasbeehPreset(id: String, target: Int) = viewModelScope.launch {
        libraryRepo.selectTasbeehDhikr(id, target)
    }

    fun setTasbeehTarget(target: Int) = viewModelScope.launch {
        libraryRepo.setTasbeehTarget(target)
    }

    fun recordDuaStep(duaId: String, newCount: Int) = viewModelScope.launch {
        libraryRepo.recordDuaStep(duaId, newCount)
    }

    fun shareText(title: String, body: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, "$title\n\n$body\n\n— Shared from Quran & Hadith")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        app.startActivity(Intent.createChooser(intent, "Share via").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
