package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.catalog.HadithCatalog
import com.example.data.local.AppDatabase
import com.example.data.local.BookmarkEntity
import com.example.data.remote.NetworkClient
import com.example.data.repository.HadithRepository
import com.example.data.repository.LibraryRepository
import com.example.data.repository.QuranRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var quranRepo: QuranRepository
    private lateinit var hadithRepo: HadithRepository
    private lateinit var libraryRepo: LibraryRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        quranRepo = QuranRepository(db.quranDao(), NetworkClient.quranApi)
        hadithRepo = HadithRepository(db.hadithDao(), NetworkClient.hadithApi)
        libraryRepo = LibraryRepository(
            context = context,
            userLibraryDao = db.userLibraryDao(),
            spiritualDao = db.spiritualDao(),
            audioLibraryDao = db.audioLibraryDao(),
            okHttpClient = NetworkClient.okHttpClient
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name matches Quran and Hadith branding`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("Quran & Hadith", appName)
    }

    @Test
    fun `quran seeding populates all 114 surahs and offline verses`() = runTest {
        quranRepo.ensureSeeded()
        val surahs = quranRepo.allSurahs.first()
        assertEquals(114, surahs.size)
        val fatihah = quranRepo.observeAyahsBySurah(1).first()
        assertEquals(7, fatihah.size)
    }

    @Test
    fun `hadith seeding and search work offline`() = runTest {
        hadithRepo.ensureSeeded()
        val results = hadithRepo.searchInCollection("bukhari", "1")
        assertTrue(results.any { it.hadithNumber == 1 })
        assertEquals(HadithCatalog.collections.size, 7)
    }

    @Test
    fun `tasbeeh counter bookmarks notes and reading progress persist`() = runTest {
        libraryRepo.ensureTasbeehInitialized()
        libraryRepo.incrementTasbeeh()
        libraryRepo.incrementTasbeeh()
        val state = libraryRepo.tasbeehState.first()
        assertNotNull(state)
        assertEquals(2, state?.currentCount)
        assertEquals(2, state?.todayTotal)

        libraryRepo.setBookmarked(
            BookmarkEntity(
                id = "quran:1:1",
                type = "QURAN",
                title = "Al-Fatihah • Ayah 1",
                subtitle = "In the name of Allah",
                arabicPreview = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                primaryNumber = 1,
                secondaryNumber = 1
            ),
            bookmarked = true
        )
        assertEquals(1, libraryRepo.bookmarks.first().size)

        libraryRepo.saveNote(1, 1, "Al-Fatihah 1:1", "Opening verse reflection")
        assertEquals(1, libraryRepo.notes.first().size)

        libraryRepo.updateReadingProgress(1, "Al-Fatihah", 5, 7)
        val progress = libraryRepo.lastReadingProgress.first()
        assertEquals(1, progress?.surahNumber)
        assertEquals(5, progress?.ayahNumber)
    }
}
