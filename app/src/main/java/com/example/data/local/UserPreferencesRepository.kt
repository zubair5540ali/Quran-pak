package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "quran_hadith_prefs")

enum class AppLanguage(val code: String, val label: String, val nativeLabel: String) {
    ENGLISH("en", "English", "English"),
    URDU("ur", "Urdu", "اردو")
}

enum class AppThemeMode(val label: String) {
    LIGHT("Ivory Light"),
    DARK("Emerald Night"),
    SYSTEM("Follow System")
}

enum class PrayerCalcMethod(
    val displayName: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null
) {
    MWL("Muslim World League", 18.0, 17.0),
    ISNA("ISNA (North America)", 15.0, 15.0),
    UMM_AL_QURA("Umm al-Qura (Makkah)", 18.5, 0.0, 90),
    EGYPT("Egyptian General Authority", 19.5, 17.5),
    KARACHI("University of Islamic Sciences, Karachi", 18.0, 18.0),
    TEHRAN("Institute of Geophysics, Tehran", 17.7, 14.0)
}

enum class AsrJuristicMethod(val displayName: String, val shadowFactor: Int) {
    SHAFII("Standard (Shafi'i, Maliki, Hanbali)", 1),
    HANAFI("Hanafi", 2)
}

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val arabicFontSizeSp: Float = 28f,
    val showEnglishTranslation: Boolean = true,
    val showUrduTranslation: Boolean = true,
    val selectedReciterId: String = "ar.alafasy",
    val playbackSpeed: Float = 1.0f,
    val preferAyahSyncPlayback: Boolean = true,
    val audioBitrateKbps: Int = 128,
    val prayerMethod: PrayerCalcMethod = PrayerCalcMethod.MWL,
    val asrMethod: AsrJuristicMethod = AsrJuristicMethod.SHAFII,
    val latitude: Double = 21.422487,
    val longitude: Double = 39.826206,
    val locationName: String = "Makkah, Saudi Arabia",
    val useDeviceGpsLocation: Boolean = false,
    val fajrAzanEnabled: Boolean = true,
    val dhuhrAzanEnabled: Boolean = true,
    val asrAzanEnabled: Boolean = true,
    val maghribAzanEnabled: Boolean = true,
    val ishaAzanEnabled: Boolean = true,
    val azanSoundEnabled: Boolean = true,
    val azanVibrateEnabled: Boolean = true,
    val wifiOnlyDownloads: Boolean = true,
    val hapticTasbeehEnabled: Boolean = true
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val SHOW_ENGLISH = booleanPreferencesKey("show_english")
        val SHOW_URDU = booleanPreferencesKey("show_urdu")
        val SELECTED_RECITER = stringPreferencesKey("selected_reciter")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val PREFER_AYAH_SYNC = booleanPreferencesKey("prefer_ayah_sync")
        val AUDIO_BITRATE = intPreferencesKey("audio_bitrate")
        val PRAYER_METHOD = stringPreferencesKey("prayer_method")
        val ASR_METHOD = stringPreferencesKey("asr_method")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val LOCATION_NAME = stringPreferencesKey("location_name")
        val USE_GPS = booleanPreferencesKey("use_gps")
        val FAJR_AZAN = booleanPreferencesKey("fajr_azan")
        val DHUHR_AZAN = booleanPreferencesKey("dhuhr_azan")
        val ASR_AZAN = booleanPreferencesKey("asr_azan")
        val MAGHRIB_AZAN = booleanPreferencesKey("maghrib_azan")
        val ISHA_AZAN = booleanPreferencesKey("isha_azan")
        val AZAN_SOUND = booleanPreferencesKey("azan_sound")
        val AZAN_VIBRATE = booleanPreferencesKey("azan_vibrate")
        val WIFI_ONLY = booleanPreferencesKey("wifi_only")
        val HAPTIC_TASBEEH = booleanPreferencesKey("haptic_tasbeeh")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            language = prefs[Keys.LANGUAGE]?.let { code ->
                AppLanguage.entries.firstOrNull { it.code == code }
            } ?: AppLanguage.ENGLISH,
            themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                runCatching { AppThemeMode.valueOf(name) }.getOrNull()
            } ?: AppThemeMode.LIGHT,
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 28f,
            showEnglishTranslation = prefs[Keys.SHOW_ENGLISH] ?: true,
            showUrduTranslation = prefs[Keys.SHOW_URDU] ?: true,
            selectedReciterId = prefs[Keys.SELECTED_RECITER] ?: "ar.alafasy",
            playbackSpeed = prefs[Keys.PLAYBACK_SPEED] ?: 1.0f,
            preferAyahSyncPlayback = prefs[Keys.PREFER_AYAH_SYNC] ?: true,
            audioBitrateKbps = prefs[Keys.AUDIO_BITRATE] ?: 128,
            prayerMethod = prefs[Keys.PRAYER_METHOD]?.let { name ->
                runCatching { PrayerCalcMethod.valueOf(name) }.getOrNull()
            } ?: PrayerCalcMethod.MWL,
            asrMethod = prefs[Keys.ASR_METHOD]?.let { name ->
                runCatching { AsrJuristicMethod.valueOf(name) }.getOrNull()
            } ?: AsrJuristicMethod.SHAFII,
            latitude = prefs[Keys.LATITUDE] ?: 21.422487,
            longitude = prefs[Keys.LONGITUDE] ?: 39.826206,
            locationName = prefs[Keys.LOCATION_NAME] ?: "Makkah, Saudi Arabia",
            useDeviceGpsLocation = prefs[Keys.USE_GPS] ?: false,
            fajrAzanEnabled = prefs[Keys.FAJR_AZAN] ?: true,
            dhuhrAzanEnabled = prefs[Keys.DHUHR_AZAN] ?: true,
            asrAzanEnabled = prefs[Keys.ASR_AZAN] ?: true,
            maghribAzanEnabled = prefs[Keys.MAGHRIB_AZAN] ?: true,
            ishaAzanEnabled = prefs[Keys.ISHA_AZAN] ?: true,
            azanSoundEnabled = prefs[Keys.AZAN_SOUND] ?: true,
            azanVibrateEnabled = prefs[Keys.AZAN_VIBRATE] ?: true,
            wifiOnlyDownloads = prefs[Keys.WIFI_ONLY] ?: true,
            hapticTasbeehEnabled = prefs[Keys.HAPTIC_TASBEEH] ?: true
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = completed }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setArabicFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(20f, 42f) }
    }

    suspend fun setTranslationVisibility(showEnglish: Boolean, showUrdu: Boolean) {
        context.dataStore.edit {
            it[Keys.SHOW_ENGLISH] = showEnglish
            it[Keys.SHOW_URDU] = showUrdu
        }
    }

    suspend fun setSelectedReciter(reciterId: String) {
        context.dataStore.edit { it[Keys.SELECTED_RECITER] = reciterId }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.PLAYBACK_SPEED] = speed }
    }

    suspend fun setPreferAyahSyncPlayback(prefer: Boolean) {
        context.dataStore.edit { it[Keys.PREFER_AYAH_SYNC] = prefer }
    }

    suspend fun setAudioBitrate(bitrate: Int) {
        context.dataStore.edit { it[Keys.AUDIO_BITRATE] = bitrate }
    }

    suspend fun setPrayerMethod(method: PrayerCalcMethod) {
        context.dataStore.edit { it[Keys.PRAYER_METHOD] = method.name }
    }

    suspend fun setAsrMethod(method: AsrJuristicMethod) {
        context.dataStore.edit { it[Keys.ASR_METHOD] = method.name }
    }

    suspend fun setLocation(latitude: Double, longitude: Double, name: String, fromGps: Boolean) {
        context.dataStore.edit {
            it[Keys.LATITUDE] = latitude
            it[Keys.LONGITUDE] = longitude
            it[Keys.LOCATION_NAME] = name
            it[Keys.USE_GPS] = fromGps
        }
    }

    suspend fun setPrayerNotificationEnabled(prayerKey: String, enabled: Boolean) {
        context.dataStore.edit {
            when (prayerKey) {
                "Fajr" -> it[Keys.FAJR_AZAN] = enabled
                "Dhuhr" -> it[Keys.DHUHR_AZAN] = enabled
                "Asr" -> it[Keys.ASR_AZAN] = enabled
                "Maghrib" -> it[Keys.MAGHRIB_AZAN] = enabled
                "Isha" -> it[Keys.ISHA_AZAN] = enabled
            }
        }
    }

    suspend fun setAzanSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AZAN_SOUND] = enabled }
    }

    suspend fun setAzanVibrateEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AZAN_VIBRATE] = enabled }
    }

    suspend fun setWifiOnlyDownloads(wifiOnly: Boolean) {
        context.dataStore.edit { it[Keys.WIFI_ONLY] = wifiOnly }
    }

    suspend fun setHapticTasbeehEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTIC_TASBEEH] = enabled }
    }
}
