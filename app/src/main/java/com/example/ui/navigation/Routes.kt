package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute {
    @Serializable data object Splash : AppRoute
    @Serializable data object Onboarding : AppRoute
    @Serializable data object Home : AppRoute
    @Serializable data object QuranLibrary : AppRoute
    @Serializable data class QuranReader(
        val surahNumber: Int,
        val scrollToAyah: Int = 1,
        val juzNumber: Int? = null
    ) : AppRoute
    @Serializable data object Reciters : AppRoute
    @Serializable data class ReciterDetail(val reciterId: String) : AppRoute
    @Serializable data object BooksHub : AppRoute
    @Serializable data class HadithCollection(val collectionId: String) : AppRoute
    @Serializable data class HadithReader(
        val collectionId: String,
        val chapterNumber: Int,
        val highlightHadithNumber: Int? = null
    ) : AppRoute
    @Serializable data object PrayerTimes : AppRoute
    @Serializable data object QiblaCompass : AppRoute
    @Serializable data object Sukoon : AppRoute
    @Serializable data object AsmaUlHusna : AppRoute
    @Serializable data class AsmaDetail(val nameNumber: Int) : AppRoute
    @Serializable data object DuasAzkar : AppRoute
    @Serializable data object Tasbeeh : AppRoute
    @Serializable data object IslamicAudio : AppRoute
    @Serializable data object AudioPlayer : AppRoute
    @Serializable data object BookmarksNotes : AppRoute
    @Serializable data object OfflineDownloads : AppRoute
    @Serializable data object Settings : AppRoute
}
