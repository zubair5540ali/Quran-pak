package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val number: Int,
    val arabicName: String,
    val englishName: String,
    val englishMeaning: String,
    val urduName: String,
    val revelationType: String,
    val ayahCount: Int,
    val startJuz: Int,
    val startPage: Int,
    val globalStartAyah: Int,
    val isDownloaded: Boolean = false
)

@Entity(
    tableName = "ayahs",
    indices = [
        Index(value = ["surahNumber", "numberInSurah"], unique = true),
        Index(value = ["juz"]),
        Index(value = ["page"])
    ]
)
data class AyahEntity(
    @PrimaryKey val globalNumber: Int,
    val surahNumber: Int,
    val numberInSurah: Int,
    val arabicText: String,
    val englishText: String,
    val urduText: String,
    val juz: Int,
    val page: Int,
    val sajda: Boolean = false
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String, // "quran:surah:ayah" or "hadith:collection:hadithNum"
    val type: String, // "QURAN" or "HADITH"
    val title: String,
    val subtitle: String,
    val arabicPreview: String,
    val primaryNumber: Int,
    val secondaryNumber: Int,
    val collectionId: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String, // e.g., "ayah:2:255", "hadith:bukhari:1", "reciter:ar.alafasy", "name:1", "dua:morning_1", "sukoon:anxious"
    val category: String, // "AYAH", "HADITH", "RECITER", "NAME", "DUA", "SUKOON", "AUDIO"
    val title: String,
    val subtitle: String,
    val arabicText: String,
    val refPrimary: Int = 0,
    val refSecondary: Int = 0,
    val refKey: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val referenceLabel: String,
    val noteText: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
    @PrimaryKey val id: String, // "last_quran" or "surah:<n>"
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val totalAyahs: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "hadiths",
    indices = [Index(value = ["collectionId", "chapterNumber", "hadithNumber"], unique = true)]
)
data class HadithEntity(
    @PrimaryKey val id: String, // "<collectionId>:<hadithNumber>"
    val collectionId: String,
    val chapterNumber: Int,
    val chapterTitle: String,
    val hadithNumber: Int,
    val arabicText: String,
    val englishText: String,
    val urduText: String,
    val narrator: String,
    val reference: String,
    val grade: String
)

@Entity(tableName = "tasbeeh_state")
data class TasbeehStateEntity(
    @PrimaryKey val id: Int = 1,
    val selectedDhikrId: String,
    val currentCount: Int,
    val targetCount: Int,
    val todayTotal: Int,
    val lastUpdatedDate: String
)

@Entity(tableName = "tasbeeh_history")
data class TasbeehHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dhikrTitle: String,
    val arabicText: String,
    val countCompleted: Int,
    val targetCount: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "dua_completion")
data class DuaCompletionEntity(
    @PrimaryKey val duaId: String,
    val currentCount: Int,
    val completedDate: String
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val scope: String, // "QURAN", "HADITH", "RECITERS", "NAMES"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "playback_history")
data class PlaybackHistoryEntity(
    @PrimaryKey val id: String, // "<reciterId>:<surahNumber>" or "<audioId>"
    val reciterId: String,
    val reciterName: String,
    val surahNumber: Int,
    val title: String,
    val subtitle: String,
    val streamUrl: String,
    val playedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloaded_audio")
data class DownloadedAudioEntity(
    @PrimaryKey val id: String, // "<reciterId>:<surahNumber>"
    val reciterId: String,
    val reciterName: String,
    val surahNumber: Int,
    val surahName: String,
    val localFilePath: String,
    val fileSizeBytes: Long,
    val downloadedAt: Long = System.currentTimeMillis()
)
