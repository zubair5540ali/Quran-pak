package com.example.data.catalog

import java.util.Locale

data class ReciterInfo(
    val id: String,
    val name: String,
    val arabicName: String,
    val country: String,
    val style: String,
    val bio: String,
    val surahServerBaseUrl: String,
    val ayahCdnCode: String?, // Verified islamic.network ayah-by-ayah edition code
    val everyAyahFolder: String?, // Verified everyayah.com folder for ayah-by-ayah fallback
    val isPopular: Boolean = true
) {
    fun surahStreamUrl(surahNumber: Int): String {
        val padded = String.format(Locale.US, "%03d", surahNumber)
        return "$surahServerBaseUrl$padded.mp3"
    }

    fun ayahStreamUrl(surahNumber: Int, ayahInSurah: Int, globalAyahNumber: Int): String {
        if (ayahCdnCode != null) {
            return "https://cdn.islamic.network/quran/audio/128/$ayahCdnCode/$globalAyahNumber.mp3"
        }
        val s = String.format(Locale.US, "%03d", surahNumber)
        val a = String.format(Locale.US, "%03d", ayahInSurah)
        return "https://everyayah.com/data/${everyAyahFolder ?: "Alafasy_128kbps"}/$s$a.mp3"
    }
}

data class IslamicAudioItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String, // "Quran", "Azan", "Tafsir & Seerah"
    val reciterOrSpeaker: String,
    val durationLabel: String,
    val streamUrl: String,
    val sourceAttribution: String
)

object RecitersCatalog {
    val reciters: List<ReciterInfo> = listOf(
        ReciterInfo(
            id = "ar.alafasy",
            name = "Mishary Rashid Alafasy",
            arabicName = "مشاري راشد العفاسي",
            country = "Kuwait",
            style = "Hafs 'an Asim • Murattal",
            bio = "Imam of the Grand Mosque in Kuwait, renowned worldwide for clear, melodic, and measured Quranic recitation.",
            surahServerBaseUrl = "https://server8.mp3quran.net/afs/",
            ayahCdnCode = "ar.alafasy",
            everyAyahFolder = "Alafasy_128kbps"
        ),
        ReciterInfo(
            id = "ar.abdurrahmaansudais",
            name = "Abdul Rahman Al-Sudais",
            arabicName = "عبد الرحمن السديس",
            country = "Saudi Arabia",
            style = "Hafs 'an Asim • Haramain",
            bio = "Chief Imam and Khateeb of Masjid al-Haram in Makkah, known for emotionally resonant Taraweeh recitations.",
            surahServerBaseUrl = "https://server11.mp3quran.net/sds/",
            ayahCdnCode = "ar.abdurrahmaansudais",
            everyAyahFolder = "Abdurrahmaan_As-Sudais_192kbps"
        ),
        ReciterInfo(
            id = "ar.abdulbasitmurattal",
            name = "Abdul Basit Abdus Samad",
            arabicName = "عبد الباسط عبد الصمد",
            country = "Egypt",
            style = "Hafs 'an Asim • Classic Murattal",
            bio = "Iconic Egyptian Qari celebrated for extraordinary breath control, precision of Tajweed, and timeless classical cadence.",
            surahServerBaseUrl = "https://server7.mp3quran.net/basit/",
            ayahCdnCode = "ar.abdulbasitmurattal",
            everyAyahFolder = "Abdul_Basit_Murattal_192kbps"
        ),
        ReciterInfo(
            id = "ar.mahermuaiqly",
            name = "Maher Al-Muaiqly",
            arabicName = "ماهر المعيقلي",
            country = "Saudi Arabia",
            style = "Hafs 'an Asim • Haramain",
            bio = "Imam of Masjid al-Haram in Makkah, beloved for calm, soothing, and deeply reflective recitation.",
            surahServerBaseUrl = "https://server12.mp3quran.net/maher/",
            ayahCdnCode = "ar.mahermuaiqly",
            everyAyahFolder = "MaherAlMuaiqly128kbps"
        ),
        ReciterInfo(
            id = "saad_al_ghamdi",
            name = "Saad Al-Ghamdi",
            arabicName = "سعد الغامدي",
            country = "Saudi Arabia",
            style = "Hafs 'an Asim • Murattal",
            bio = "Former Imam of Masjid an-Nabawi in Madinah, appreciated for crisp pronunciation and serene pacing for memorization.",
            surahServerBaseUrl = "https://server7.mp3quran.net/s_gmd/",
            ayahCdnCode = null,
            everyAyahFolder = "Ghamadi_40kbps"
        ),
        ReciterInfo(
            id = "ar.muhammadayyoub",
            name = "Muhammad Ayyub",
            arabicName = "محمد أيوب",
            country = "Saudi Arabia",
            style = "Hafs 'an Asim • Madinah",
            bio = "Renowned Imam of Masjid an-Nabawi in Madinah whose Hijazi-influenced recitation remains treasured across generations.",
            surahServerBaseUrl = "https://server8.mp3quran.net/ayyub/",
            ayahCdnCode = "ar.muhammadayyoub",
            everyAyahFolder = "Muhammad_Ayyoub_128kbps"
        ),
        ReciterInfo(
            id = "ar.husary",
            name = "Mahmoud Khalil Al-Husary",
            arabicName = "محمود خليل الحصري",
            country = "Egypt",
            style = "Hafs 'an Asim • Classical Tartil",
            bio = "Sheikh al-Maqari of Egypt, whose authoritative Tartil recording is an enduring standard for Tajweed students.",
            surahServerBaseUrl = "https://server13.mp3quran.net/husr/",
            ayahCdnCode = "ar.husary",
            everyAyahFolder = "Husary_128kbps"
        )
    )

    val countries: List<String> = listOf("All") + reciters.map { it.country }.distinct()

    fun getReciter(id: String): ReciterInfo =
        reciters.firstOrNull { it.id == id } ?: reciters.first()

    fun featuredReciterForDay(dayOfYear: Int): ReciterInfo =
        reciters[dayOfYear % reciters.size]
}

object IslamicAudioCatalog {
    val curatedAudioItems: List<IslamicAudioItem> = listOf(
        IslamicAudioItem(
            id = "quran_fatihah_alafasy",
            title = "Surah Al-Fatihah (The Opener)",
            subtitle = "Complete Surah • 7 Ayahs",
            category = "Quran",
            reciterOrSpeaker = "Mishary Rashid Alafasy",
            durationLabel = "0:54",
            streamUrl = "https://server8.mp3quran.net/afs/001.mp3",
            sourceAttribution = "mp3quran.net public recitation archive"
        ),
        IslamicAudioItem(
            id = "quran_rahman_sudais",
            title = "Surah Ar-Rahman (The Beneficent)",
            subtitle = "Complete Surah • 78 Ayahs",
            category = "Quran",
            reciterOrSpeaker = "Abdul Rahman Al-Sudais",
            durationLabel = "11:20",
            streamUrl = "https://server11.mp3quran.net/sds/055.mp3",
            sourceAttribution = "mp3quran.net public recitation archive"
        ),
        IslamicAudioItem(
            id = "quran_mulk_muaiqly",
            title = "Surah Al-Mulk (The Sovereignty)",
            subtitle = "Complete Surah • 30 Ayahs",
            category = "Quran",
            reciterOrSpeaker = "Maher Al-Muaiqly",
            durationLabel = "7:45",
            streamUrl = "https://server12.mp3quran.net/maher/067.mp3",
            sourceAttribution = "mp3quran.net public recitation archive"
        ),
        IslamicAudioItem(
            id = "quran_yasin_ghamdi",
            title = "Surah Ya-Sin",
            subtitle = "Complete Surah • 83 Ayahs",
            category = "Quran",
            reciterOrSpeaker = "Saad Al-Ghamdi",
            durationLabel = "14:10",
            streamUrl = "https://server7.mp3quran.net/s_gmd/036.mp3",
            sourceAttribution = "mp3quran.net public recitation archive"
        ),
        IslamicAudioItem(
            id = "quran_kahf_husary",
            title = "Surah Al-Kahf (The Cave)",
            subtitle = "Complete Surah • 110 Ayahs",
            category = "Quran",
            reciterOrSpeaker = "Mahmoud Khalil Al-Husary",
            durationLabel = "34:15",
            streamUrl = "https://server13.mp3quran.net/husr/018.mp3",
            sourceAttribution = "mp3quran.net public recitation archive"
        ),
        IslamicAudioItem(
            id = "quran_duha_ayyub",
            title = "Surah Ad-Duhaa (The Morning Hours)",
            subtitle = "Complete Surah • 11 Ayahs",
            category = "Quran",
            reciterOrSpeaker = "Muhammad Ayyub",
            durationLabel = "1:22",
            streamUrl = "https://server8.mp3quran.net/ayyub/093.mp3",
            sourceAttribution = "mp3quran.net public recitation archive"
        ),
        IslamicAudioItem(
            id = "quran_ikhlas_basit",
            title = "Surah Al-Ikhlas (The Sincerity)",
            subtitle = "Complete Surah • 4 Ayahs",
            category = "Quran",
            reciterOrSpeaker = "Abdul Basit Abdus Samad",
            durationLabel = "0:32",
            streamUrl = "https://server7.mp3quran.net/basit/112.mp3",
            sourceAttribution = "mp3quran.net public recitation archive"
        ),
        IslamicAudioItem(
            id = "azan_makkah",
            title = "Makkah Haram Azan",
            subtitle = "Traditional Call to Prayer",
            category = "Azan",
            reciterOrSpeaker = "Masjid al-Haram",
            durationLabel = "3:30",
            streamUrl = "https://www.islamcan.com/audio/adhan/azan1.mp3",
            sourceAttribution = "Public Azan archive"
        ),
        IslamicAudioItem(
            id = "azan_madinah",
            title = "Madinah Nabawi Azan",
            subtitle = "Peaceful Call to Prayer",
            category = "Azan",
            reciterOrSpeaker = "Masjid an-Nabawi",
            durationLabel = "3:45",
            streamUrl = "https://www.islamcan.com/audio/adhan/azan2.mp3",
            sourceAttribution = "Public Azan archive"
        ),
        IslamicAudioItem(
            id = "lecture_tafsir_fatihah",
            title = "Surah Al-Fatihah — Opening Reflection",
            subtitle = "Ayat-ul-Kursi & Al-Fatihah Recitation Study",
            category = "Guided Listening",
            reciterOrSpeaker = "Mahmoud Khalil Al-Husary",
            durationLabel = "1:18",
            streamUrl = "https://server13.mp3quran.net/husr/001.mp3",
            sourceAttribution = "mp3quran.net classical Tartil"
        )
    )
}
