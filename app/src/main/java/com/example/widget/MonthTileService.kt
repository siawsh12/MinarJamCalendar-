package com.example.widget

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.MainActivity
import com.example.data.calendar.AppLanguage
import com.example.data.calendar.CalendarConverter
import com.example.data.calendar.CalendarData
import com.example.data.calendar.CalendarType
import com.example.data.calendar.DigitStyle
import com.example.data.calendar.SolarNamingVariant
import com.example.data.calendar.toLocalizedDigits
import com.example.data.service.DailyNotificationHelper
import java.time.LocalDate

/**
 * Quick Settings tile (beside Wi-Fi, Bluetooth, Airplane mode) that displays
 * the current calendar month number inside a clean monochrome calendar icon,
 * along with the month name and full today date.
 */
class MonthTileService : TileService() {

    companion object {
        private const val REQUEST_CODE_OPEN_FROM_TILE = 2301

        fun requestTileUpdate(context: Context) {
            try {
                requestListeningState(
                    context,
                    ComponentName(context, MonthTileService::class.java)
                )
            } catch (_: Exception) {
            }
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onTileAdded() {
        super.onTileAdded()
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        refreshTile()
        try {
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val pi = PendingIntent.getActivity(
                    this,
                    REQUEST_CODE_OPEN_FROM_TILE,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                startActivityAndCollapse(pi)
            } else {
                @Suppress("DEPRECATION")
                startActivityAndCollapse(intent)
            }
        } catch (_: Exception) {
        }
    }

    private fun refreshTile() {
        val tile = qsTile ?: return
        val prefs = getSharedPreferences(DailyNotificationHelper.PREFS_NAME, Context.MODE_PRIVATE)

        val lang = AppLanguage.values().find {
            it.code == prefs.getString("app_language", AppLanguage.PERSIAN.code)
        } ?: AppLanguage.PERSIAN

        val primaryCalendar = CalendarType.values().find {
            it.name.equals(prefs.getString("primary_calendar", CalendarType.SOLAR.name), ignoreCase = true)
        } ?: CalendarType.SOLAR

        val solarVariant = SolarNamingVariant.values().find {
            it.id == prefs.getString("solar_naming_variant", SolarNamingVariant.AFGHAN.id)
        } ?: SolarNamingVariant.AFGHAN

        val digitStyle = DigitStyle.values().find {
            it.name.equals(prefs.getString("digit_style", DigitStyle.EASTERN.name), ignoreCase = true)
        } ?: DigitStyle.EASTERN

        val today = LocalDate.now()
        val tripleDate = CalendarConverter.fromGregorian(today, 0)

        val monthInt: Int
        val monthName: String
        val fullDateText: String

        when (primaryCalendar) {
            CalendarType.SOLAR -> {
                monthInt = tripleDate.jalaliDate.month
                monthName = CalendarData.getMonthName(CalendarType.SOLAR, monthInt, lang, solarVariant)
                fullDateText = tripleDate.getFormattedSolar(lang, digitStyle, solarVariant)
            }
            CalendarType.LUNAR -> {
                monthInt = tripleDate.hijriDate.month
                monthName = CalendarData.getMonthName(CalendarType.LUNAR, monthInt, lang)
                fullDateText = tripleDate.getFormattedHijri(lang, digitStyle)
            }
            CalendarType.GREGORIAN -> {
                monthInt = today.monthValue
                monthName = CalendarData.getMonthName(CalendarType.GREGORIAN, monthInt, lang, solarVariant)
                fullDateText = tripleDate.getFormattedGregorian(lang, digitStyle)
            }
        }

        val monthNumText = monthInt.toLocalizedDigits(digitStyle)
        tile.icon = Icon.createWithBitmap(createMonthNumberBitmap(monthNumText))

        tile.label = when (lang) {
            AppLanguage.PERSIAN -> "ماه $monthNumText • $monthName"
            AppLanguage.PASHTO -> "مياشت $monthNumText • $monthName"
            AppLanguage.ARABIC -> "شهر $monthNumText • $monthName"
            AppLanguage.ENGLISH -> "M$monthNumText • $monthName"
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = fullDateText
        }

        tile.contentDescription = "${tile.label} - $fullDateText"
        tile.state = Tile.STATE_ACTIVE
        tile.updateTile()
    }

    /**
     * Renders a crisp, monochrome white calendar badge with the month number centered
     * so Android's Quick Settings shade tints it harmoniously alongside Wi-Fi & Bluetooth.
     */
    private fun createMonthNumberBitmap(monthNumber: String): Bitmap {
        val size = 96
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 6.5f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        // Rounded outer calendar body
        val bodyRect = RectF(13f, 20f, 83f, 84f)
        canvas.drawRoundRect(bodyRect, 14f, 14f, strokePaint)

        // Top calendar header bar
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val headerRect = RectF(13f, 20f, 83f, 34f)
        canvas.drawRoundRect(headerRect, 10f, 10f, headerPaint)
        canvas.drawRect(13f, 28f, 83f, 36f, headerPaint)

        // Calendar binding pins
        val pinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 6.5f
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(32f, 10f, 32f, 22f, pinPaint)
        canvas.drawLine(64f, 10f, 64f, 22f, pinPaint)

        // Centered bold month number (1-12)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = if (monthNumber.length >= 2) 39f else 43f
        }
        val textCenterY = 60f - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(monthNumber, size / 2f, textCenterY, textPaint)

        return bitmap
    }
}
