package com.example

import com.example.data.catalog.AsmaUlHusnaCatalog
import com.example.data.catalog.DuasAzkarCatalog
import com.example.data.catalog.HadithCatalog
import com.example.data.catalog.OfflineQuranSeeds
import com.example.data.catalog.RecitersCatalog
import com.example.data.catalog.SukoonCatalog
import com.example.data.catalog.SurahCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranDataAndCatalogTest {

    @Test
    fun `quran catalog has exactly 114 surahs totaling 6236 ayahs and 30 juz`() {
        assertEquals(114, SurahCatalog.allSurahs.size)
        assertEquals(6236, SurahCatalog.allSurahs.sumOf { it.ayahCount })
        assertEquals(30, SurahCatalog.allJuz.size)
        assertEquals(1, SurahCatalog.globalAyahNumber(1, 1))
        assertEquals(8, SurahCatalog.globalAyahNumber(2, 1))
        assertEquals(6236, SurahCatalog.globalAyahNumber(114, 6))
    }

    @Test
    fun `offline quran seeds align with surah catalog ayah counts`() {
        val fatihah = OfflineQuranSeeds.starterAyahs.filter { it.surahNumber == 1 }
        assertEquals(7, fatihah.size)
        assertTrue(fatihah.all { it.arabicText.isNotBlank() && it.englishText.isNotBlank() && it.urduText.isNotBlank() })
        val ikhlas = OfflineQuranSeeds.starterAyahs.filter { it.surahNumber == 112 }
        assertEquals(4, ikhlas.size)
    }

    @Test
    fun `asma ul husna has all 99 names with arabic english and urdu`() {
        assertEquals(99, AsmaUlHusnaCatalog.names.size)
        assertEquals((1..99).toList(), AsmaUlHusnaCatalog.names.map { it.number })
        assertTrue(AsmaUlHusnaCatalog.names.all {
            it.arabic.isNotBlank() && it.transliteration.isNotBlank() &&
                it.englishMeaning.isNotBlank() && it.urduMeaning.isNotBlank() && it.explanation.isNotBlank()
        })
    }

    @Test
    fun `hadith catalog covers all 7 collections with valid editions`() {
        val ids = HadithCatalog.collections.map { it.id }.toSet()
        assertEquals(
            setOf("bukhari", "muslim", "tirmidhi", "abudawud", "nasai", "ibnmajah", "riyadussalihin"),
            ids
        )
        assertTrue(HadithCatalog.collections.all { it.chapters.isNotEmpty() && it.arabicTitle.isNotBlank() })
    }

    @Test
    fun `reciters catalog uses verified https stream urls`() {
        assertEquals(7, RecitersCatalog.reciters.size)
        RecitersCatalog.reciters.forEach { reciter ->
            val surahUrl = reciter.surahStreamUrl(1)
            val ayahUrl = reciter.ayahStreamUrl(1, 1, 1)
            assertTrue("Expected HTTPS surah URL for ${reciter.name}", surahUrl.startsWith("https://"))
            assertTrue("Expected HTTPS ayah URL for ${reciter.name}", ayahUrl.startsWith("https://"))
        }
    }

    @Test
    fun `sukoon and duas catalogs cover all required categories`() {
        assertEquals(8, SukoonCatalog.states.size)
        assertEquals(8, DuasAzkarCatalog.categories.size)
        DuasAzkarCatalog.categories.forEach { cat ->
            assertTrue("Missing duas for $cat", DuasAzkarCatalog.duas.any { it.category == cat })
        }
    }
}
