package com.example.ui

import com.example.data.local.AppLanguage

data class AppStrings(
    val appName: String,
    val tagline: String,
    val navHome: String,
    val navQuran: String,
    val navReciters: String,
    val navBooks: String,
    val navSettings: String,
    val greeting: String,
    val continueReading: String,
    val dailyAyah: String,
    val dailyHadith: String,
    val featuredReciter: String,
    val prayerTimes: String,
    val qiblaCompass: String,
    val sukoonTitle: String,
    val sukoonSubtitle: String,
    val duasAzkar: String,
    val names99: String,
    val digitalTasbeeh: String,
    val recentlyPlayed: String,
    val favoritesBookmarks: String,
    val searchSurahs: String,
    val offlineLibrary: String,
    val islamicAudio: String,
    val audioPlayer: String
)

fun localizedStrings(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.ENGLISH -> AppStrings(
        appName = "Quran & Hadith",
        tagline = "Read • Listen • Learn",
        navHome = "Home",
        navQuran = "Quran",
        navReciters = "Reciters",
        navBooks = "Books",
        navSettings = "Settings",
        greeting = "Assalamu Alaikum",
        continueReading = "Continue Reading",
        dailyAyah = "Daily Ayah",
        dailyHadith = "Daily Hadith",
        featuredReciter = "Featured Reciter",
        prayerTimes = "Prayer Times",
        qiblaCompass = "Qibla",
        sukoonTitle = "Sukoon",
        sukoonSubtitle = "How is your heart today?",
        duasAzkar = "Duas & Azkar",
        names99 = "99 Names of Allah",
        digitalTasbeeh = "Digital Tasbeeh",
        recentlyPlayed = "Recently Played",
        favoritesBookmarks = "Bookmarks & Notes",
        searchSurahs = "Search 114 Surahs or Ayahs",
        offlineLibrary = "Offline Library",
        islamicAudio = "Islamic Audio",
        audioPlayer = "Audio Player"
    )

    AppLanguage.URDU -> AppStrings(
        appName = "قرآن و حدیث",
        tagline = "تلاوت • سماعت • علم",
        navHome = "ہوم",
        navQuran = "قرآن",
        navReciters = "قراء",
        navBooks = "کتب",
        navSettings = "ترتیبات",
        greeting = "السلام علیکم",
        continueReading = "تلاوت جاری رکھیں",
        dailyAyah = "آج کی آیت",
        dailyHadith = "آج کی حدیث",
        featuredReciter = "منتخب قاری",
        prayerTimes = "اوقاتِ نماز",
        qiblaCompass = "سمتِ قبلہ",
        sukoonTitle = "سکون",
        sukoonSubtitle = "آج آپ کا دل کیسا محسوس کر رہا ہے؟",
        duasAzkar = "دعائیں اور اذکار",
        names99 = "اسماء الحسنیٰ",
        digitalTasbeeh = "ڈیجیٹل تسبیح",
        recentlyPlayed = "حال ہی میں سنا گیا",
        favoritesBookmarks = "بک مارکس اور نوٹس",
        searchSurahs = "سورتیں یا آیات تلاش کریں",
        offlineLibrary = "آف لائن لائبریری",
        islamicAudio = "اسلامی آڈیو",
        audioPlayer = "آڈیو پلیئر"
    )
}
