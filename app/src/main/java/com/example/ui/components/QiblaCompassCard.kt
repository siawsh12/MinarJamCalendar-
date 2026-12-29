package com.example.ui.components

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
    val view = LocalView.current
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

    val screenRotation = view.display?.rotation ?: Surface.ROTATION_0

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
                // Light low-pass smoothing to avoid jitter
                val delta = shortestAngleDelta(azimuthDeg, deviceAzimuth)
                deviceAzimuth = (deviceAzimuth + delta * 0.25f + 360f) % 360f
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

    // Track continuous dial angle so animation never wraps backwards
    var continuousDialAngle by remember { mutableFloatStateOf(0f) }
    val targetDialAngle = if (hasCompassSensor) -deviceAzimuth else 0f
    LaunchedEffect(targetDialAngle) {
        continuousDialAngle += shortestAngleDelta(targetDialAngle, continuousDialAngle)
    }

    val animatedDialRotation by animateFloatAsState(
        targetValue = continuousDialAngle,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "qibla_dial_rotation"
    )

    val relativeQiblaDiff = if (hasCompassSensor) {
        abs(shortestAngleDelta(qiblaBearing.toFloat(), deviceAzimuth))
    } else {
        999f
    }
    val isAligned = hasCompassSensor && relativeQiblaDiff <= 5f

    var wasAligned by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    val titleText = when (language) {
        AppLanguage.PERSIAN -> "قبله‌نمای هوشمند"
        AppLanguage.PASHTO -> "هوښیار قبله‌نما"
        AppLanguage.ARABIC -> "بوصلة القبلة الذكية"
        AppLanguage.ENGLISH -> "Smart Qibla Compass"
    }

    val alignedLabel = when (language) {
        AppLanguage.PERSIAN -> "دقیقاً رو به قبله هستید"
        AppLanguage.PASHTO -> "تاسو دقیق د قبلې پر لور یاست"
        AppLanguage.ARABIC -> "أنت تتجه نحو القبلة بدقة"
        AppLanguage.ENGLISH -> "Aligned with Qibla"
    }

    val bearingLabel = when (language) {
        AppLanguage.PERSIAN -> "زاویه قبله: ${qiblaBearing.roundToInt()}°".toLocalizedDigits(digitStyle)
        AppLanguage.PASHTO -> "د قبلې زاویه: ${qiblaBearing.roundToInt()}°".toLocalizedDigits(digitStyle)
        AppLanguage.ARABIC -> "زاوية القبلة: ${qiblaBearing.roundToInt()}°".toLocalizedDigits(digitStyle)
        AppLanguage.ENGLISH -> "Qibla Bearing: ${qiblaBearing.roundToInt()}°"
    }

    val distanceLabel = when (language) {
        AppLanguage.PERSIAN -> "فاصله تا کعبه: $distanceKm کیلومتر".toLocalizedDigits(digitStyle)
        AppLanguage.PASHTO -> "تر کعبې واټن: $distanceKm کیلومتره".toLocalizedDigits(digitStyle)
        AppLanguage.ARABIC -> "المسافة إلى الكعبة: $distanceKm كم".toLocalizedDigits(digitStyle)
        AppLanguage.ENGLISH -> "Distance to Kaaba: $distanceKm km"
    }

    val calibrationHint = when (language) {
        AppLanguage.PERSIAN -> "برای دقت بیشتر، گوشی را به صورت افقی نگه دارید و به شکل ۸ بچرخانید."
        AppLanguage.PASHTO -> "د زیات دقت لپاره، موبایل په افقي ډول ونیسئ او د ۸ په شکل یې وګرځوئ."
        AppLanguage.ARABIC -> "للحصول على أفضل دقة، أمسك الهاتف أفقياً وحركه على شكل رقم 8."
        AppLanguage.ENGLISH -> "Hold your phone flat and move in a figure-8 to calibrate."
    }

    val noSensorText = when (language) {
        AppLanguage.PERSIAN -> "سنسور قطب‌نما در این دستگاه یافت نشد؛ زاویه قبله نسبت به شمال جغرافیایی نمایش داده شده است."
        AppLanguage.PASHTO -> "په دې اله کې د قطب‌نما سینسر ونه موندل شو؛ زاویه د جغرافیایي شمال پر بنسټ ښودل کېږي."
        AppLanguage.ARABIC -> "لم يتم العثور على مستشعر البوصلة في هذا الجهاز؛ تُعرض زاوية القبلة نسبة إلى الشمال الجغرافي."
        AppLanguage.ENGLISH -> "Compass sensor unavailable on this device; showing Qibla bearing relative to True North."
    }

    val cardinalLabels = remember(language) {
        when (language) {
            AppLanguage.ENGLISH -> listOf("N", "E", "S", "W")
            else -> listOf("ش", "شرق", "ج", "غرب")
        }
    }

    val accentGold = if (isDarkTheme) Color(0xFFFFD54F) else Color(0xFFB8860B)
    val alignedGreen = Color(0xFF00C853)
    val ringColor = if (isAligned) alignedGreen else accentGold
    val cardBg = if (isDarkTheme) Color(0xFF0D2624) else Color(0xFFF6FBF9)
    val dialBg = if (isDarkTheme) Color(0xFF071A19) else Color(0xFFFFFFFF)
    val tickColor = if (isDarkTheme) Color.White.copy(alpha = 0.45f) else Color(0xFF1F3B38).copy(alpha = 0.4f)
    val textPrimary = if (isDarkTheme) Color.White else Color(0xFF0F2927)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("qibla_compass_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(
            width = if (isAligned) 2.dp else 1.2.dp,
            color = ringColor.copy(alpha = if (isAligned) 0.9f else 0.55f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Canvas(modifier = Modifier.size(24.dp)) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension / 2f - 1.5.dp.toPx()
                        drawCircle(color = ringColor, radius = r, center = c, style = Stroke(width = 2.dp.toPx()))
                        val needle = Path().apply {
                            moveTo(c.x, c.y - r + 4.dp.toPx())
                            lineTo(c.x - 3.5.dp.toPx(), c.y + 1.dp.toPx())
                            lineTo(c.x + 3.5.dp.toPx(), c.y + 1.dp.toPx())
                            close()
                        }
                        drawPath(needle, color = ringColor)
                        drawCircle(color = ringColor, radius = 2.dp.toPx(), center = c)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = titleText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = textPrimary
                        )
                        if (cityName.isNotBlank()) {
                            Text(
                                text = cityName,
                                fontSize = 11.5.sp,
                                color = textPrimary.copy(alpha = 0.68f)
                            )
                        }
                    }
                }

                if (isAligned) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = alignedGreen.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, alignedGreen)
                    ) {
                        Text(
                            text = "✓ $alignedLabel",
                            color = if (isDarkTheme) Color(0xFF69F0AE) else Color(0xFF006E2E),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Compass Dial
            Box(
                modifier = Modifier.size(220.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2f - 14.dp.toPx()

                    // Fixed top indicator showing front of phone
                    val topTriangle = Path().apply {
                        moveTo(center.x, 2.dp.toPx())
                        lineTo(center.x - 8.dp.toPx(), 13.dp.toPx())
                        lineTo(center.x + 8.dp.toPx(), 13.dp.toPx())
                        close()
                    }
                    drawPath(topTriangle, color = if (isAligned) alignedGreen else Color(0xFFFF5252))

                    // Dial background and border ring
                    drawCircle(color = dialBg, radius = radius, center = center)
                    drawCircle(
                        color = ringColor.copy(alpha = if (isAligned) 0.9f else 0.6f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 3.dp.toPx())
                    )

                    // Rotating compass rose + Qibla arrow
                    rotate(degrees = animatedDialRotation, pivot = center) {
                        for (deg in 0 until 360 step 5) {
                            val rad = Math.toRadians((deg - 90).toDouble())
                            val isMajor = deg % 30 == 0
                            val isCardinal = deg % 90 == 0
                            val tickLen = when {
                                isCardinal -> 13.dp.toPx()
                                isMajor -> 9.dp.toPx()
                                else -> 5.dp.toPx()
                            }
                            val start = Offset(
                                center.x + (radius - tickLen) * cos(rad).toFloat(),
                                center.y + (radius - tickLen) * sin(rad).toFloat()
                            )
                            val end = Offset(
                                center.x + (radius - 2.dp.toPx()) * cos(rad).toFloat(),
                                center.y + (radius - 2.dp.toPx()) * sin(rad).toFloat()
                            )
                            drawLine(
                                color = if (deg == 0) Color(0xFFFF5252) else tickColor,
                                start = start,
                                end = end,
                                strokeWidth = if (isCardinal) 2.6.dp.toPx() else if (isMajor) 1.6.dp.toPx() else 1.dp.toPx()
                            )
                        }

                        // Cardinal Labels
                        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            textAlign = Paint.Align.CENTER
                            textSize = 12.sp.toPx()
                            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        }
                        val labelRadius = radius - 26.dp.toPx()
                        cardinalLabels.forEachIndexed { idx, label ->
                            val angleRad = (idx * 90 - 90) * PI / 180.0
                            val tx = center.x + labelRadius * cos(angleRad).toFloat()
                            val ty = center.y + labelRadius * sin(angleRad).toFloat() + 4.dp.toPx()
                            textPaint.color = if (idx == 0) {
                                android.graphics.Color.rgb(255, 82, 82)
                            } else if (isDarkTheme) {
                                android.graphics.Color.rgb(185, 218, 214)
                            } else {
                                android.graphics.Color.rgb(15, 41, 39)
                            }
                            drawContext.canvas.nativeCanvas.drawText(label, tx, ty, textPaint)
                        }

                        // Qibla Arrow rotated to exact bearing
                        rotate(degrees = qiblaBearing.toFloat(), pivot = center) {
                            val arrowTipY = center.y - (radius - 36.dp.toPx())
                            val shaftPath = Path().apply {
                                moveTo(center.x, arrowTipY)
                                lineTo(center.x - 11.dp.toPx(), center.y - 8.dp.toPx())
                                lineTo(center.x - 3.dp.toPx(), center.y - 8.dp.toPx())
                                lineTo(center.x - 3.dp.toPx(), center.y + 30.dp.toPx())
                                lineTo(center.x + 3.dp.toPx(), center.y + 30.dp.toPx())
                                lineTo(center.x + 3.dp.toPx(), center.y - 8.dp.toPx())
                                lineTo(center.x + 11.dp.toPx(), center.y - 8.dp.toPx())
                                close()
                            }
                            drawPath(shaftPath, color = ringColor)

                            // Kaaba mini square marker near tip
                            drawRect(
                                color = Color(0xFF121212),
                                topLeft = Offset(center.x - 8.dp.toPx(), arrowTipY - 18.dp.toPx()),
                                size = androidx.compose.ui.geometry.Size(16.dp.toPx(), 16.dp.toPx())
                            )
                            drawRect(
                                color = Color(0xFFFFD54F),
                                topLeft = Offset(center.x - 8.dp.toPx(), arrowTipY - 14.dp.toPx()),
                                size = androidx.compose.ui.geometry.Size(16.dp.toPx(), 3.dp.toPx())
                            )
                        }
                    }

                    // Center pivot cap
                    drawCircle(color = ringColor, radius = 7.dp.toPx(), center = center)
                    drawCircle(color = dialBg, radius = 3.dp.toPx(), center = center)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = ringColor.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = bearingLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkTheme) accentGold else textPrimary
                )
                Text(
                    text = "•",
                    color = textPrimary.copy(alpha = 0.4f)
                )
                Text(
                    text = distanceLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = textPrimary.copy(alpha = 0.85f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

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
                    textPrimary.copy(alpha = 0.65f)
                },
                textAlign = TextAlign.Center
            )
        }
    }
}
