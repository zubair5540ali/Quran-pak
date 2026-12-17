package com.example

import com.example.data.local.AsrJuristicMethod
import com.example.data.local.PrayerCalcMethod
import com.example.prayer.HijriCalendar
import com.example.prayer.PrayerTimeCalculator
import com.example.prayer.QiblaCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class PrayerAndQiblaCalculatorTest {

    @Test
    fun `qibla bearing and kaaba distance are accurate for london and karachi`() {
        // London -> Kaaba is Southeast (~118-120 deg), ~4,790 km
        val londonBearing = QiblaCalculator.qiblaBearingDegrees(51.5074, -0.1278)
        val londonDist = QiblaCalculator.distanceToKaabaKm(51.5074, -0.1278)
        assertTrue("London Qibla bearing $londonBearing out of expected range", londonBearing in 115.0..123.0)
        assertTrue("London distance $londonDist out of expected range", londonDist in 4700.0..4900.0)

        // Karachi -> Kaaba is West (~267 deg), ~2,810 km
        val karachiBearing = QiblaCalculator.qiblaBearingDegrees(24.8607, 67.0011)
        val karachiDist = QiblaCalculator.distanceToKaabaKm(24.8607, 67.0011)
        assertTrue("Karachi Qibla bearing $karachiBearing out of expected range", karachiBearing in 260.0..272.0)
        assertTrue("Karachi distance $karachiDist out of expected range", karachiDist in 2750.0..2900.0)
    }

    @Test
    fun `prayer times are strictly chronological and hanafi asr is later than shafii`() {
        val tz = TimeZone.getTimeZone("Asia/Riyadh")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.JUNE, 15, 12, 0, 0)
        }
        val shafii = PrayerTimeCalculator.calculate(
            cal, 21.4225, 39.8262, PrayerCalcMethod.UMM_AL_QURA, AsrJuristicMethod.SHAFII, tz
        )
        val hanafi = PrayerTimeCalculator.calculate(
            cal, 21.4225, 39.8262, PrayerCalcMethod.UMM_AL_QURA, AsrJuristicMethod.HANAFI, tz
        )

        assertTrue(shafii.fajr.before(shafii.sunrise))
        assertTrue(shafii.sunrise.before(shafii.dhuhr))
        assertTrue(shafii.dhuhr.before(shafii.asr))
        assertTrue(shafii.asr.before(shafii.maghrib))
        assertTrue(shafii.maghrib.before(shafii.isha))
        assertTrue("Hanafi Asr must be after Shafi'i Asr", hanafi.asr.after(shafii.asr))
    }

    @Test
    fun `high latitude summer calculation falls back safely without inverted times`() {
        val tz = TimeZone.getTimeZone("Europe/London")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.JUNE, 21, 12, 0, 0)
        }
        val times = PrayerTimeCalculator.calculate(
            cal, 51.5074, -0.1278, PrayerCalcMethod.MWL, AsrJuristicMethod.SHAFII, tz
        )
        assertTrue(times.fajr.before(times.sunrise))
        assertTrue(times.sunrise.before(times.dhuhr))
        assertTrue(times.dhuhr.before(times.asr))
        assertTrue(times.asr.before(times.maghrib))
        assertTrue(times.maghrib.before(times.isha))
    }

    @Test
    fun `hijri calendar produces valid day month year`() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 16)
        }
        val hijri = HijriCalendar.fromGregorian(cal)
        assertTrue(hijri.year in 1445..1450)
        assertTrue(hijri.month in 1..12)
        assertTrue(hijri.day in 1..30)
        assertEquals(true, hijri.formattedEnglish().isNotBlank())
    }
}
