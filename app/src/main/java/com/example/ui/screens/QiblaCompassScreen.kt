package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.SensorsOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserPreferences
import com.example.prayer.LocationHelper
import com.example.prayer.QiblaCalculator
import com.example.ui.components.QuranHadithTopBar
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.LuxuryIslamicCard
import com.example.ui.theme.RoyalForestGreen
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun QiblaCompassScreen(
    prefs: UserPreferences,
    onRefreshGps: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }

    val rotationSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) }
    val accelSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    val magSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) }

    val hasHardwareCompass = rotationSensor != null || (accelSensor != null && magSensor != null)

    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM) }
    var hasLiveReading by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onRefreshGps()
    }

    DisposableEffect(hasHardwareCompass) {
        if (!hasHardwareCompass) return@DisposableEffect onDispose {}

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        var hasGravity = false
        var hasMag = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        azimuthDeg = smoothAngle(azimuthDeg, deg)
                        hasLiveReading = true
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMag = true
                    }
                }
                if (rotationSensor == null && hasGravity && hasMag) {
                    if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        azimuthDeg = smoothAngle(azimuthDeg, deg)
                        hasLiveReading = true
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                sensorAccuracy = accuracy
            }
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val qiblaBearing = remember(prefs.latitude, prefs.longitude) {
        QiblaCalculator.qiblaBearingDegrees(prefs.latitude, prefs.longitude)
    }
    val distanceKm = remember(prefs.latitude, prefs.longitude) {
        QiblaCalculator.distanceToKaabaKm(prefs.latitude, prefs.longitude)
    }
    val relativeAngle = ((qiblaBearing - azimuthDeg + 360.0) % 360.0).toFloat()
    val alignedToQibla = hasLiveReading && (relativeAngle < 5f || relativeAngle > 355f)

    Scaffold(
        topBar = {
            QuranHadithTopBar(
                title = "Qibla Compass",
                subtitle = prefs.locationName,
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
                    .testTag("qibla_compass_screen"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_qibla_horizon),
                    contentDescription = "Qibla sanctuary horizon artwork",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(18.dp))
                )

                if (!hasHardwareCompass) {
                    LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.SensorsOff,
                                contentDescription = "Compass sensors unavailable",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Compass Sensor Unavailable",
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "This device does not report a magnetometer or rotation-vector sensor, so a live compass cannot be displayed. Your true geographic Qibla bearing from ${prefs.locationName} is ${qiblaBearing.roundToInt()}° (${QiblaCalculator.cardinalDirection(qiblaBearing)}).",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = if (alignedToQibla) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(
                            width = if (alignedToQibla) 2.dp else 1.dp,
                            color = AntiqueGold
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (alignedToQibla) "Facing Qibla" else "Rotate Device Flat",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (alignedToQibla) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(14.dp))

                            Box(
                                modifier = Modifier.size(240.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val center = Offset(size.width / 2f, size.height / 2f)
                                    val radius = size.minDimension / 2f - 10.dp.toPx()

                                    // Outer compass bezel
                                    drawCircle(
                                        color = AntiqueGold,
                                        radius = radius,
                                        center = center,
                                        style = Stroke(width = 4.dp.toPx())
                                    )
                                    drawCircle(
                                        color = RoyalForestGreen.copy(alpha = 0.08f),
                                        radius = radius - 6.dp.toPx(),
                                        center = center
                                    )

                                    // Rotate compass dial by -azimuthDeg so North aligns to magnetic/true north
                                    rotate(degrees = -azimuthDeg, pivot = center) {
                                        for (deg in 0 until 360 step 15) {
                                            val len = if (deg % 90 == 0) 14.dp.toPx() else 7.dp.toPx()
                                            rotate(degrees = deg.toFloat(), pivot = center) {
                                                drawLine(
                                                    color = if (deg == 0) Color(0xFFB3261E) else AntiqueGold,
                                                    start = Offset(center.x, center.y - radius + 4.dp.toPx()),
                                                    end = Offset(center.x, center.y - radius + 4.dp.toPx() + len),
                                                    strokeWidth = if (deg % 90 == 0) 3.dp.toPx() else 1.5.dp.toPx()
                                                )
                                            }
                                        }
                                    }

                                    // Qibla needle rotated by relativeAngle
                                    rotate(degrees = relativeAngle, pivot = center) {
                                        val needlePath = Path().apply {
                                            moveTo(center.x, center.y - radius + 22.dp.toPx())
                                            lineTo(center.x - 14.dp.toPx(), center.y + 10.dp.toPx())
                                            lineTo(center.x, center.y)
                                            lineTo(center.x + 14.dp.toPx(), center.y + 10.dp.toPx())
                                            close()
                                        }
                                        drawPath(needlePath, color = RoyalForestGreen)
                                        drawCircle(
                                            color = AntiqueGold,
                                            radius = 8.dp.toPx(),
                                            center = center
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(10.dp))

                            if (sensorAccuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW) {
                                Text(
                                    text = "Calibration tip: Move your phone gently in a figure-8 motion away from magnetic cases.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Bearing & Kaaba distance stats
                LuxuryIslamicCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Qibla Bearing", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "${qiblaBearing.roundToInt()}° ${QiblaCalculator.cardinalDirection(qiblaBearing)}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Distance to Kaaba", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "${distanceKm.roundToInt()} km",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        if (LocationHelper.hasLocationPermission(context)) {
                            onRefreshGps()
                        } else {
                            permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (LocationHelper.hasLocationPermission(context)) "Update GPS Location"
                        else "Allow Location for Accurate Bearing"
                    )
                }
            }
        }
    }
}

private fun smoothAngle(current: Float, target: Float): Float {
    var diff = (target - current + 540f) % 360f - 180f
    if (abs(diff) < 0.5f) return current
    return (current + diff * 0.25f + 360f) % 360f
}
