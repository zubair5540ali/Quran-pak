package com.example.prayer

import com.example.data.local.AsrJuristicMethod
import com.example.data.local.PrayerCalcMethod
import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class PrayerName(val key: String, val arabicName: String, val urduName: String) {
    FAJR("Fajr", "الفجر", "فجر"),
    SUNRISE("Sunrise", "الشروق", "طلوع آفتاب"),
    DHUHR("Dhuhr", "الظهر", "ظہر"),
    ASR("Asr", "العصر", "عصر"),
    MAGHRIB("Maghrib", "المغرب", "مغرب"),
    ISHA("Isha", "العشاء", "عشاء")
}

data class DailyPrayerTimes(
    val fajr: Date,
    val sunrise: Date,
    val dhuhr: Date,
    val asr: Date,
    val maghrib: Date,
    val isha: Date
) {
    fun orderedEntries(): List<Pair<PrayerName, Date>> = listOf(
        PrayerName.FAJR to fajr,
        PrayerName.SUNRISE to sunrise,
        PrayerName.DHUHR to dhuhr,
        PrayerName.ASR to asr,
        PrayerName.MAGHRIB to maghrib,
        PrayerName.ISHA to isha
    )

    fun obligatoriesOnly(): List<Pair<PrayerName, Date>> = listOf(
        PrayerName.FAJR to fajr,
        PrayerName.DHUHR to dhuhr,
        PrayerName.ASR to asr,
        PrayerName.MAGHRIB to maghrib,
        PrayerName.ISHA to isha
    )
}

/**
 * Pure astronomical prayer time calculator based on Jean Meeus solar position equations.
 */
object PrayerTimeCalculator {

    fun calculate(
        date: Calendar,
        latitude: Double,
        longitude: Double,
        method: PrayerCalcMethod = PrayerCalcMethod.MWL,
        asrMethod: AsrJuristicMethod = AsrJuristicMethod.SHAFII,
        timeZone: TimeZone = date.timeZone
    ): DailyPrayerTimes {
        val year = date.get(Calendar.YEAR)
        val month = date.get(Calendar.MONTH) + 1
        val day = date.get(Calendar.DAY_OF_MONTH)

        val tzOffsetHours = timeZone.getOffset(date.timeInMillis) / 3600000.0
        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)

        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d

        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = asinDeg(sinDeg(e) * sinDeg(l))

        val solarNoon = fixHour(12.0 + tzOffsetHours - longitude / 15.0 - eqt)

        val sunriseOffset = sunAngleTimeOffset(0.833, latitude, decl)
        val sunriseHours = if (sunriseOffset.isNaN()) 6.0 else solarNoon - sunriseOffset
        val maghribHours = if (sunriseOffset.isNaN()) 18.0 else solarNoon + sunriseOffset

        val fajrOffset = sunAngleTimeOffset(method.fajrAngle, latitude, decl)
        val nightDuration = (sunriseHours + 24.0) - maghribHours
        val fajrHours = if (fajrOffset.isNaN()) {
            sunriseHours - (nightDuration / 7.0)
        } else {
            solarNoon - fajrOffset
        }

        val asrAngle = -arccotDeg(asrMethod.shadowFactor.toDouble() + tanDeg(abs(latitude - decl)))
        val asrOffset = sunAngleTimeOffset(asrAngle, latitude, decl)
        val asrHours = if (asrOffset.isNaN()) solarNoon + 3.5 else solarNoon + asrOffset

        val ishaHours = if (method.ishaMinutesAfterMaghrib != null) {
            maghribHours + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            val ishaOffset = sunAngleTimeOffset(method.ishaAngle, latitude, decl)
            if (ishaOffset.isNaN()) {
                maghribHours + (nightDuration / 7.0)
            } else {
                solarNoon + ishaOffset
            }
        }

        return DailyPrayerTimes(
            fajr = hoursToDate(year, month, day, fajrHours, timeZone),
            sunrise = hoursToDate(year, month, day, sunriseHours, timeZone),
            dhuhr = hoursToDate(year, month, day, solarNoon + (1.0 / 60.0), timeZone),
            asr = hoursToDate(year, month, day, asrHours, timeZone),
            maghrib = hoursToDate(year, month, day, maghribHours, timeZone),
            isha = hoursToDate(year, month, day, ishaHours, timeZone)
        )
    }

    fun nextPrayer(
        now: Date,
        todayTimes: DailyPrayerTimes,
        tomorrowTimes: DailyPrayerTimes
    ): Pair<PrayerName, Date> {
        val candidates = todayTimes.orderedEntries()
        for ((name, time) in candidates) {
            if (time.after(now)) return name to time
        }
        return PrayerName.FAJR to tomorrowTimes.fajr
    }

    private fun sunAngleTimeOffset(angleBelowHorizon: Double, lat: Double, decl: Double): Double {
        val numerator = -sinDeg(angleBelowHorizon) - sinDeg(lat) * sinDeg(decl)
        val denominator = cosDeg(lat) * cosDeg(decl)
        if (abs(denominator) < 1e-9) return Double.NaN
        val cosH = numerator / denominator
        if (cosH < -1.0 || cosH > 1.0) return Double.NaN
        return acosDeg(cosH) / 15.0
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun hoursToDate(
        year: Int,
        month: Int,
        day: Int,
        hours: Double,
        timeZone: TimeZone
    ): Date {
        val normalized = fixHour(hours)
        val totalMinutes = floor(normalized * 60.0 + 0.5).toInt()
        val h = (totalMinutes / 60) % 24
        val m = totalMinutes % 60
        return Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, h)
            set(Calendar.MINUTE, m)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
    }

    private fun fixAngle(a: Double): Double = (a % 360.0 + 360.0) % 360.0
    private fun fixHour(h: Double): Double = (h % 24.0 + 24.0) % 24.0
    private fun sinDeg(d: Double): Double = sin(d * PI / 180.0)
    private fun cosDeg(d: Double): Double = cos(d * PI / 180.0)
    private fun tanDeg(d: Double): Double = tan(d * PI / 180.0)
    private fun asinDeg(x: Double): Double = asin(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun acosDeg(x: Double): Double = acos(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun atan2Deg(y: Double, x: Double): Double = atan2(y, x) * 180.0 / PI
    private fun arccotDeg(x: Double): Double = atan(1.0 / x) * 180.0 / PI
}
