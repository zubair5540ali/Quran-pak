package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {
    @Query("SELECT * FROM surahs ORDER BY number ASC")
    fun observeAllSurahs(): Flow<List<SurahEntity>>

    @Query("SELECT COUNT(*) FROM surahs")
    suspend fun countSurahs(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSurahsIgnore(surahs: List<SurahEntity>)

    @Query("UPDATE surahs SET isDownloaded = :downloaded WHERE number = :surahNumber")
    suspend fun markSurahDownloaded(surahNumber: Int, downloaded: Boolean)

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
    fun observeAyahsBySurah(surahNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
    suspend fun getAyahsBySurahOnce(surahNumber: Int): List<AyahEntity>

    @Query("SELECT * FROM ayahs WHERE juz = :juzNumber ORDER BY globalNumber ASC")
    fun observeAyahsByJuz(juzNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE page = :pageNumber ORDER BY globalNumber ASC")
    fun observeAyahsByPage(pageNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT COUNT(*) FROM ayahs WHERE surahNumber = :surahNumber")
    suspend fun countAyahsInSurah(surahNumber: Int): Int

    @Query("SELECT COUNT(*) FROM ayahs")
    fun observeTotalCachedAyahCount(): Flow<Int>

    @Query("SELECT * FROM ayahs WHERE arabicText LIKE '%' || :query || '%' OR englishText LIKE '%' || :query || '%' OR urduText LIKE '%' || :query || '%' ORDER BY globalNumber ASC LIMIT 80")
    suspend fun searchAyahs(query: String): List<AyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<AyahEntity>)

    @Query("DELETE FROM ayahs WHERE surahNumber > 0 AND globalNumber NOT IN (:keepIds)")
    suspend fun deleteCachedAyahsExcept(keepIds: List<Int>)
}

@Dao
interface UserLibraryDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE id = :id)")
    fun observeIsBookmarked(id: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: String)

    @Query("SELECT * FROM favorites ORDER BY createdAt DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT * FROM favorites WHERE category = :category ORDER BY createdAt DESC")
    fun observeFavoritesByCategory(category: String): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavorite(id: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE id = :id)")
    suspend fun isFavorite(id: String): Boolean

    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun observeAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    fun observeNotesForSurah(surahNumber: Int): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :noteId")
    suspend fun deleteNote(noteId: Long)

    @Query("SELECT * FROM reading_progress WHERE id = 'last_quran' LIMIT 1")
    fun observeLastReadingProgress(): Flow<ReadingProgressEntity?>

    @Query("SELECT * FROM reading_progress WHERE id != 'last_quran' ORDER BY updatedAt DESC LIMIT 20")
    fun observeReadingHistory(): Flow<List<ReadingProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadingProgress(progress: ReadingProgressEntity)

    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT 15")
    fun observeSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchHistory(entry: SearchHistoryEntity)

    @Query("DELETE FROM search_history")
    suspend fun clearSearchHistory()
}

@Dao
interface HadithDao {
    @Query("SELECT * FROM hadiths WHERE collectionId = :collectionId ORDER BY hadithNumber ASC")
    fun observeHadithsByCollection(collectionId: String): Flow<List<HadithEntity>>

    @Query("SELECT * FROM hadiths WHERE collectionId = :collectionId AND chapterNumber = :chapterNumber ORDER BY hadithNumber ASC")
    fun observeHadithsByChapter(collectionId: String, chapterNumber: Int): Flow<List<HadithEntity>>

    @Query("SELECT * FROM hadiths WHERE id = :id LIMIT 1")
    suspend fun getHadithById(id: String): HadithEntity?

    @Query("SELECT * FROM hadiths WHERE collectionId = :collectionId AND (CAST(hadithNumber AS TEXT) = :query OR arabicText LIKE '%' || :query || '%' OR englishText LIKE '%' || :query || '%' OR urduText LIKE '%' || :query || '%') ORDER BY hadithNumber ASC LIMIT 60")
    suspend fun searchHadithsInCollection(collectionId: String, query: String): List<HadithEntity>

    @Query("SELECT COUNT(*) FROM hadiths WHERE collectionId = :collectionId")
    fun observeCachedCount(collectionId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHadiths(hadiths: List<HadithEntity>)

    @Query("DELETE FROM hadiths WHERE collectionId = :collectionId")
    suspend fun deleteCollectionCache(collectionId: String)
}

@Dao
interface SpiritualDao {
    @Query("SELECT * FROM tasbeeh_state WHERE id = 1")
    fun observeTasbeehState(): Flow<TasbeehStateEntity?>

    @Query("SELECT * FROM tasbeeh_state WHERE id = 1")
    suspend fun getTasbeehStateOnce(): TasbeehStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTasbeehState(state: TasbeehStateEntity)

    @Query("SELECT * FROM tasbeeh_history ORDER BY timestamp DESC LIMIT 30")
    fun observeTasbeehHistory(): Flow<List<TasbeehHistoryEntity>>

    @Insert
    suspend fun insertTasbeehHistory(entry: TasbeehHistoryEntity)

    @Query("SELECT * FROM dua_completion WHERE completedDate = :date")
    fun observeDuaCompletionsForDate(date: String): Flow<List<DuaCompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDuaCompletion(entry: DuaCompletionEntity)
}

@Dao
interface AudioLibraryDao {
    @Query("SELECT * FROM playback_history ORDER BY playedAt DESC LIMIT 20")
    fun observePlaybackHistory(): Flow<List<PlaybackHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaybackHistory(entry: PlaybackHistoryEntity)

    @Query("SELECT * FROM downloaded_audio ORDER BY downloadedAt DESC")
    fun observeDownloadedAudio(): Flow<List<DownloadedAudioEntity>>

    @Query("SELECT * FROM downloaded_audio WHERE id = :id LIMIT 1")
    suspend fun getDownloadedAudio(id: String): DownloadedAudioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownloadedAudio(entry: DownloadedAudioEntity)

    @Query("DELETE FROM downloaded_audio WHERE id = :id")
    suspend fun deleteDownloadedAudio(id: String)
}
