package com.example.prayer

import java.util.Calendar
import kotlin.math.floor

data class HijriDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val monthNameEnglish: String,
    val monthNameArabic: String
) {
    fun formattedEnglish(): String = "$day $monthNameEnglish $year AH"
    fun formattedArabic(): String = "$day $monthNameArabic $year هـ"
}

object HijriCalendar {
    private val englishMonths = listOf(
        "Muharram", "Safar", "Rabi al-Awwal", "Rabi al-Thani",
        "Jumada al-Awwal", "Jumada al-Thani", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhul Qi'dah", "Dhul Hijjah"
    )

    private val arabicMonths = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    /**
     * Kuwaiti tabular Islamic calendar algorithm aligned with civil Hijri dates.
     */
    fun fromGregorian(calendar: Calendar): HijriDate {
        var day = calendar.get(Calendar.DAY_OF_MONTH).toDouble()
        var month = (calendar.get(Calendar.MONTH) + 1).toDouble()
        var year = calendar.get(Calendar.YEAR).toDouble()

        var m = month
        var y = year
        if (m < 3) {
            y -= 1
            m += 12
        }

        var a = floor(y / 100.0)
        var b = 2 - a + floor(a / 4.0)
        if (y < 1583) b = 0.0
        if (y == 1582.0) {
            if (m > 10) b = -10.0
            if (m == 10.0) {
                b = 0.0
                if (day > 4) b = -10.0
            }
        }

        val jd = floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524

        b = 0.0
        if (jd > 2299160) {
            a = floor((jd - 1867216.25) / 36524.25)
            b = 1 + a - floor(a / 4.0)
        }

        val bb = jd + b + 1524
        var cc = floor((bb - 122.1) / 365.25)
        val dd = floor(365.25 * cc)
        val ee = floor((bb - dd) / 30.6001)
        day = (bb - dd) - floor(30.6001 * ee)
        month = ee - 1
        if (ee > 13) {
            cc += 1
            month = ee - 13
        }
        year = cc - 4716

        val iyear = 10631.0 / 30.0
        val epochastro = 1948084.0
        val shift1 = 8.01 / 60.0

        var z = jd - epochastro
        val cyc = floor(z / 10631.0)
        z -= 10631 * cyc
        val j = floor((z - shift1) / iyear)
        val iy = 30 * cyc + j
        z -= floor(j * iyear + shift1)
        var im = floor((z + 28.5001) / 29.5)
        if (im == 13.0) im = 12.0
        val id = z - floor(29.5001 * im - 29)

        val hMonth = im.toInt().coerceIn(1, 12)
        val hDay = id.toInt().coerceIn(1, 30)
        val hYear = iy.toInt()

        return HijriDate(
            day = hDay,
            month = hMonth,
            year = hYear,
            monthNameEnglish = englishMonths[hMonth - 1],
            monthNameArabic = arabicMonths[hMonth - 1]
        )
    }
}
