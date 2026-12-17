package com.example.data.remote

import com.squareup.moshi.JsonClass
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

@JsonClass(generateAdapter = true)
data class AlQuranEditionsResponse(
    val code: Int,
    val status: String,
    val data: List<AlQuranSurahData>?
)

@JsonClass(generateAdapter = true)
data class AlQuranSurahData(
    val number: Int,
    val name: String,
    val englishName: String,
    val numberOfAyahs: Int,
    val ayahs: List<AlQuranAyahDto>
)

@JsonClass(generateAdapter = true)
data class AlQuranAyahDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val juz: Int,
    val page: Int
)

interface QuranApiService {
    @GET("surah/{surahNumber}/editions/quran-uthmani,en.sahih,ur.jalandhry")
    suspend fun getSurahEditions(
        @Path("surahNumber") surahNumber: Int
    ): Response<AlQuranEditionsResponse>
}

interface HadithApiService {
    @GET("editions/{edition}/sections/{section}.json")
    suspend fun getSectionRaw(
        @Path("edition") edition: String,
        @Path("section") section: Int
    ): Response<ResponseBody>
}
