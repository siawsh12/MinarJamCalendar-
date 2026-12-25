package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.calendar.AppThemePattern
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ThemeBackgroundDecorator(
    themePattern: AppThemePattern,
    solarMonth: Int = 7 // Default to current month or passed from viewModel
) {
    if (themePattern == AppThemePattern.DEFAULT_DARK) return

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        when (themePattern) {
            AppThemePattern.SEASONAL_FLOWERS, AppThemePattern.FLORAL_NATURE -> {
                drawSeasonalFlowers(solarMonth, width, height)
            }

            AppThemePattern.TAZHIB_CLASSIC -> {
                drawTazhibClassic(width, height)
            }

            AppThemePattern.CALLIGRAPHY_ART -> {
                drawCalligraphyArt(width, height)
            }

            else -> {}
        }
    }
}

/**
 * Draws exquisite seasonal flowers based on the solar calendar month:
 * Spring (1..3): Blossoms, Tulips & Fresh Floral Vines
 * Summer (4..6): Golden Sunflowers, Jasmine & Water Lilies
 * Autumn (7..9): Saffron Flowers, Chrysanthemums & Amber Foliage
 * Winter (10..12): Winter Narcissus (گل نرگس), Wintersweet & Frost Crystals
 */
private fun DrawScope.drawSeasonalFlowers(solarMonth: Int, width: Float, height: Float) {
    when (solarMonth) {
        // --- 🌸 فصل بهار: ماه‌های حمل، ثور، جوزا (فروردین، اردیبهشت، خرداد) ---
        1, 2, 3 -> {
            val blossomPink = Color(0xFFFFB6C1).copy(alpha = 0.16f)
            val deepRose = Color(0xFFF06292).copy(alpha = 0.14f)
            val freshLeaf = Color(0xFF81C784).copy(alpha = 0.12f)
            val centerGold = Color(0xFFFFD54F).copy(alpha = 0.22f)

            // Spring Botanical Vines (Stems & Leaves)
            drawBotanicalBranch(
                startX = 0f,
                startY = height * 0.15f,
                controlX = width * 0.4f,
                controlY = height * 0.25f,
                endX = width * 0.75f,
                endY = height * 0.12f,
                color = freshLeaf
            )

            drawBotanicalBranch(
                startX = width,
                startY = height * 0.85f,
                controlX = width * 0.6f,
                controlY = height * 0.75f,
                endX = width * 0.2f,
                endY = height * 0.88f,
                color = freshLeaf
            )

            // Top-right cluster of 5-petal spring cherry / almond blossoms
            drawFivePetalFlower(
                center = Offset(width * 0.85f, height * 0.10f),
                radius = width * 0.14f,
                petalColor = blossomPink,
                centerColor = centerGold,
                rotationDeg = 15f
            )
            drawFivePetalFlower(
                center = Offset(width * 0.68f, height * 0.16f),
                radius = width * 0.09f,
                petalColor = deepRose,
                centerColor = centerGold,
                rotationDeg = 45f
            )

            // Top-left spring tulip
            drawTulipFlower(
                center = Offset(width * 0.12f, height * 0.18f),
                size = width * 0.10f,
                petalColor = deepRose,
                stemColor = freshLeaf
            )

            // Bottom-left cluster of spring blossoms
            drawFivePetalFlower(
                center = Offset(width * 0.15f, height * 0.82f),
                radius = width * 0.13f,
                petalColor = deepRose,
                centerColor = centerGold,
                rotationDeg = 30f
            )
            drawFivePetalFlower(
                center = Offset(width * 0.32f, height * 0.87f),
                radius = width * 0.08f,
                petalColor = blossomPink,
                centerColor = centerGold,
                rotationDeg = 60f
            )

            // Floating spring flower petals
            drawFloatingPetal(Offset(width * 0.50f, height * 0.08f), width * 0.04f, blossomPink, 25f)
            drawFloatingPetal(Offset(width * 0.88f, height * 0.40f), width * 0.035f, deepRose, -40f)
            drawFloatingPetal(Offset(width * 0.10f, height * 0.60f), width * 0.04f, blossomPink, 70f)
            drawFloatingPetal(Offset(width * 0.70f, height * 0.75f), width * 0.035f, blossomPink, -15f)
        }

        // --- ☀️ فصل تابستان: ماه‌های سرطان، اسد، سنبله (تیر، مرداد، شهریور) ---
        4, 5, 6 -> {
            val sunflowerGold = Color(0xFFFFC107).copy(alpha = 0.18f)
            val amberPetal = Color(0xFFFFD54F).copy(alpha = 0.15f)
            val discBrown = Color(0xFF6D4C41).copy(alpha = 0.18f)
            val summerGreen = Color(0xFF4DB6AC).copy(alpha = 0.12f)
            val jasmineWhite = Color(0xFFFFF9C4).copy(alpha = 0.14f)

            // Top-right radiant summer sunflower (آفتابگردان زرین)
            drawSunflower(
                center = Offset(width * 0.90f, height * 0.09f),
                outerRadius = width * 0.18f,
                innerRadius = width * 0.06f,
                petalColor = sunflowerGold,
                centerColor = discBrown
            )

            // Bottom-right summer sunflower
            drawSunflower(
                center = Offset(width * 0.82f, height * 0.85f),
                outerRadius = width * 0.14f,
                innerRadius = width * 0.05f,
                petalColor = amberPetal,
                centerColor = discBrown
            )

            // Left side water lily & jasmine flowers (نیلوفر آبی و یاس)
            drawWaterLily(
                center = Offset(width * 0.14f, height * 0.22f),
                size = width * 0.12f,
                petalColor = jasmineWhite,
                leafColor = summerGreen
            )

            drawWaterLily(
                center = Offset(width * 0.18f, height * 0.78f),
                size = width * 0.13f,
                petalColor = sunflowerGold,
                leafColor = summerGreen
            )

            // Summer warmth floating golden pollen particles
            drawCircle(color = sunflowerGold, radius = width * 0.02f, center = Offset(width * 0.45f, height * 0.14f))
            drawCircle(color = amberPetal, radius = width * 0.018f, center = Offset(width * 0.65f, height * 0.35f))
            drawCircle(color = sunflowerGold, radius = width * 0.015f, center = Offset(width * 0.35f, height * 0.65f))
            drawCircle(color = amberPetal, radius = width * 0.022f, center = Offset(width * 0.55f, height * 0.88f))
        }

        // --- 🍂 فصل خزان / پاییز: ماه‌های میزان، عقرب، قوس (مهر، آبان، آذر) ---
        7, 8, 9 -> {
            val saffronPurple = Color(0xFFAB47BC).copy(alpha = 0.17f)
            val saffronLight = Color(0xFFCE93D8).copy(alpha = 0.14f)
            val saffronRed = Color(0xFFE53935).copy(alpha = 0.25f) // کلاله سرخ زعفران
            val autumnGold = Color(0xFFFFB74D).copy(alpha = 0.14f)
            val copperLeaf = Color(0xFFFF8A65).copy(alpha = 0.13f)

            // Top-right Afghan Saffron Flower (گل زعفران اصیل هرات)
            drawSaffronFlower(
                center = Offset(width * 0.86f, height * 0.11f),
                size = width * 0.15f,
                petalColor = saffronPurple,
                stigmaColor = saffronRed
            )

            drawSaffronFlower(
                center = Offset(width * 0.68f, height * 0.18f),
                size = width * 0.10f,
                petalColor = saffronLight,
                stigmaColor = saffronRed
            )

            // Bottom-left Saffron Cluster
            drawSaffronFlower(
                center = Offset(width * 0.15f, height * 0.83f),
                size = width * 0.14f,
                petalColor = saffronPurple,
                stigmaColor = saffronRed
            )

            // Autumn Chrysanthemum (گل داوودی خزان)
            drawChrysanthemum(
                center = Offset(width * 0.12f, height * 0.20f),
                radius = width * 0.11f,
                color = autumnGold
            )

            drawChrysanthemum(
                center = Offset(width * 0.84f, height * 0.78f),
                radius = width * 0.12f,
                color = copperLeaf
            )

            // Floating Autumn Leaves & Saffron Petals
            drawFloatingPetal(Offset(width * 0.40f, height * 0.10f), width * 0.045f, copperLeaf, 40f)
            drawFloatingPetal(Offset(width * 0.90f, height * 0.45f), width * 0.038f, autumnGold, -35f)
            drawFloatingPetal(Offset(width * 0.12f, height * 0.55f), width * 0.042f, saffronPurple, 80f)
            drawFloatingPetal(Offset(width * 0.60f, height * 0.85f), width * 0.036f, copperLeaf, -20f)
        }

        // --- ❄️ فصل زمستان: ماه‌های جدی، دلو، حوت (دی، بهمن، اسفند) ---
        else -> {
            val narcissusWhite = Color(0xFFF5F5F5).copy(alpha = 0.18f) // گلبرگ‌های عاجی نرگس
            val narcissusCorona = Color(0xFFFFB300).copy(alpha = 0.25f) // تاج زرین گل نرگس
            val winterCyan = Color(0xFF80DEEA).copy(alpha = 0.14f)
            val iceStem = Color(0xFF26A69A).copy(alpha = 0.12f)
            val iceCrystal = Color(0xFFE0F7FA).copy(alpha = 0.16f)

            // Top-right Winter Narcissus Cluster (گل نرگس زمستانه)
            drawNarcissusFlower(
                center = Offset(width * 0.84f, height * 0.11f),
                radius = width * 0.14f,
                petalColor = narcissusWhite,
                coronaColor = narcissusCorona
            )

            drawNarcissusFlower(
                center = Offset(width * 0.66f, height * 0.17f),
                radius = width * 0.09f,
                petalColor = narcissusWhite,
                coronaColor = narcissusCorona
            )

            // Bottom-left Winter Narcissus
            drawNarcissusFlower(
                center = Offset(width * 0.16f, height * 0.84f),
                radius = width * 0.14f,
                petalColor = narcissusWhite,
                coronaColor = narcissusCorona
            )

            // Winter Wintersweet / Ice Blossom (گل یخ کریستالی)
            drawIceFlower(
                center = Offset(width * 0.13f, height * 0.22f),
                size = width * 0.11f,
                crystalColor = winterCyan
            )

            drawIceFlower(
                center = Offset(width * 0.82f, height * 0.80f),
                size = width * 0.12f,
                crystalColor = iceCrystal
            )

            // Floating snow crystal flowers
            drawIceFlower(Offset(width * 0.50f, height * 0.09f), width * 0.045f, iceCrystal)
            drawIceFlower(Offset(width * 0.88f, height * 0.45f), width * 0.040f, winterCyan)
            drawIceFlower(Offset(width * 0.10f, height * 0.55f), width * 0.042f, iceCrystal)
            drawIceFlower(Offset(width * 0.65f, height * 0.88f), width * 0.038f, winterCyan)
        }
    }
}

/**
 * 5-Petal Flower Drawing (Spring Cherry / Almond Blossom)
 */
private fun DrawScope.drawFivePetalFlower(
    center: Offset,
    radius: Float,
    petalColor: Color,
    centerColor: Color,
    rotationDeg: Float = 0f
) {
    val petalCount = 5
    val rotRad = Math.toRadians(rotationDeg.toDouble())

    for (i in 0 until petalCount) {
        val angle = rotRad + (i * 2.0 * Math.PI / petalCount)
        val pDist = radius * 0.6f
        val petalCenterX = center.x + (cos(angle) * pDist).toFloat()
        val petalCenterY = center.y + (sin(angle) * pDist).toFloat()

        drawCircle(
            color = petalColor,
            radius = radius * 0.45f,
            center = Offset(petalCenterX, petalCenterY)
        )
    }

    // Golden center pistil / stamen
    drawCircle(
        color = centerColor,
        radius = radius * 0.25f,
        center = center
    )
}

/**
 * Spring Tulip (گل لاله بهاری)
 */
private fun DrawScope.drawTulipFlower(
    center: Offset,
    size: Float,
    petalColor: Color,
    stemColor: Color
) {
    // Stem
    val stemPath = Path().apply {
        moveTo(center.x, center.y + size * 0.5f)
        quadraticBezierTo(center.x - size * 0.3f, center.y + size * 1.2f, center.x - size * 0.1f, center.y + size * 1.8f)
    }
    drawPath(stemPath, stemColor, style = Stroke(width = 3.5f))

    // Center petal
    val centerPetal = Path().apply {
        moveTo(center.x, center.y + size * 0.5f)
        cubicTo(
            center.x - size * 0.4f, center.y - size * 0.3f,
            center.x + size * 0.4f, center.y - size * 0.3f,
            center.x, center.y + size * 0.5f
        )
    }
    drawPath(centerPetal, petalColor)

    // Left petal
    val leftPetal = Path().apply {
        moveTo(center.x, center.y + size * 0.5f)
        cubicTo(
            center.x - size * 0.7f, center.y,
            center.x - size * 0.3f, center.y - size * 0.6f,
            center.x - size * 0.1f, center.y - size * 0.2f
        )
    }
    drawPath(leftPetal, petalColor.copy(alpha = petalColor.alpha * 0.85f))

    // Right petal
    val rightPetal = Path().apply {
        moveTo(center.x, center.y + size * 0.5f)
        cubicTo(
            center.x + size * 0.7f, center.y,
            center.x + size * 0.3f, center.y - size * 0.6f,
            center.x + size * 0.1f, center.y - size * 0.2f
        )
    }
    drawPath(rightPetal, petalColor.copy(alpha = petalColor.alpha * 0.85f))
}

/**
 * Summer Sunflower (گل آفتابگردان تابستانه)
 */
private fun DrawScope.drawSunflower(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    petalColor: Color,
    centerColor: Color
) {
    val petalCount = 12
    for (i in 0 until petalCount) {
        val angle = i * 2.0 * Math.PI / petalCount
        val petalTipX = center.x + (cos(angle) * outerRadius).toFloat()
        val petalTipY = center.y + (sin(angle) * outerRadius).toFloat()

        val petalMidX = center.x + (cos(angle) * (innerRadius + outerRadius) * 0.5f).toFloat()
        val petalMidY = center.y + (sin(angle) * (innerRadius + outerRadius) * 0.5f).toFloat()

        drawCircle(
            color = petalColor,
            radius = (outerRadius - innerRadius) * 0.35f,
            center = Offset(petalMidX, petalMidY)
        )
    }

    // Inner seeded core
    drawCircle(
        color = centerColor,
        radius = innerRadius,
        center = center
    )
    drawCircle(
        color = petalColor.copy(alpha = 0.25f),
        radius = innerRadius * 0.65f,
        center = center
    )
}

/**
 * Summer Water Lily / Jasmine (نیلوفر آبی و یاس)
 */
private fun DrawScope.drawWaterLily(
    center: Offset,
    size: Float,
    petalColor: Color,
    leafColor: Color
) {
    // Lily pad leaf
    drawCircle(
        color = leafColor,
        radius = size * 0.65f,
        center = Offset(center.x - size * 0.2f, center.y + size * 0.2f)
    )

    // Lotus petals
    val petalCount = 8
    for (i in 0 until petalCount) {
        val angle = i * 2.0 * Math.PI / petalCount
        val px = center.x + (cos(angle) * size * 0.45f).toFloat()
        val py = center.y + (sin(angle) * size * 0.45f).toFloat()

        drawCircle(
            color = petalColor,
            radius = size * 0.28f,
            center = Offset(px, py)
        )
    }

    drawCircle(
        color = Color(0xFFFFD54F).copy(alpha = 0.25f),
        radius = size * 0.20f,
        center = center
    )
}

/**
 * Autumn Saffron Flower (گل زعفران اصیل پاییز)
 */
private fun DrawScope.drawSaffronFlower(
    center: Offset,
    size: Float,
    petalColor: Color,
    stigmaColor: Color
) {
    val petalCount = 6
    for (i in 0 until petalCount) {
        val angle = i * 2.0 * Math.PI / petalCount
        val petalPath = Path().apply {
            moveTo(center.x, center.y)
            val tipX = center.x + (cos(angle) * size).toFloat()
            val tipY = center.y + (sin(angle) * size).toFloat()
            val c1X = center.x + (cos(angle - 0.4) * size * 0.6f).toFloat()
            val c1Y = center.y + (sin(angle - 0.4) * size * 0.6f).toFloat()
            val c2X = center.x + (cos(angle + 0.4) * size * 0.6f).toFloat()
            val c2Y = center.y + (sin(angle + 0.4) * size * 0.6f).toFloat()

            quadraticBezierTo(c1X, c1Y, tipX, tipY)
            quadraticBezierTo(c2X, c2Y, center.x, center.y)
        }
        drawPath(petalPath, petalColor)
    }

    // Iconic 3 Crimson Saffron Stigmas (کلاله‌های ۳ شاخه سرخ زعفران)
    for (k in 0..2) {
        val stAngle = -Math.PI / 2 + (k - 1) * 0.6
        val stTipX = center.x + (cos(stAngle) * size * 0.5f).toFloat()
        val stTipY = center.y + (sin(stAngle) * size * 0.5f).toFloat()

        val stigmaPath = Path().apply {
            moveTo(center.x, center.y)
            lineTo(stTipX, stTipY)
        }
        drawPath(stigmaPath, stigmaColor, style = Stroke(width = 4f))
        drawCircle(color = stigmaColor, radius = size * 0.08f, center = Offset(stTipX, stTipY))
    }

    // Yellow pollen core
    drawCircle(color = Color(0xFFFFD54F).copy(alpha = 0.28f), radius = size * 0.12f, center = center)
}

/**
 * Autumn Chrysanthemum (گل داوودی پاییزی)
 */
private fun DrawScope.drawChrysanthemum(
    center: Offset,
    radius: Float,
    color: Color
) {
    val petalRings = listOf(0.9f to 16, 0.65f to 12, 0.40f to 8)
    for ((scale, count) in petalRings) {
        val r = radius * scale
        for (i in 0 until count) {
            val angle = i * 2.0 * Math.PI / count
            val px = center.x + (cos(angle) * r).toFloat()
            val py = center.y + (sin(angle) * r).toFloat()
            drawCircle(
                color = color.copy(alpha = color.alpha * (0.8f + scale * 0.2f)),
                radius = radius * 0.18f,
                center = Offset(px, py)
            )
        }
    }
    drawCircle(
        color = Color(0xFFFFCA28).copy(alpha = 0.25f),
        radius = radius * 0.20f,
        center = center
    )
}

/**
 * Winter Narcissus (گل نرگس خوش‌بوی زمستانه)
 * 6 Pure white petals + Golden central corona
 */
private fun DrawScope.drawNarcissusFlower(
    center: Offset,
    radius: Float,
    petalColor: Color,
    coronaColor: Color
) {
    val petalCount = 6
    for (i in 0 until petalCount) {
        val angle = i * 2.0 * Math.PI / petalCount
        val petalPath = Path().apply {
            moveTo(center.x, center.y)
            val tipX = center.x + (cos(angle) * radius).toFloat()
            val tipY = center.y + (sin(angle) * radius).toFloat()
            val c1X = center.x + (cos(angle - 0.35) * radius * 0.55f).toFloat()
            val c1Y = center.y + (sin(angle - 0.35) * radius * 0.55f).toFloat()
            val c2X = center.x + (cos(angle + 0.35) * radius * 0.55f).toFloat()
            val c2Y = center.y + (sin(angle + 0.35) * radius * 0.55f).toFloat()

            quadraticBezierTo(c1X, c1Y, tipX, tipY)
            quadraticBezierTo(c2X, c2Y, center.x, center.y)
        }
        drawPath(petalPath, petalColor)
    }

    // Golden-Orange Central Corona (تاج مدور گل نرگس)
    drawCircle(
        color = coronaColor,
        radius = radius * 0.32f,
        center = center
    )
    drawCircle(
        color = Color(0xFFFF7043).copy(alpha = 0.35f),
        radius = radius * 0.18f,
        center = center
    )
}

/**
 * Winter Frost & Crystal Ice Flower (گل یخ بلورین)
 */
private fun DrawScope.drawIceFlower(
    center: Offset,
    size: Float,
    crystalColor: Color
) {
    val rayCount = 6
    for (i in 0 until rayCount) {
        val angle = i * 2.0 * Math.PI / rayCount
        val endX = center.x + (cos(angle) * size).toFloat()
        val endY = center.y + (sin(angle) * size).toFloat()

        drawLine(
            color = crystalColor,
            start = center,
            end = Offset(endX, endY),
            strokeWidth = 2.5f
        )

        // Crystal cross branches
        val branchDist = size * 0.6f
        val bx = center.x + (cos(angle) * branchDist).toFloat()
        val by = center.y + (sin(angle) * branchDist).toFloat()

        val bAngle1 = angle + Math.PI / 4
        val bAngle2 = angle - Math.PI / 4
        val bLen = size * 0.22f

        drawLine(
            color = crystalColor,
            start = Offset(bx, by),
            end = Offset(bx + (cos(bAngle1) * bLen).toFloat(), by + (sin(bAngle1) * bLen).toFloat()),
            strokeWidth = 2f
        )
        drawLine(
            color = crystalColor,
            start = Offset(bx, by),
            end = Offset(bx + (cos(bAngle2) * bLen).toFloat(), by + (sin(bAngle2) * bLen).toFloat()),
            strokeWidth = 2f
        )
    }

    drawCircle(
        color = crystalColor,
        radius = size * 0.15f,
        center = center
    )
}

/**
 * Botanical Branch Curve with Leaves
 */
private fun DrawScope.drawBotanicalBranch(
    startX: Float,
    startY: Float,
    controlX: Float,
    controlY: Float,
    endX: Float,
    endY: Float,
    color: Color
) {
    val stemPath = Path().apply {
        moveTo(startX, startY)
        quadraticBezierTo(controlX, controlY, endX, endY)
    }
    drawPath(stemPath, color, style = Stroke(width = 3f))

    // Leaf 1
    val leaf1 = Path().apply {
        moveTo(controlX, controlY)
        quadraticBezierTo(controlX + 25f, controlY - 25f, controlX + 45f, controlY - 10f)
        quadraticBezierTo(controlX + 20f, controlY + 10f, controlX, controlY)
    }
    drawPath(leaf1, color)

    // Leaf 2
    val leaf2 = Path().apply {
        val mx = (startX + controlX) * 0.5f
        val my = (startY + controlY) * 0.5f
        moveTo(mx, my)
        quadraticBezierTo(mx - 25f, my - 20f, mx - 40f, my - 5f)
        quadraticBezierTo(mx - 15f, my + 15f, mx, my)
    }
    drawPath(leaf2, color)
}

/**
 * Floating Leaf / Petal
 */
private fun DrawScope.drawFloatingPetal(
    center: Offset,
    size: Float,
    color: Color,
    angleDeg: Float
) {
    val rad = Math.toRadians(angleDeg.toDouble())
    val pPath = Path().apply {
        val dx1 = (cos(rad) * size).toFloat()
        val dy1 = (sin(rad) * size).toFloat()
        val dx2 = (-sin(rad) * size * 0.5f).toFloat()
        val dy2 = (cos(rad) * size * 0.5f).toFloat()

        moveTo(center.x - dx1, center.y - dy1)
        quadraticBezierTo(center.x + dx2, center.y + dy2, center.x + dx1, center.y + dy1)
        quadraticBezierTo(center.x - dx2, center.y - dy2, center.x - dx1, center.y - dy1)
    }
    drawPath(pPath, color)
}

/**
 * Traditional Tazhib Illumination Drawing
 */
private fun DrawScope.drawTazhibClassic(width: Float, height: Float) {
    val goldColor = Color(0xFFFFD700).copy(alpha = 0.12f)
    val turquoiseColor = Color(0xFF4FC3F7).copy(alpha = 0.10f)

    val cornerRadius = width * 0.3f
    drawCircle(color = goldColor, radius = cornerRadius, center = Offset(0f, 0f), style = Stroke(width = 3f))
    drawCircle(color = turquoiseColor, radius = cornerRadius * 0.75f, center = Offset(0f, 0f), style = Stroke(width = 2f))
    drawCircle(color = goldColor, radius = cornerRadius * 0.5f, center = Offset(0f, 0f))

    drawCircle(color = goldColor, radius = cornerRadius, center = Offset(width, height), style = Stroke(width = 3f))
    drawCircle(color = turquoiseColor, radius = cornerRadius * 0.75f, center = Offset(width, height), style = Stroke(width = 2f))

    val margin = 24f
    drawRect(color = goldColor, topLeft = Offset(margin, margin), size = Size(width - margin * 2, height - margin * 2), style = Stroke(width = 2f))
    val marginInner = 34f
    drawRect(color = turquoiseColor, topLeft = Offset(marginInner, marginInner), size = Size(width - marginInner * 2, height - marginInner * 2), style = Stroke(width = 1.5f))
}

/**
 * Traditional Nastaliq & Calligraphy Strokes
 */
private fun DrawScope.drawCalligraphyArt(width: Float, height: Float) {
    val inkColor = Color(0xFFFFB74D).copy(alpha = 0.10f)
    val amberAccent = Color(0xFFFFCC80).copy(alpha = 0.07f)

    val qalamPath1 = Path().apply {
        moveTo(width * 0.1f, height * 0.15f)
        cubicTo(width * 0.4f, height * 0.05f, width * 0.7f, height * 0.25f, width * 0.9f, height * 0.12f)
    }
    drawPath(path = qalamPath1, color = inkColor, style = Stroke(width = 18f))

    val qalamPath2 = Path().apply {
        moveTo(width * 0.15f, height * 0.18f)
        cubicTo(width * 0.45f, height * 0.08f, width * 0.65f, height * 0.22f, width * 0.85f, height * 0.15f)
    }
    drawPath(path = qalamPath2, color = amberAccent, style = Stroke(width = 6f))

    val qalamPath3 = Path().apply {
        moveTo(width * 0.85f, height * 0.82f)
        cubicTo(width * 0.6f, height * 0.92f, width * 0.3f, height * 0.75f, width * 0.1f, height * 0.88f)
    }
    drawPath(path = qalamPath3, color = inkColor, style = Stroke(width = 14f))

    drawRect(color = inkColor, topLeft = Offset(30f, 30f), size = Size(width - 60f, height - 60f), style = Stroke(width = 2.5f))
}
