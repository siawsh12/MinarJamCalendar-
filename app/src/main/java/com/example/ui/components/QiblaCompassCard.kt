package com.example.ui.components

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.calendar.AppLanguage
import com.example.data.calendar.DigitStyle
import com.example.data.calendar.toLocalizedDigits
import com.example.ui.theme.LocalIsDarkTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

private const val KAABA_LAT = 21.4225
private const val KAABA_LNG = 39.8262

/**
 * Computes exact great-circle Qibla bearing (degrees clockwise from True North).
 */
fun calculateQiblaBearing(lat: Double, lng: Double): Double {
    val phi1 = Math.toRadians(lat)
    val phi2 = Math.toRadians(KAABA_LAT)
    val deltaLambda = Math.toRadians(KAABA_LNG - lng)
    val y = sin(deltaLambda) * cos(phi2)
    val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
    val bearing = Math.toDegrees(atan2(y, x))
    return (bearing + 360.0) % 360.0
}

/**
 * Computes Haversine distance in kilometers from the given coordinates to the Kaaba.
 */
fun calculateDistanceToKaabaKm(lat: Double, lng: Double): Int {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(KAABA_LAT - lat)
    val dLng = Math.toRadians(KAABA_LNG - lng)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat)) * cos(Math.toRadians(KAABA_LAT)) *
        sin(dLng / 2) * sin(dLng / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return (earthRadiusKm * c).roundToInt()
}

private fun shortestAngleDelta(target: Float, current: Float): Float {
    var diff = (target - current) % 360f
    if (diff > 180f) diff -= 360f
    if (diff < -180f) diff += 360f
    return diff
}

private fun formatThousands(value: Int): String {
    val s = value.toString()
    val out = StringBuilder()
    for (i in s.indices) {
        if (i > 0 && (s.length - i) % 3 == 0) out.append(',')
        out.append(s[i])
    }
    return out.toString()
}

@Composable
fun QiblaCompassCard(
    latitude: Double,
    longitude: Double,
    cityName: String,
    language: AppLanguage,
    digitStyle: DigitStyle,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isDarkTheme = LocalIsDarkTheme.current

    val qiblaBearing = remember(latitude, longitude) {
        calculateQiblaBearing(latitude, longitude)
    }
    val distanceKm = remember(latitude, longitude) {
        calculateDistanceToKaabaKm(latitude, longitude)
    }
    val declination = remember(latitude, longitude) {
        try {
            GeomagneticField(
                latitude.toFloat(),
                longitude.toFloat(),
                0f,
                System.currentTimeMillis()
            ).declination
        } catch (_: Exception) {
            0f
        }
    }

    var deviceAzimuth by remember { mutableFloatStateOf(0f) }
    var hasCompassSensor by remember { mutableStateOf(true) }
    var needsCalibration by remember { mutableStateOf(false) }

    val screenRotation = remember(context) {
        context.getSystemService(DisplayManager::class.java)
            ?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
    }

    DisposableEffect(context, screenRotation, declination) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationVector = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetometer = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (sensorManager == null || (rotationVector == null && (accelerometer == null || magnetometer == null))) {
            hasCompassSensor = false
            onDispose { }
        } else {
            hasCompassSensor = true
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            val rotationMatrix = FloatArray(9)
            val remappedMatrix = FloatArray(9)
            val orientation = FloatArray(3)
            var hasGravity = false
            var hasMagnetic = false

            fun applyOrientationFromMatrix() {
                val (axisX, axisY) = when (screenRotation) {
                    Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                    Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                    Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                }
                val remapped = SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedMatrix)
                val targetMatrix = if (remapped) remappedMatrix else rotationMatrix
                SensorManager.getOrientation(targetMatrix, orientation)
                val azimuthDeg = ((Math.toDegrees(orientation[0].toDouble()).toFloat() + declination) + 360f) % 360f
                val delta = shortestAngleDelta(azimuthDeg, deviceAzimuth)
                deviceAzimuth = (deviceAzimuth + delta * 0.22f + 360f) % 360f
            }

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> {
                            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                            applyOrientationFromMatrix()
                        }

                        Sensor.TYPE_ACCELEROMETER -> {
                            System.arraycopy(event.values, 0, gravity, 0, 3)
                            hasGravity = true
                            if (hasMagnetic && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                                applyOrientationFromMatrix()
                            }
                        }

                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                            hasMagnetic = true
                            if (hasGravity && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                                applyOrientationFromMatrix()
                            }
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                    if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                        needsCalibration = accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE ||
                            accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW
                    }
                }
            }

            if (rotationVector != null) {
                sensorManager.registerListener(listener, rotationVector, SensorManager.SENSOR_DELAY_UI)
            } else {
                sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
                sensorManager.registerListener(listener, magnetometer, SensorManager.SENSOR_DELAY_UI)
            }

            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    var continuousDialAngle by remember { mutableFloatStateOf(0f) }
    val targetDialAngle = if (hasCompassSensor) -deviceAzimuth else 0f
    LaunchedEffect(targetDialAngle) {
        continuousDialAngle += shortestAngleDelta(targetDialAngle, continuousDialAngle)
    }

    val animatedDialRotation by animateFloatAsState(
        targetValue = continuousDialAngle,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
        label = "qibla_dial_rotation"
    )

    val signedQiblaDelta = if (hasCompassSensor) {
        shortestAngleDelta(qiblaBearing.toFloat(), deviceAzimuth)
    } else {
        0f
    }
    val relativeQiblaDiff = if (hasCompassSensor) abs(signedQiblaDelta) else 999f
    val isAligned = hasCompassSensor && relativeQiblaDiff <= 4.5f

    var wasAligned by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    val infiniteTransition = rememberInfiniteTransition(label = "qibla_glow")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "qibla_pulse_alpha"
    )

    val titleText = when (language) {
        AppLanguage.PERSIAN -> "قبله‌نمای هوشمند"
        AppLanguage.PASHTO -> "هوښیار قبله‌نما"
        AppLanguage.ARABIC -> "بوصلة القبلة الذكية"
        AppLanguage.ENGLISH -> "Smart Qibla Compass"
    }

    val alignedLabel = when (language) {
        AppLanguage.PERSIAN -> "رو به قبله"
        AppLanguage.PASHTO -> "د قبلې پر لور"
        AppLanguage.ARABIC -> "نحو القبلة"
        AppLanguage.ENGLISH -> "Aligned"
    }

    val turnHintText = remember(signedQiblaDelta, language, digitStyle, hasCompassSensor, isAligned) {
        if (!hasCompassSensor) ""
        else if (isAligned) "✓ $alignedLabel"
        else {
            val deg = abs(signedQiblaDelta).roundToInt()
            val turnRight = signedQiblaDelta > 0f
            when (language) {
                AppLanguage.PERSIAN -> if (turnRight) "↻ ${deg}° به راست".toLocalizedDigits(digitStyle) else "↺ ${deg}° به چپ".toLocalizedDigits(digitStyle)
                AppLanguage.PASHTO -> if (turnRight) "↻ ${deg}° ښي خوا".toLocalizedDigits(digitStyle) else "↺ ${deg}° کیڼ خوا".toLocalizedDigits(digitStyle)
                AppLanguage.ARABIC -> if (turnRight) "↻ ${deg}° يميناً".toLocalizedDigits(digitStyle) else "↺ ${deg}° يساراً".toLocalizedDigits(digitStyle)
                AppLanguage.ENGLISH -> if (turnRight) "↻ ${deg}° Right" else "↺ ${deg}° Left"
            }
        }
    }

    val bearingTitle = when (language) {
        AppLanguage.PERSIAN -> "زاویه قبله"
        AppLanguage.PASHTO -> "د قبلې زاویه"
        AppLanguage.ARABIC -> "زاوية القبلة"
        AppLanguage.ENGLISH -> "Qibla Bearing"
    }
    val bearingValue = "${qiblaBearing.roundToInt()}°".toLocalizedDigits(digitStyle)

    val distanceTitle = when (language) {
        AppLanguage.PERSIAN -> "فاصله تا کعبه"
        AppLanguage.PASHTO -> "تر کعبې واټن"
        AppLanguage.ARABIC -> "المسافة للكعبة"
        AppLanguage.ENGLISH -> "Distance"
    }
    val distanceUnit = when (language) {
        AppLanguage.PERSIAN -> "کیلومتر"
        AppLanguage.PASHTO -> "کیلومتره"
        AppLanguage.ARABIC -> "كم"
        AppLanguage.ENGLISH -> "km"
    }
    val distanceValue = "${formatThousands(distanceKm)} $distanceUnit".toLocalizedDigits(digitStyle)

    val calibrationHint = when (language) {
        AppLanguage.PERSIAN -> "برای دقت بیشتر، گوشی را افقی نگه داشته و به شکل ۸ حرکت دهید."
        AppLanguage.PASHTO -> "د زیات دقت لپاره، موبایل افقي ونیسئ او د ۸ په شکل یې وګرځوئ."
        AppLanguage.ARABIC -> "لأفضل دقة، أمسك الهاتف أفقياً وحركه على شكل الرقم 8."
        AppLanguage.ENGLISH -> "Hold flat and move in a figure-8 for best accuracy."
    }

    val noSensorText = when (language) {
        AppLanguage.PERSIAN -> "سنسور قطب‌نما در این دستگاه یافت نشد؛ زاویه قبله نسبت به شمال جغرافیایی نمایش داده می‌شود."
        AppLanguage.PASHTO -> "په دې اله کې د قطب‌نما سینسر ونه موندل شو؛ زاویه د شمال پر بنسټ ښودل کېږي."
        AppLanguage.ARABIC -> "مستشعر البوصلة غير متوفر؛ تُعرض الزاوية نسبة إلى الشمال الجغرافي."
        AppLanguage.ENGLISH -> "Compass sensor unavailable; showing bearing relative to True North."
    }

    val cardinalLabels = remember(language) {
        when (language) {
            AppLanguage.ENGLISH -> listOf("N", "E", "S", "W")
            else -> listOf("ش", "شرق", "ج", "غرب")
        }
    }

    // Palette tuned for luxury emerald & antique gold aesthetic in both dark and light themes
    val accentGold = if (isDarkTheme) Color(0xFFFFD54F) else Color(0xFFB37E08)
    val accentGoldDeep = if (isDarkTheme) Color(0xFFC8961E) else Color(0xFF8A5E02)
    val alignedGreen = Color(0xFF00E676)
    val alignedGreenDeep = Color(0xFF008E49)
    val northRed = Color(0xFFFF5A5F)

    val activeAccent by animateColorAsState(
        targetValue = if (isAligned) alignedGreen else accentGold,
        animationSpec = tween(260),
        label = "qibla_accent"
    )
    val activeAccentDeep by animateColorAsState(
        targetValue = if (isAligned) alignedGreenDeep else accentGoldDeep,
        animationSpec = tween(260),
        label = "qibla_accent_deep"
    )

    val cardBrush = if (isDarkTheme) {
        Brush.verticalGradient(
            listOf(Color(0xFF0B2926), Color(0xFF071B19), Color(0xFF051413))
        )
    } else {
        Brush.verticalGradient(
            listOf(Color(0xFFFDFBF5), Color(0xFFF1F8F5), Color(0xFFE7F2ED))
        )
    }

    val dialBgColors = if (isDarkTheme) {
        listOf(Color(0xFF103531), Color(0xFF09211E), Color(0xFF041211))
    } else {
        listOf(Color(0xFFFFFFFF), Color(0xFFF7F4EA), Color(0xFFECE6D6))
    }

    val textPrimary = if (isDarkTheme) Color(0xFFF4F9F7) else Color(0xFF0D2825)
    val textSecondary = textPrimary.copy(alpha = if (isDarkTheme) 0.68f else 0.66f)
    val tickColor = if (isDarkTheme) Color(0xFFDCEEEB).copy(alpha = 0.42f) else Color(0xFF1A3C38).copy(alpha = 0.34f)
    val minorTickColor = if (isDarkTheme) Color(0xFFDCEEEB).copy(alpha = 0.16f) else Color(0xFF1A3C38).copy(alpha = 0.14f)
    val tileBg = if (isDarkTheme) Color.White.copy(alpha = 0.055f) else Color.White.copy(alpha = 0.78f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isAligned) 12.dp else 6.dp,
                shape = RoundedCornerShape(26.dp),
                ambientColor = activeAccent.copy(alpha = 0.25f),
                spotColor = activeAccent.copy(alpha = 0.25f)
            )
            .testTag("qibla_compass_card"),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(
            width = if (isAligned) 1.8.dp else 1.2.dp,
            brush = Brush.linearGradient(
                listOf(
                    activeAccent.copy(alpha = if (isAligned) 0.95f else 0.65f),
                    activeAccent.copy(alpha = 0.18f),
                    activeAccent.copy(alpha = if (isAligned) 0.85f else 0.45f)
                )
            )
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBrush)
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        // Luxury emblem badge
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            activeAccent.copy(alpha = 0.24f),
                                            activeAccent.copy(alpha = 0.06f)
                                        )
                                    )
                                )
                                .border(
                                    width = 1.dp,
                                    color = activeAccent.copy(alpha = 0.55f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(22.dp)) {
                                val c = Offset(size.width / 2f, size.height / 2f)
                                val r = size.minDimension / 2f - 1.dp.toPx()
                                drawCircle(
                                    color = activeAccent.copy(alpha = 0.85f),
                                    radius = r,
                                    center = c,
                                    style = Stroke(width = 1.5.dp.toPx())
                                )
                                val topNeedle = Path().apply {
                                    moveTo(c.x, c.y - r + 2.5.dp.toPx())
                                    lineTo(c.x - 3.dp.toPx(), c.y)
                                    lineTo(c.x + 3.dp.toPx(), c.y)
                                    close()
                                }
                                drawPath(topNeedle, color = activeAccent)
                                val bottomNeedle = Path().apply {
                                    moveTo(c.x, c.y + r - 2.5.dp.toPx())
                                    lineTo(c.x - 2.5.dp.toPx(), c.y)
                                    lineTo(c.x + 2.5.dp.toPx(), c.y)
                                    close()
                                }
                                drawPath(bottomNeedle, color = activeAccent.copy(alpha = 0.35f))
                                drawCircle(color = textPrimary, radius = 1.8.dp.toPx(), center = c)
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = titleText,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (cityName.isNotBlank()) {
                                Text(
                                    text = cityName,
                                    fontSize = 11.5.sp,
                                    color = textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (turnHintText.isNotBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isAligned) {
                                alignedGreen.copy(alpha = if (isDarkTheme) 0.2f else 0.16f)
                            } else {
                                activeAccent.copy(alpha = if (isDarkTheme) 0.13f else 0.12f)
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = activeAccent.copy(alpha = if (isAligned) 0.9f else 0.45f)
                            )
                        ) {
                            Text(
                                text = turnHintText,
                                color = if (isAligned) {
                                    if (isDarkTheme) Color(0xFF69F0AE) else Color(0xFF006E2E)
                                } else {
                                    if (isDarkTheme) accentGold else Color(0xFF7D5600)
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Luxury Multi-Layered Astrolabe Compass Dial
                Box(
                    modifier = Modifier.size(258.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val outerBezelRadius = size.minDimension / 2f - 18.dp.toPx()
                        val dialRadius = outerBezelRadius - 8.dp.toPx()

                        // 1. Ambient pulsing glow halo behind bezel
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    activeAccent.copy(
                                        alpha = if (isAligned) pulseAlpha * 0.55f else if (isDarkTheme) 0.14f else 0.10f
                                    ),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = outerBezelRadius + 18.dp.toPx()
                            ),
                            radius = outerBezelRadius + 18.dp.toPx(),
                            center = center
                        )

                        // 2. Fixed top chevron marker showing front of phone (12 o'clock)
                        val tipY = center.y - outerBezelRadius - 12.dp.toPx()
                        val pointerPath = Path().apply {
                            moveTo(center.x, tipY + 11.dp.toPx())
                            lineTo(center.x - 8.5.dp.toPx(), tipY)
                            lineTo(center.x, tipY + 3.5.dp.toPx())
                            lineTo(center.x + 8.5.dp.toPx(), tipY)
                            close()
                        }
                        drawPath(
                            path = pointerPath,
                            color = if (isAligned) alignedGreen else northRed
                        )

                        // 3. Outer brushed metallic bezel ring
                        drawCircle(
                            brush = Brush.sweepGradient(
                                colors = if (isAligned) {
                                    listOf(
                                        Color(0xFF00E676),
                                        Color(0xFF00A152),
                                        Color(0xFF69F0AE),
                                        Color(0xFF007E3A),
                                        Color(0xFF00E676)
                                    )
                                } else if (isDarkTheme) {
                                    listOf(
                                        Color(0xFFFFE082),
                                        Color(0xFFB6831B),
                                        Color(0xFFFFF3C4),
                                        Color(0xFF8C620F),
                                        Color(0xFFFFE082)
                                    )
                                } else {
                                    listOf(
                                        Color(0xFFD9A62E),
                                        Color(0xFF9C6F12),
                                        Color(0xFFF3D27A),
                                        Color(0xFF7D560A),
                                        Color(0xFFD9A62E)
                                    )
                                },
                                center = center
                            ),
                            radius = outerBezelRadius,
                            center = center
                        )

                        // Crisp inner rim shadow separating bezel from recessed dial
                        drawCircle(
                            color = if (isDarkTheme) Color(0xFF020C0B) else Color(0xFF5D4616).copy(alpha = 0.25f),
                            radius = dialRadius + 2.dp.toPx(),
                            center = center
                        )

                        // 4. Recessed radial dial face
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = dialBgColors,
                                center = Offset(center.x, center.y - dialRadius * 0.22f),
                                radius = dialRadius * 1.18f
                            ),
                            radius = dialRadius,
                            center = center
                        )

                        // 5. Delicate concentric astrolabe rings
                        drawCircle(
                            color = activeAccent.copy(alpha = 0.2f),
                            radius = dialRadius - 21.dp.toPx(),
                            center = center,
                            style = Stroke(width = 0.9.dp.toPx())
                        )
                        drawCircle(
                            color = activeAccent.copy(alpha = 0.14f),
                            radius = dialRadius * 0.56f,
                            center = center,
                            style = Stroke(width = 0.9.dp.toPx())
                        )

                        // 6. Guidance arc from 12 o'clock (phone top) toward Qibla angle
                        if (hasCompassSensor && !isAligned && relativeQiblaDiff <= 180f) {
                            drawArc(
                                color = accentGold.copy(alpha = 0.35f),
                                startAngle = -90f,
                                sweepAngle = signedQiblaDelta,
                                useCenter = false,
                                topLeft = Offset(
                                    center.x - (dialRadius - 5.dp.toPx()),
                                    center.y - (dialRadius - 5.dp.toPx())
                                ),
                                size = Size((dialRadius - 5.dp.toPx()) * 2f, (dialRadius - 5.dp.toPx()) * 2f),
                                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        // 7. Rotating compass rose + Islamic 8-point star + Qibla needle
                        rotate(degrees = animatedDialRotation, pivot = center) {
                            // Subtle etched 8-point Islamic star (Rub el Hizb) in center
                            val starR = dialRadius * 0.44f
                            val starHalf = starR * 0.72f
                            for (rot in listOf(0f, 45f)) {
                                rotate(degrees = rot, pivot = center) {
                                    drawRect(
                                        color = activeAccent.copy(alpha = if (isDarkTheme) 0.14f else 0.18f),
                                        topLeft = Offset(center.x - starHalf, center.y - starHalf),
                                        size = Size(starHalf * 2f, starHalf * 2f),
                                        style = Stroke(width = 1.dp.toPx())
                                    )
                                }
                            }

                            // Precision degree ticks (every 2° hairline, 10° medium, 30° bold, 90° cardinal)
                            for (deg in 0 until 360 step 2) {
                                val rad = Math.toRadians((deg - 90).toDouble())
                                val isCardinal = deg % 90 == 0
                                val isMajor = deg % 30 == 0
                                val isMedium = deg % 10 == 0
                                val tickLen = when {
                                    isCardinal -> 12.dp.toPx()
                                    isMajor -> 8.5.dp.toPx()
                                    isMedium -> 5.5.dp.toPx()
                                    else -> 3.dp.toPx()
                                }
                                val rOuter = dialRadius - 2.dp.toPx()
                                val rInner = rOuter - tickLen
                                val start = Offset(
                                    center.x + rInner * cos(rad).toFloat(),
                                    center.y + rInner * sin(rad).toFloat()
                                )
                                val end = Offset(
                                    center.x + rOuter * cos(rad).toFloat(),
                                    center.y + rOuter * sin(rad).toFloat()
                                )
                                drawLine(
                                    color = when {
                                        deg == 0 -> northRed
                                        isCardinal -> activeAccent.copy(alpha = 0.9f)
                                        isMajor || isMedium -> tickColor
                                        else -> minorTickColor
                                    },
                                    start = start,
                                    end = end,
                                    strokeWidth = when {
                                        isCardinal -> 2.4.dp.toPx()
                                        isMajor -> 1.5.dp.toPx()
                                        isMedium -> 1.1.dp.toPx()
                                        else -> 0.7.dp.toPx()
                                    },
                                    cap = StrokeCap.Round
                                )
                            }

                            // Degree numerals at 30° intervals (skipping cardinals)
                            val degPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                textAlign = Paint.Align.CENTER
                                textSize = 9.sp.toPx()
                                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                                color = if (isDarkTheme) {
                                    android.graphics.Color.argb(150, 215, 235, 232)
                                } else {
                                    android.graphics.Color.argb(165, 30, 58, 54)
                                }
                            }
                            val degRadius = dialRadius - 22.dp.toPx()
                            for (deg in 30 until 360 step 30) {
                                if (deg % 90 == 0) continue
                                val rad = (deg - 90) * PI / 180.0
                                val tx = center.x + degRadius * cos(rad).toFloat()
                                val ty = center.y + degRadius * sin(rad).toFloat() + 3.dp.toPx()
                                val label = deg.toString().toLocalizedDigits(digitStyle)
                                drawContext.canvas.nativeCanvas.drawText(label, tx, ty, degPaint)
                            }

                            // Cardinal labels (N / E / S / W)
                            val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                textAlign = Paint.Align.CENTER
                                textSize = 12.sp.toPx()
                                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                            }
                            val labelRadius = dialRadius - 30.dp.toPx()
                            cardinalLabels.forEachIndexed { idx, label ->
                                val angleRad = (idx * 90 - 90) * PI / 180.0
                                val tx = center.x + labelRadius * cos(angleRad).toFloat()
                                val ty = center.y + labelRadius * sin(angleRad).toFloat() + 4.dp.toPx()
                                cardPaint.color = when {
                                    idx == 0 -> android.graphics.Color.rgb(255, 90, 95)
                                    isDarkTheme -> android.graphics.Color.rgb(232, 245, 242)
                                    else -> android.graphics.Color.rgb(18, 48, 44)
                                }
                                drawContext.canvas.nativeCanvas.drawText(label, tx, ty, cardPaint)
                            }

                            // 8. Ornate Faceted 3D Qibla Pointer Needle + Kaaba Medallion
                            rotate(degrees = qiblaBearing.toFloat(), pivot = center) {
                                val tip = center.y - (dialRadius - 13.dp.toPx())
                                val tail = center.y + dialRadius * 0.34f
                                val halfW = 9.5.dp.toPx()

                                // Soft drop glow underneath needle
                                val fullNeedle = Path().apply {
                                    moveTo(center.x, tip)
                                    lineTo(center.x - halfW, center.y)
                                    lineTo(center.x, tail)
                                    lineTo(center.x + halfW, center.y)
                                    close()
                                }
                                drawPath(
                                    path = fullNeedle,
                                    color = activeAccent.copy(alpha = 0.22f),
                                    style = Stroke(width = 4.dp.toPx())
                                )

                                // Upper-left bright facet
                                val leftHead = Path().apply {
                                    moveTo(center.x, tip)
                                    lineTo(center.x - halfW, center.y)
                                    lineTo(center.x, center.y)
                                    close()
                                }
                                drawPath(leftHead, color = activeAccent)

                                // Upper-right shaded facet (3D metallic depth)
                                val rightHead = Path().apply {
                                    moveTo(center.x, tip)
                                    lineTo(center.x + halfW, center.y)
                                    lineTo(center.x, center.y)
                                    close()
                                }
                                drawPath(rightHead, color = activeAccentDeep)

                                // Counter-tail needle (subtle smoked glass/silver)
                                val tailLeft = Path().apply {
                                    moveTo(center.x, tail)
                                    lineTo(center.x - halfW * 0.72f, center.y)
                                    lineTo(center.x, center.y)
                                    close()
                                }
                                drawPath(
                                    tailLeft,
                                    color = if (isDarkTheme) Color.White.copy(alpha = 0.22f) else Color(0xFF455A57).copy(alpha = 0.35f)
                                )
                                val tailRight = Path().apply {
                                    moveTo(center.x, tail)
                                    lineTo(center.x + halfW * 0.72f, center.y)
                                    lineTo(center.x, center.y)
                                    close()
                                }
                                drawPath(
                                    tailRight,
                                    color = if (isDarkTheme) Color.White.copy(alpha = 0.1f) else Color(0xFF455A57).copy(alpha = 0.18f)
                                )

                                // Kaaba Medallion perched cleanly on the metallic outer bezel ring (zero overlap with labels)
                                val kaabaCenterY = center.y - (dialRadius + 4.dp.toPx())
                                drawCircle(
                                    color = if (isDarkTheme) Color(0xFF0A2421) else Color(0xFFFFFCF3),
                                    radius = 12.5.dp.toPx(),
                                    center = Offset(center.x, kaabaCenterY)
                                )
                                drawCircle(
                                    color = activeAccent,
                                    radius = 12.5.dp.toPx(),
                                    center = Offset(center.x, kaabaCenterY),
                                    style = Stroke(width = 1.6.dp.toPx())
                                )
                                val cubeSize = 13.dp.toPx()
                                val cubeTopLeft = Offset(center.x - cubeSize / 2f, kaabaCenterY - cubeSize / 2f)
                                drawRoundRect(
                                    color = Color(0xFF141414),
                                    topLeft = cubeTopLeft,
                                    size = Size(cubeSize, cubeSize),
                                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                )
                                // Gold Kiswah band
                                drawRect(
                                    color = Color(0xFFFFD54F),
                                    topLeft = Offset(cubeTopLeft.x, cubeTopLeft.y + cubeSize * 0.28f),
                                    size = Size(cubeSize, 2.2.dp.toPx())
                                )
                                // Tiny golden door detail
                                drawRect(
                                    color = Color(0xFFE0B43B),
                                    topLeft = Offset(cubeTopLeft.x + cubeSize * 0.56f, cubeTopLeft.y + cubeSize * 0.56f),
                                    size = Size(2.3.dp.toPx(), 3.6.dp.toPx())
                                )
                            }
                        }

                        // 9. Jewel center pivot cap
                        drawCircle(color = activeAccentDeep, radius = 9.5.dp.toPx(), center = center)
                        drawCircle(color = activeAccent, radius = 7.5.dp.toPx(), center = center)
                        drawCircle(
                            color = if (isDarkTheme) Color(0xFF061E1B) else Color(0xFF154741),
                            radius = 4.2.dp.toPx(),
                            center = center
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.72f),
                            radius = 1.4.dp.toPx(),
                            center = Offset(center.x - 1.3.dp.toPx(), center.y - 1.3.dp.toPx())
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Sleek Two-Column Bento Telemetry Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QiblaMetricTile(
                        label = bearingTitle,
                        value = bearingValue,
                        accent = if (isAligned) {
                            if (isDarkTheme) Color(0xFF69F0AE) else Color(0xFF006E2E)
                        } else {
                            accentGold
                        },
                        containerColor = tileBg,
                        labelColor = textSecondary,
                        borderColor = activeAccent.copy(alpha = 0.28f),
                        modifier = Modifier.weight(1f)
                    )
                    QiblaMetricTile(
                        label = distanceTitle,
                        value = distanceValue,
                        accent = textPrimary,
                        containerColor = tileBg,
                        labelColor = textSecondary,
                        borderColor = activeAccent.copy(alpha = 0.22f),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Subtle calibration / sensor notice
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (!hasCompassSensor || needsCalibration) {
                        MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                    } else {
                        Color.Transparent
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when {
                            !hasCompassSensor -> noSensorText
                            needsCalibration -> "⚠️ $calibrationHint"
                            else -> calibrationHint
                        },
                        fontSize = 11.sp,
                        color = if (!hasCompassSensor || needsCalibration) {
                            MaterialTheme.colorScheme.error
                        } else {
                            textSecondary
                        },
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QiblaMetricTile(
    label: String,
    value: String,
    accent: Color,
    containerColor: Color,
    labelColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor)
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
