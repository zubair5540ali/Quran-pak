package com.example.data.repository

import com.example.data.catalog.HadithCatalog
import com.example.data.local.HadithDao
import com.example.data.local.HadithEntity
import com.example.data.remote.HadithApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONObject

class HadithRepository(
    private val hadithDao: HadithDao,
    private val hadithApi: HadithApiService
) {
    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        hadithDao.insertHadiths(HadithCatalog.starterHadiths)
    }

    fun observeHadithsByCollection(collectionId: String): Flow<List<HadithEntity>> =
        hadithDao.observeHadithsByCollection(collectionId)

    fun observeHadithsByChapter(collectionId: String, chapterNumber: Int): Flow<List<HadithEntity>> =
        hadithDao.observeHadithsByChapter(collectionId, chapterNumber)

    fun observeCachedCount(collectionId: String): Flow<Int> =
        hadithDao.observeCachedCount(collectionId)

    suspend fun getHadithById(id: String): HadithEntity? = withContext(Dispatchers.IO) {
        hadithDao.getHadithById(id)
    }

    suspend fun searchInCollection(collectionId: String, query: String): List<HadithEntity> =
        withContext(Dispatchers.IO) {
            if (query.isBlank()) emptyList()
            else hadithDao.searchHadithsInCollection(collectionId, query.trim())
        }

    suspend fun loadChapterOnDemand(collectionId: String, chapterNumber: Int): Result<Int> =
        withContext(Dispatchers.IO) {
            val collection = HadithCatalog.getCollection(collectionId)
            val chapterInfo = collection.chapters.firstOrNull { it.number == chapterNumber }
            val chapterTitle = chapterInfo?.title ?: "Book $chapterNumber"

            return@withContext runCatching {
                val engResp = hadithApi.getSectionRaw(collection.apiEnglishEdition, chapterNumber)
                val araResp = runCatching { hadithApi.getSectionRaw(collection.apiArabicEdition, chapterNumber) }.getOrNull()
                val urdResp = runCatching { hadithApi.getSectionRaw(collection.apiUrduEdition, chapterNumber) }.getOrNull()

                val engBody = engResp.body()?.string()
                if (!engResp.isSuccessful || engBody.isNullOrBlank()) {
                    throw IllegalStateException("Unable to load chapter $chapterNumber (${engResp.code()})")
                }

                val engMap = parseHadithSectionJson(engBody)
                val araMap = araResp?.takeIf { it.isSuccessful }?.body()?.string()?.let { parseHadithSectionJson(it) }.orEmpty()
                val urdMap = urdResp?.takeIf { it.isSuccessful }?.body()?.string()?.let { parseHadithSectionJson(it) }.orEmpty()

                val entities = engMap.entries.mapNotNull { (num, engItem) ->
                    if (engItem.text.isBlank()) return@mapNotNull null
                    val araText = araMap[num]?.text.orEmpty()
                    val urdText = urdMap[num]?.text.orEmpty()
                    HadithEntity(
                        id = "$collectionId:$num",
                        collectionId = collectionId,
                        chapterNumber = chapterNumber,
                        chapterTitle = chapterTitle,
                        hadithNumber = num,
                        arabicText = araText,
                        englishText = engItem.text,
                        urduText = urdText,
                        narrator = "",
                        reference = "${collection.title} $num",
                        grade = engItem.grade
                    )
                }
                if (entities.isNotEmpty()) {
                    hadithDao.insertHadiths(entities)
                }
                entities.size
            }
        }

    suspend fun clearCollectionCache(collectionId: String) = withContext(Dispatchers.IO) {
        hadithDao.deleteCollectionCache(collectionId)
        val starters = HadithCatalog.starterHadiths.filter { it.collectionId == collectionId }
        if (starters.isNotEmpty()) {
            hadithDao.insertHadiths(starters)
        }
    }

    private data class ParsedHadithItem(
        val text: String,
        val grade: String
    )

    private fun parseHadithSectionJson(rawJson: String): Map<Int, ParsedHadithItem> {
        val root = JSONObject(rawJson)
        val array = root.optJSONArray("hadiths") ?: return emptyMap()
        val map = LinkedHashMap<Int, ParsedHadithItem>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val number = obj.optInt("hadithnumber", 0)
            if (number <= 0) continue
            val text = obj.optString("text", "").trim()
            val gradesArr = obj.optJSONArray("grades")
            var grade = ""
            if (gradesArr != null && gradesArr.length() > 0) {
                val firstGrade = gradesArr.optJSONObject(0)
                grade = firstGrade?.optString("grade", "")?.trim().orEmpty()
            }
            map[number] = ParsedHadithItem(text = text, grade = grade)
        }
        return map
    }
}
