package com.example.prayer

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date

object PrayerNotificationHelper {
    const val CHANNEL_ID_PRAYER = "prayer_reminders_channel"

    fun ensureChannel(context: Context, soundEnabled: Boolean = true, vibrateEnabled: Boolean = true) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID_PRAYER)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID_PRAYER,
                    context.getString(R.string.prayer_notification_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.prayer_notification_channel_desc)
                    enableVibration(vibrateEnabled)
                    if (!soundEnabled) {
                        setSound(null, null)
                    }
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
}

object PrayerScheduler {
    private const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    private const val EXTRA_PRAYER_ARABIC = "extra_prayer_arabic"

    fun scheduleDailyPrayers(context: Context, prefs: UserPreferences) {
        PrayerNotificationHelper.ensureChannel(
            context,
            soundEnabled = prefs.azanSoundEnabled,
            vibrateEnabled = prefs.azanVibrateEnabled
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = Calendar.getInstance()
        val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }

        val todayTimes = PrayerTimeCalculator.calculate(
            now, prefs.latitude, prefs.longitude, prefs.prayerMethod, prefs.asrMethod
        )
        val tomorrowTimes = PrayerTimeCalculator.calculate(
            tomorrow, prefs.latitude, prefs.longitude, prefs.prayerMethod, prefs.asrMethod
        )

        val enabledMap = mapOf(
            PrayerName.FAJR to prefs.fajrAzanEnabled,
            PrayerName.DHUHR to prefs.dhuhrAzanEnabled,
            PrayerName.ASR to prefs.asrAzanEnabled,
            PrayerName.MAGHRIB to prefs.maghribAzanEnabled,
            PrayerName.ISHA to prefs.ishaAzanEnabled
        )

        val todayMap = todayTimes.obligatoriesOnly().toMap()
        val tomorrowMap = tomorrowTimes.obligatoriesOnly().toMap()

        enabledMap.forEach { (prayer, isEnabled) ->
            val requestCode = 4100 + prayer.ordinal
            val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                putExtra(EXTRA_PRAYER_NAME, prayer.key)
                putExtra(EXTRA_PRAYER_ARABIC, prayer.arabicName)
            }
            val pending = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            alarmManager.cancel(pending)

            if (!isEnabled) return@forEach

            val todayTime = todayMap[prayer]
            val targetTime: Date = if (todayTime != null && todayTime.after(now.time)) {
                todayTime
            } else {
                tomorrowMap[prayer] ?: return@forEach
            }

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            targetTime.time,
                            pending
                        )
                    } else {
                        alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            targetTime.time,
                            pending
                        )
                    }
                } else {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        targetTime.time,
                        pending
                    )
                }
            } catch (_: SecurityException) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    targetTime.time,
                    pending
                )
            }
        }
    }

    internal fun extractPrayerTitle(intent: Intent): Pair<String, String> {
        val name = intent.getStringExtra(EXTRA_PRAYER_NAME) ?: "Salah"
        val arabic = intent.getStringExtra(EXTRA_PRAYER_ARABIC) ?: ""
        return name to arabic
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefsRepo = UserPreferencesRepository(context)
                val prefs = prefsRepo.preferencesFlow.first()
                if (PrayerNotificationHelper.hasNotificationPermission(context)) {
                    PrayerNotificationHelper.ensureChannel(
                        context,
                        prefs.azanSoundEnabled,
                        prefs.azanVibrateEnabled
                    )
                    val (prayerName, arabicName) = PrayerScheduler.extractPrayerTitle(intent)
                    val openIntent = Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    }
                    val contentIntent = PendingIntent.getActivity(
                        context,
                        901,
                        openIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    val notification = NotificationCompat.Builder(
                        context,
                        PrayerNotificationHelper.CHANNEL_ID_PRAYER
                    )
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle("$prayerName ($arabicName) Time")
                        .setContentText("It is time for $prayerName prayer in ${prefs.locationName}.")
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true)
                        .setContentIntent(contentIntent)
                        .apply {
                            if (!prefs.azanSoundEnabled) setSilent(true)
                        }
                        .build()

                    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    manager.notify(5100 + prayerName.hashCode(), notification)
                }
                PrayerScheduler.scheduleDailyPrayers(context, prefs)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val prefs = UserPreferencesRepository(context).preferencesFlow.first()
                    PrayerScheduler.scheduleDailyPrayers(context, prefs)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
