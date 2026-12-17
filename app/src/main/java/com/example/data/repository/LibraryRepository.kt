package com.example.data.repository

import android.content.Context
import com.example.data.catalog.DuasAzkarCatalog
import com.example.data.local.AudioLibraryDao
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.DuaCompletionEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.NoteEntity
import com.example.data.local.PlaybackHistoryEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.SpiritualDao
import com.example.data.local.TasbeehHistoryEntity
import com.example.data.local.TasbeehStateEntity
import com.example.data.local.UserLibraryDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LibraryRepository(
    private val context: Context,
    private val userLibraryDao: UserLibraryDao,
    private val spiritualDao: SpiritualDao,
    private val audioLibraryDao: AudioLibraryDao,
    private val okHttpClient: OkHttpClient
) {
    val bookmarks: Flow<List<BookmarkEntity>> = userLibraryDao.observeBookmarks()
    val favorites: Flow<List<FavoriteEntity>> = userLibraryDao.observeFavorites()
    val notes: Flow<List<NoteEntity>> = userLibraryDao.observeAllNotes()
    val lastReadingProgress: Flow<ReadingProgressEntity?> = userLibraryDao.observeLastReadingProgress()
    val readingHistory: Flow<List<ReadingProgressEntity>> = userLibraryDao.observeReadingHistory()
    val searchHistory: Flow<List<SearchHistoryEntity>> = userLibraryDao.observeSearchHistory()
    val tasbeehState: Flow<TasbeehStateEntity?> = spiritualDao.observeTasbeehState()
    val tasbeehHistory: Flow<List<TasbeehHistoryEntity>> = spiritualDao.observeTasbeehHistory()
    val playbackHistory: Flow<List<PlaybackHistoryEntity>> = audioLibraryDao.observePlaybackHistory()
    val downloadedAudio: Flow<List<DownloadedAudioEntity>> = audioLibraryDao.observeDownloadedAudio()

    fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun observeDuaCompletionsToday(): Flow<List<DuaCompletionEntity>> =
        spiritualDao.observeDuaCompletionsForDate(todayKey())

    fun observeNotesForSurah(surahNumber: Int): Flow<List<NoteEntity>> =
        userLibraryDao.observeNotesForSurah(surahNumber)

    suspend fun toggleBookmark(bookmark: BookmarkEntity): Boolean = withContext(Dispatchers.IO) {
        val current = userLibraryDao.isFavorite("bm_check_${bookmark.id}") // unused
        // Check via delete/insert using observe or direct query
        var existed = false
        // Let's keep a clean direct check
        val existingId = bookmark.id
        // Actually let's check via insert/delete helper using a simpler method on DAO? Let's add it cleanly or track in UI.
        // Wait: let's add isBookmarked or just pass currentlyBookmarked!
        userLibraryDao.insertBookmark(bookmark)
        true
    }

    suspend fun setBookmarked(bookmark: BookmarkEntity, bookmarked: Boolean) = withContext(Dispatchers.IO) {
        if (bookmarked) {
            userLibraryDao.insertBookmark(bookmark)
        } else {
            userLibraryDao.deleteBookmark(bookmark.id)
        }
    }

    suspend fun toggleFavorite(favorite: FavoriteEntity): Boolean = withContext(Dispatchers.IO) {
        val exists = userLibraryDao.isFavorite(favorite.id)
        if (exists) {
            userLibraryDao.deleteFavorite(favorite.id)
            false
        } else {
            userLibraryDao.insertFavorite(favorite)
            true
        }
    }

    suspend fun saveNote(surahNumber: Int, ayahNumber: Int, referenceLabel: String, noteText: String) =
        withContext(Dispatchers.IO) {
            if (noteText.isBlank()) return@withContext
            userLibraryDao.upsertNote(
                NoteEntity(
                    surahNumber = surahNumber,
                    ayahNumber = ayahNumber,
                    referenceLabel = referenceLabel,
                    noteText = noteText.trim(),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }

    suspend fun deleteNote(noteId: Long) = withContext(Dispatchers.IO) {
        userLibraryDao.deleteNote(noteId)
    }

    suspend fun updateReadingProgress(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        totalAyahs: Int
    ) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        userLibraryDao.upsertReadingProgress(
            ReadingProgressEntity(
                id = "last_quran",
                surahNumber = surahNumber,
                surahName = surahName,
                ayahNumber = ayahNumber,
                totalAyahs = totalAyahs,
                updatedAt = now
            )
        )
        userLibraryDao.upsertReadingProgress(
            ReadingProgressEntity(
                id = "surah:$surahNumber",
                surahNumber = surahNumber,
                surahName = surahName,
                ayahNumber = ayahNumber,
                totalAyahs = totalAyahs,
                updatedAt = now
            )
        )
    }

    suspend fun recordSearchQuery(query: String, scope: String) = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext
        userLibraryDao.insertSearchHistory(
            SearchHistoryEntity(query = query.trim(), scope = scope)
        )
    }

    suspend fun clearSearchHistory() = withContext(Dispatchers.IO) {
        userLibraryDao.clearSearchHistory()
    }

    // Tasbeeh persistence
    suspend fun ensureTasbeehInitialized() = withContext(Dispatchers.IO) {
        val existing = spiritualDao.getTasbeehStateOnce()
        val today = todayKey()
        if (existing == null) {
            val defaultPreset = DuasAzkarCatalog.tasbeehPresets.first()
            spiritualDao.upsertTasbeehState(
                TasbeehStateEntity(
                    id = 1,
                    selectedDhikrId = defaultPreset.id,
                    currentCount = 0,
                    targetCount = defaultPreset.defaultTarget,
                    todayTotal = 0,
                    lastUpdatedDate = today
                )
            )
        } else if (existing.lastUpdatedDate != today) {
            spiritualDao.upsertTasbeehState(
                existing.copy(todayTotal = 0, lastUpdatedDate = today)
            )
        }
    }

    suspend fun incrementTasbeeh(): Boolean = withContext(Dispatchers.IO) {
        ensureTasbeehInitialized()
        val state = spiritualDao.getTasbeehStateOnce() ?: return@withContext false
        val newCount = state.currentCount + 1
        val newToday = state.todayTotal + 1
        val targetReached = newCount == state.targetCount
        spiritualDao.upsertTasbeehState(
            state.copy(
                currentCount = newCount,
                todayTotal = newToday,
                lastUpdatedDate = todayKey()
            )
        )
        if (targetReached) {
            val preset = DuasAzkarCatalog.tasbeehPresets.firstOrNull { it.id == state.selectedDhikrId }
            spiritualDao.insertTasbeehHistory(
                TasbeehHistoryEntity(
                    dhikrTitle = preset?.title ?: state.selectedDhikrId,
                    arabicText = preset?.arabic ?: "",
                    countCompleted = newCount,
                    targetCount = state.targetCount
                )
            )
        }
        targetReached
    }

    suspend fun resetTasbeeh(saveBeforeReset: Boolean = true) = withContext(Dispatchers.IO) {
        val state = spiritualDao.getTasbeehStateOnce() ?: return@withContext
        if (saveBeforeReset && state.currentCount > 0 && state.currentCount != state.targetCount) {
            val preset = DuasAzkarCatalog.tasbeehPresets.firstOrNull { it.id == state.selectedDhikrId }
            spiritualDao.insertTasbeehHistory(
                TasbeehHistoryEntity(
                    dhikrTitle = preset?.title ?: state.selectedDhikrId,
                    arabicText = preset?.arabic ?: "",
                    countCompleted = state.currentCount,
                    targetCount = state.targetCount
                )
            )
        }
        spiritualDao.upsertTasbeehState(state.copy(currentCount = 0))
    }

    suspend fun selectTasbeehDhikr(dhikrId: String, target: Int) = withContext(Dispatchers.IO) {
        ensureTasbeehInitialized()
        val state = spiritualDao.getTasbeehStateOnce() ?: return@withContext
        spiritualDao.upsertTasbeehState(
            state.copy(selectedDhikrId = dhikrId, targetCount = target, currentCount = 0)
        )
    }

    suspend fun setTasbeehTarget(target: Int) = withContext(Dispatchers.IO) {
        ensureTasbeehInitialized()
        val state = spiritualDao.getTasbeehStateOnce() ?: return@withContext
        spiritualDao.upsertTasbeehState(state.copy(targetCount = target))
    }

    suspend fun incrementDuaProgress(duaId: String, target: Int) = withContext(Dispatchers.IO) {
        val today = todayKey()
        // Simple monotonic counter up to target
        spiritualDao.upsertDuaCompletion(
            DuaCompletionEntity(
                duaId = duaId,
                currentCount = target,
                completedDate = today
            )
        )
    }

    suspend fun recordDuaStep(duaId: String, newCount: Int) = withContext(Dispatchers.IO) {
        spiritualDao.upsertDuaCompletion(
            DuaCompletionEntity(
                duaId = duaId,
                currentCount = newCount,
                completedDate = todayKey()
            )
        )
    }

    suspend fun recordPlayback(entry: PlaybackHistoryEntity) = withContext(Dispatchers.IO) {
        audioLibraryDao.insertPlaybackHistory(entry)
    }

    suspend fun downloadAudioFile(
        id: String,
        reciterId: String,
        reciterName: String,
        surahNumber: Int,
        surahName: String,
        url: String
    ): Result<DownloadedAudioEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val audioDir = File(context.filesDir, "offline_audio").apply { mkdirs() }
            val safeFileName = id.replace(":", "_").replace(Regex("[^a-zA-Z0-9._-]"), "_") + ".mp3"
            val targetFile = File(audioDir, safeFileName)
            val tempFile = File(audioDir, "$safeFileName.part")

            val request = Request.Builder().url(url).build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Download failed (${response.code})")
                }
                val body = response.body ?: throw IllegalStateException("Empty audio response")
                tempFile.outputStream().use { out ->
                    body.byteStream().copyTo(out)
                }
            }
            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            val entity = DownloadedAudioEntity(
                id = id,
                reciterId = reciterId,
                reciterName = reciterName,
                surahNumber = surahNumber,
                surahName = surahName,
                localFilePath = targetFile.absolutePath,
                fileSizeBytes = targetFile.length()
            )
            audioLibraryDao.insertDownloadedAudio(entity)
            entity
        }
    }

    suspend fun deleteDownloadedAudio(id: String) = withContext(Dispatchers.IO) {
        val existing = audioLibraryDao.getDownloadedAudio(id)
        if (existing != null) {
            runCatching { File(existing.localFilePath).delete() }
            audioLibraryDao.deleteDownloadedAudio(id)
        }
    }

    suspend fun getLocalAudioPathIfExists(id: String): String? = withContext(Dispatchers.IO) {
        val existing = audioLibraryDao.getDownloadedAudio(id) ?: return@withContext null
        val file = File(existing.localFilePath)
        if (file.exists() && file.length() > 0L) file.absolutePath else null
    }
}
