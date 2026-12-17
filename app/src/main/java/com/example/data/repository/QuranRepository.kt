package com.example.data.repository

import com.example.data.catalog.OfflineQuranSeeds
import com.example.data.catalog.SurahCatalog
import com.example.data.local.AyahEntity
import com.example.data.local.QuranDao
import com.example.data.local.SurahEntity
import com.example.data.remote.QuranApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

data class QuranDownloadProgress(
    val isDownloading: Boolean = false,
    val completedSurahs: Int = 0,
    val totalSurahs: Int = 114,
    val currentSurahName: String = "",
    val errorMessage: String? = null
)

class QuranRepository(
    private val quranDao: QuranDao,
    private val quranApi: QuranApiService
) {
    private val _downloadProgress = MutableStateFlow(QuranDownloadProgress())
    val downloadProgress: StateFlow<QuranDownloadProgress> = _downloadProgress.asStateFlow()

    @Volatile
    private var cancelDownloadRequested = false

    val allSurahs: Flow<List<SurahEntity>> = quranDao.observeAllSurahs()
    val cachedAyahCount: Flow<Int> = quranDao.observeTotalCachedAyahCount()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (quranDao.countSurahs() < 114) {
            quranDao.insertSurahsIgnore(SurahCatalog.allSurahs)
        }
        val existingFatihah = quranDao.countAyahsInSurah(1)
        if (existingFatihah < 7) {
            quranDao.insertAyahs(OfflineQuranSeeds.starterAyahs)
            quranDao.markSurahDownloaded(1, true)
            quranDao.markSurahDownloaded(103, true)
            quranDao.markSurahDownloaded(112, true)
            quranDao.markSurahDownloaded(113, true)
            quranDao.markSurahDownloaded(114, true)
        }
    }

    fun observeAyahsBySurah(surahNumber: Int): Flow<List<AyahEntity>> =
        quranDao.observeAyahsBySurah(surahNumber)

    fun observeAyahsByJuz(juzNumber: Int): Flow<List<AyahEntity>> =
        quranDao.observeAyahsByJuz(juzNumber)

    fun observeAyahsByPage(pageNumber: Int): Flow<List<AyahEntity>> =
        quranDao.observeAyahsByPage(pageNumber)

    suspend fun searchAyahs(query: String): List<AyahEntity> = withContext(Dispatchers.IO) {
        if (query.isBlank()) emptyList() else quranDao.searchAyahs(query.trim())
    }

    suspend fun fetchSurahIfNeeded(surahNumber: Int, forceRefresh: Boolean = false): Result<Unit> =
        withContext(Dispatchers.IO) {
            val meta = SurahCatalog.getSurah(surahNumber)
                ?: return@withContext Result.failure(IllegalArgumentException("Invalid Surah $surahNumber"))
            val currentCount = quranDao.countAyahsInSurah(surahNumber)
            if (!forceRefresh && currentCount >= meta.ayahCount) {
                quranDao.markSurahDownloaded(surahNumber, true)
                return@withContext Result.success(Unit)
            }
            return@withContext runCatching {
                val response = quranApi.getSurahEditions(surahNumber)
                val body = response.body()
                if (!response.isSuccessful || body == null || body.code != 200 || body.data.isNullOrEmpty()) {
                    throw IllegalStateException("Unable to load Surah ${meta.englishName} (${response.code()})")
                }
                val editions = body.data
                val arabicEdition = editions.getOrNull(0)
                    ?: throw IllegalStateException("Missing Arabic edition")
                val englishEdition = editions.getOrNull(1)
                val urduEdition = editions.getOrNull(2)

                val engByNum = englishEdition?.ayahs?.associateBy { it.numberInSurah }.orEmpty()
                val urdByNum = urduEdition?.ayahs?.associateBy { it.numberInSurah }.orEmpty()

                val entities = arabicEdition.ayahs.map { ar ->
                    AyahEntity(
                        globalNumber = ar.number,
                        surahNumber = surahNumber,
                        numberInSurah = ar.numberInSurah,
                        arabicText = ar.text,
                        englishText = engByNum[ar.numberInSurah]?.text ?: "",
                        urduText = urdByNum[ar.numberInSurah]?.text ?: "",
                        juz = ar.juz,
                        page = ar.page,
                        sajda = false
                    )
                }
                quranDao.insertAyahs(entities)
                quranDao.markSurahDownloaded(surahNumber, true)
            }
        }

    suspend fun downloadAllSurahsForOffline() = withContext(Dispatchers.IO) {
        cancelDownloadRequested = false
        var completed = 0
        _downloadProgress.value = QuranDownloadProgress(
            isDownloading = true,
            completedSurahs = 0,
            totalSurahs = 114
        )
        for (surah in SurahCatalog.allSurahs) {
            if (cancelDownloadRequested) break
            _downloadProgress.value = QuranDownloadProgress(
                isDownloading = true,
                completedSurahs = completed,
                totalSurahs = 114,
                currentSurahName = "${surah.number}. ${surah.englishName}"
            )
            val result = fetchSurahIfNeeded(surah.number, forceRefresh = false)
            if (result.isFailure) {
                _downloadProgress.value = _downloadProgress.value.copy(
                    isDownloading = false,
                    errorMessage = result.exceptionOrNull()?.message ?: "Download interrupted"
                )
                return@withContext
            }
            completed++
        }
        _downloadProgress.value = QuranDownloadProgress(
            isDownloading = false,
            completedSurahs = completed,
            totalSurahs = 114,
            currentSurahName = if (cancelDownloadRequested) "Paused" else "All 114 Surahs Cached",
            errorMessage = null
        )
    }

    fun cancelOfflineDownload() {
        cancelDownloadRequested = true
    }

    suspend fun clearOptionalQuranCache() = withContext(Dispatchers.IO) {
        val keepIds = OfflineQuranSeeds.starterAyahs.map { it.globalNumber }
        quranDao.deleteCachedAyahsExcept(keepIds)
        for (s in SurahCatalog.allSurahs) {
            val keep = s.number in listOf(1, 103, 112, 113, 114)
            quranDao.markSurahDownloaded(s.number, keep)
        }
    }
}
