package com.example.prayer

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class CityPreset(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
) {
    val displayLabel: String get() = "$name, $country"
}

object LocationHelper {
    val presetCities: List<CityPreset> = listOf(
        CityPreset("Makkah", "Saudi Arabia", 21.4225, 39.8262),
        CityPreset("Madinah", "Saudi Arabia", 24.4672, 39.6111),
        CityPreset("Islamabad", "Pakistan", 33.6844, 73.0479),
        CityPreset("Lahore", "Pakistan", 31.5204, 74.3587),
        CityPreset("Karachi", "Pakistan", 24.8607, 67.0011),
        CityPreset("London", "United Kingdom", 51.5074, -0.1278),
        CityPreset("New York", "United States", 40.7128, -74.0060),
        CityPreset("Toronto", "Canada", 43.6532, -79.3832),
        CityPreset("Dubai", "UAE", 25.2048, 55.2708),
        CityPreset("Istanbul", "Türkiye", 41.0082, 28.9784),
        CityPreset("Cairo", "Egypt", 30.0444, 31.2357),
        CityPreset("Kuala Lumpur", "Malaysia", 3.1390, 101.6869),
        CityPreset("Jakarta", "Indonesia", -6.2088, 106.8456),
        CityPreset("Sydney", "Australia", -33.8688, 151.2093)
    )

    fun hasLocationPermission(context: Context): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): Result<Triple<Double, Double, String>> {
        if (!hasLocationPermission(context)) {
            return Result.failure(SecurityException("Location permission not granted"))
        }
        val fused = LocationServices.getFusedLocationProviderClient(context)
        val loc = suspendCancellableCoroutine<android.location.Location?> { cont ->
            fused.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                .addOnSuccessListener { location ->
                    if (location != null) {
                        cont.resume(location)
                    } else {
                        fused.lastLocation
                            .addOnSuccessListener { last -> cont.resume(last) }
                            .addOnFailureListener { cont.resume(null) }
                    }
                }
                .addOnFailureListener {
                    fused.lastLocation
                        .addOnSuccessListener { last -> cont.resume(last) }
                        .addOnFailureListener { cont.resume(null) }
                }
        } ?: return Result.failure(IllegalStateException("Location unavailable. Please pick a city manually."))

        val label = reverseGeocodeLabel(context, loc.latitude, loc.longitude)
        return Result.success(Triple(loc.latitude, loc.longitude, label))
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocodeLabel(
        context: Context,
        lat: Double,
        lon: Double
    ): String = withContext(Dispatchers.IO) {
        val fallback = String.format(Locale.US, "%.2f°, %.2f°", lat, lon)
        if (!Geocoder.isPresent()) return@withContext fallback
        return@withContext runCatching {
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(lat, lon, 1) { addresses ->
                        val first = addresses.firstOrNull()
                        val city = first?.locality ?: first?.subAdminArea ?: first?.adminArea
                        val country = first?.countryName
                        val formatted = listOfNotNull(city, country).joinToString(", ")
                        cont.resume(formatted.ifBlank { fallback })
                    }
                }
            } else {
                val addresses = geocoder.getFromLocation(lat, lon, 1)
                val first = addresses?.firstOrNull()
                val city = first?.locality ?: first?.subAdminArea ?: first?.adminArea
                val country = first?.countryName
                listOfNotNull(city, country).joinToString(", ").ifBlank { fallback }
            }
        }.getOrDefault(fallback)
    }
}
