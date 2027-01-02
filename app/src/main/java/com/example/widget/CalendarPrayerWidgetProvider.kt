package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.calendar.AppAppearanceMode
import com.example.data.calendar.AppLanguage
import com.example.data.calendar.CalendarConverter
import com.example.data.calendar.CalendarData
import com.example.data.calendar.CalendarType
import com.example.data.calendar.DigitStyle
import com.example.data.calendar.HolidayRegion
import com.example.data.calendar.PrayerTimesHelper
import com.example.data.calendar.SolarNamingVariant
import com.example.data.calendar.toLocalizedDigits
import com.example.data.service.CalculationMethod
import com.example.data.service.DailyNotificationHelper
import com.example.data.service.JuristicMethod
import com.example.data.service.PrayerTimesService
import java.time.LocalDate
import java.time.LocalTime
import java.util.Calendar

class CalendarPrayerWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_WIDGET_REFRESH = "com.example.widget.action.REFRESH"
        private const val REQUEST_CODE_OPEN_APP = 2101
        private const val REQUEST_CODE_REFRESH = 2102
        private const val REQUEST_CODE_ALARM = 2103
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            CalendarPrayerWidgetUpdater.updateSingleWidget(context, appWidgetManager, appWidgetId, options)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        CalendarPrayerWidgetUpdater.updateSingleWidget(context, appWidgetManager, appWidgetId, newOptions)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        schedulePeriodicRefreshAlarm(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        cancelPeriodicRefreshAlarm(context)
    }

    override fun onReceive(context: Context, intent: Intent?) {
        super.onReceive(context, intent)
        when (intent?.action) {
            ACTION_WIDGET_REFRESH,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_BOOT_COMPLETED,
            AppWidgetManager.ACTION_APPWIDGET_UPDATE -> {
                CalendarPrayerWidgetUpdater.updateAllWidgets(context)
            }
        }
    }

    private fun schedulePeriodicRefreshAlarm(context: Context) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val pi = createRefreshPendingIntent(context, REQUEST_CODE_ALARM)
            val startAt = Calendar.getInstance().apply {
                add(Calendar.MINUTE, 15)
            }.timeInMillis
            alarmManager.setInexactRepeating(
                AlarmManager.RTC,
                startAt,
                AlarmManager.INTERVAL_FIFTEEN_MINUTES,
                pi
            )
        } catch (_: Exception) {
        }
    }

    private fun cancelPeriodicRefreshAlarm(context: Context) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val pi = createRefreshPendingIntent(context, REQUEST_CODE_ALARM)
            alarmManager.cancel(pi)
        } catch (_: Exception) {
        }
    }

    internal fun createRefreshPendingIntent(context: Context, requestCode: Int = REQUEST_CODE_REFRESH): PendingIntent {
        val intent = Intent(context, CalendarPrayerWidgetProvider::class.java).apply {
            action = ACTION_WIDGET_REFRESH
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    internal fun createOpenAppPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            REQUEST_CODE_OPEN_APP,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

object CalendarPrayerWidgetUpdater {

    fun updateAllWidgets(context: Context) {
        MonthTileService.requestTileUpdate(context)
        try {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, CalendarPrayerWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isEmpty()) return
            for (appWidgetId in ids) {
                val options = manager.getAppWidgetOptions(appWidgetId)
                updateSingleWidget(context, manager, appWidgetId, options)
            }
        } catch (_: Exception) {
        }
    }

    fun updateSingleWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        options: Bundle?
    ) {
        val prefs = context.getSharedPreferences(DailyNotificationHelper.PREFS_NAME, Context.MODE_PRIVATE)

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

        val holidayRegion = HolidayRegion.values().find {
            it.id == prefs.getString("holiday_region", HolidayRegion.AFGHANISTAN.id)
        } ?: HolidayRegion.AFGHANISTAN

        val appearanceMode = AppAppearanceMode.values().find {
            it.code == prefs.getString("app_appearance_mode", AppAppearanceMode.DARK.code)
        } ?: AppAppearanceMode.DARK

        val isDark = when (appearanceMode) {
            AppAppearanceMode.DARK -> true
            AppAppearanceMode.LIGHT -> false
            AppAppearanceMode.SYSTEM -> {
                val nightFlags = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                nightFlags == Configuration.UI_MODE_NIGHT_YES
            }
        }

        val lat = prefs.getFloat("loc_lat", 34.5553f).toDouble()
        val lng = prefs.getFloat("loc_lng", 69.2075f).toDouble()
        val rawCity = prefs.getString("loc_city", "کابل") ?: "کابل"
        val tz = prefs.getFloat("loc_tz", 4.5f).toDouble()
        val calcMethodId = prefs.getInt("calc_method_id", CalculationMethod.KARACHI.id)
        val calcMethod = CalculationMethod.values().find { it.id == calcMethodId } ?: CalculationMethod.KARACHI
        val juristic = if (prefs.getBoolean("juristic_hanafi", true)) JuristicMethod.HANAFI else JuristicMethod.STANDARD

        val localizedCity = PrayerTimesHelper.AFGHAN_CITIES
            .find { it.nameFa == rawCity || it.nameEn.equals(rawCity, ignoreCase = true) }
            ?.getName(lang)
            ?: rawCity

        val today = LocalDate.now()
        val nowTime = LocalTime.now()
        val tripleDate = CalendarConverter.fromGregorian(today, 0)

        val jalali = tripleDate.jalaliDate
        val hijri = tripleDate.hijriDate
        val weekday = CalendarData.getWeekdayName(today.dayOfWeek, lang)

        val solarMonth = CalendarData.getMonthName(CalendarType.SOLAR, jalali.month, lang, solarVariant)
        val lunarMonth = CalendarData.getMonthName(CalendarType.LUNAR, hijri.month, lang)
        val gregMonth = CalendarData.getMonthName(CalendarType.GREGORIAN, today.monthValue, lang, solarVariant)

        val jDay = jalali.day.toLocalizedDigits(digitStyle)
        val jYear = jalali.year.toLocalizedDigits(digitStyle)
        val hDay = hijri.day.toLocalizedDigits(digitStyle)
        val hYear = hijri.year.toLocalizedDigits(digitStyle)
        val gDay = today.dayOfMonth.toLocalizedDigits(digitStyle)
        val gYear = today.year.toLocalizedDigits(digitStyle)

        val jMonthNum = jalali.month.toLocalizedDigits(digitStyle)
        val hMonthNum = hijri.month.toLocalizedDigits(digitStyle)
        val gMonthNum = today.monthValue.toLocalizedDigits(digitStyle)

        val solarCompact = "$jDay $solarMonth $jYear"
        val lunarCompact = "$hDay $lunarMonth $hYear"
        val gregCompact = "$gDay $gregMonth $gYear"

        val commaSep = if (lang == AppLanguage.ENGLISH) ", " else "، "
        val heroDateText = when (primaryCalendar) {
            CalendarType.SOLAR -> "$weekday$commaSep$jDay $solarMonth ($jMonthNum) $jYear"
            CalendarType.LUNAR -> "$weekday$commaSep$hDay $lunarMonth ($hMonthNum) $hYear"
            CalendarType.GREGORIAN -> "$weekday$commaSep$gDay $gregMonth ($gMonthNum) $gYear"
        }

        val occasions = CalendarConverter.getOccasionsForDate(tripleDate, holidayRegion)
        val firstOccasion = occasions.firstOrNull()

        val prayerTimes = PrayerTimesService.calculateLocalPrayerTimes(
            date = today,
            latitude = lat,
            longitude = lng,
            timeZoneOffsetHours = tz,
            method = calcMethod,
            juristic = juristic
        )
        val nextPrayerInfo = PrayerTimesService.getNextPrayerInfo(prayerTimes, nowTime, lang)

        val prayerTimesList = listOf(
            prayerTimes.fajr,
            prayerTimes.sunrise,
            prayerTimes.dhuhr,
            prayerTimes.asr,
            prayerTimes.maghrib,
            prayerTimes.isha
        )
        val nextPrayerIndex = findNextPrayerIndex(prayerTimesList, nowTime)

        val layoutRes = if (lang.isRtl) R.layout.widget_calendar_prayer_rtl else R.layout.widget_calendar_prayer_ltr
        val views = RemoteViews(context.packageName, layoutRes)

        val providerHelper = CalendarPrayerWidgetProvider()
        views.setOnClickPendingIntent(R.id.widget_root, providerHelper.createOpenAppPendingIntent(context))
        views.setOnClickPendingIntent(R.id.widget_refresh_btn, providerHelper.createRefreshPendingIntent(context))

        // Theme palette
        val bgRootRes = if (isDark) R.drawable.bg_widget_dark else R.drawable.bg_widget_light
        val bgCardRes = if (isDark) R.drawable.bg_widget_card_dark else R.drawable.bg_widget_card_light
        val bgPillRes = if (isDark) R.drawable.bg_widget_pill_dark else R.drawable.bg_widget_pill_light
        val bgItemNormalRes = if (isDark) R.drawable.bg_widget_prayer_card_dark else R.drawable.bg_widget_prayer_card_light
        val bgItemActiveRes = if (isDark) R.drawable.bg_widget_prayer_active_dark else R.drawable.bg_widget_prayer_active_light

        val primaryTextColor = if (isDark) 0xFFFFFFFF.toInt() else 0xFF102A27.toInt()
        val secondaryTextColor = if (isDark) 0xFFB2DFDB.toInt() else 0xFF3E635E.toInt()
        val accentTitleColor = if (isDark) 0xFFFFE082.toInt() else 0xFF0E6E6A.toInt()
        val activeLabelColor = if (isDark) 0xFFFFE082.toInt() else 0xFF0A524F.toInt()
        val occasionColor = if (isDark) 0xFFFFD180.toInt() else 0xFFC62828.toInt()
        val iconTintColor = if (isDark) 0xFFFFE082.toInt() else 0xFF0E6E6A.toInt()

        views.setInt(R.id.widget_root, "setBackgroundResource", bgRootRes)
        views.setInt(R.id.widget_dates_card, "setBackgroundResource", bgCardRes)
        views.setInt(R.id.widget_city_pill, "setBackgroundResource", bgPillRes)
        views.setInt(R.id.widget_next_prayer_banner, "setBackgroundResource", bgPillRes)

        views.setInt(R.id.widget_refresh_icon, "setColorFilter", iconTintColor)
        views.setInt(R.id.widget_location_icon, "setColorFilter", iconTintColor)
        views.setInt(R.id.widget_next_prayer_icon, "setColorFilter", iconTintColor)

        // Header labels
        views.setTextViewText(R.id.widget_app_title, getAppTitle(lang))
        views.setTextColor(R.id.widget_app_title, accentTitleColor)
        views.setTextViewText(R.id.widget_city_text, localizedCity)
        views.setTextColor(R.id.widget_city_text, primaryTextColor)

        // Theme-matched live analog clock
        views.setViewVisibility(R.id.widget_analog_clock_dark, if (isDark) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.widget_analog_clock_light, if (isDark) View.GONE else View.VISIBLE)

        // Hero date & occasion
        views.setTextViewText(R.id.widget_hero_date_text, heroDateText)
        views.setTextColor(R.id.widget_hero_date_text, primaryTextColor)

        val minHeightDp = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 220) ?: 220
        val isCompactHeight = minHeightDp in 1..175

        if (firstOccasion != null && !isCompactHeight) {
            views.setViewVisibility(R.id.widget_occasion_text, View.VISIBLE)
            views.setTextViewText(R.id.widget_occasion_text, "• ${firstOccasion.getTitle(lang)}")
            views.setTextColor(R.id.widget_occasion_text, occasionColor)
        } else {
            views.setViewVisibility(R.id.widget_occasion_text, View.GONE)
        }

        // Triple dates row with explicit month numbers (1-12)
        views.setTextViewText(R.id.widget_solar_label, getShortCalendarLabelWithMonth(CalendarType.SOLAR, lang, jMonthNum))
        views.setTextViewText(R.id.widget_solar_value, solarCompact)
        views.setTextViewText(R.id.widget_lunar_label, getShortCalendarLabelWithMonth(CalendarType.LUNAR, lang, hMonthNum))
        views.setTextViewText(R.id.widget_lunar_value, lunarCompact)
        views.setTextViewText(R.id.widget_gregorian_label, getShortCalendarLabelWithMonth(CalendarType.GREGORIAN, lang, gMonthNum))
        views.setTextViewText(R.id.widget_gregorian_value, gregCompact)

        val calBoxes = listOf(
            Triple(CalendarType.SOLAR, R.id.widget_solar_box, Pair(R.id.widget_solar_label, R.id.widget_solar_value)),
            Triple(CalendarType.LUNAR, R.id.widget_lunar_box, Pair(R.id.widget_lunar_label, R.id.widget_lunar_value)),
            Triple(CalendarType.GREGORIAN, R.id.widget_gregorian_box, Pair(R.id.widget_gregorian_label, R.id.widget_gregorian_value))
        )
        for ((type, boxId, textIds) in calBoxes) {
            val selected = type == primaryCalendar
            views.setInt(boxId, "setBackgroundResource", if (selected) bgItemActiveRes else bgItemNormalRes)
            views.setTextColor(textIds.first, if (selected) activeLabelColor else secondaryTextColor)
            views.setTextColor(textIds.second, primaryTextColor)
        }

        // Next prayer banner (hidden in compact 4x2 heights to avoid clipping)
        if (isCompactHeight) {
            views.setViewVisibility(R.id.widget_next_prayer_banner, View.GONE)
        } else {
            views.setViewVisibility(R.id.widget_next_prayer_banner, View.VISIBLE)
            val nextPrefix = when (lang) {
                AppLanguage.PERSIAN -> "اذان بعدی:"
                AppLanguage.PASHTO -> "راتلونکی اذان:"
                AppLanguage.ARABIC -> "الصلاة القادمة:"
                AppLanguage.ENGLISH -> "Next:"
            }
            views.setTextViewText(R.id.widget_next_prayer_title, "$nextPrefix ${nextPrayerInfo.nextPrayerName}")
            views.setTextColor(R.id.widget_next_prayer_title, activeLabelColor)

            val remainingStr = formatRemainingTime(nextPrayerInfo.remainingSeconds, lang, digitStyle)
            val localizedNextTime = nextPrayerInfo.nextPrayerTime.toLocalizedDigits(digitStyle)
            views.setTextViewText(R.id.widget_next_prayer_remaining, "$localizedNextTime • $remainingStr")
            views.setTextColor(R.id.widget_next_prayer_remaining, primaryTextColor)
        }

        // 6 prayer time cells
        val prayerLabels = getShortPrayerLabels(lang)
        val prayerSlots = listOf(
            Triple(R.id.widget_prayer_fajr_box, R.id.widget_prayer_fajr_label, R.id.widget_prayer_fajr_time),
            Triple(R.id.widget_prayer_sunrise_box, R.id.widget_prayer_sunrise_label, R.id.widget_prayer_sunrise_time),
            Triple(R.id.widget_prayer_dhuhr_box, R.id.widget_prayer_dhuhr_label, R.id.widget_prayer_dhuhr_time),
            Triple(R.id.widget_prayer_asr_box, R.id.widget_prayer_asr_label, R.id.widget_prayer_asr_time),
            Triple(R.id.widget_prayer_maghrib_box, R.id.widget_prayer_maghrib_label, R.id.widget_prayer_maghrib_time),
            Triple(R.id.widget_prayer_isha_box, R.id.widget_prayer_isha_label, R.id.widget_prayer_isha_time)
        )

        prayerSlots.forEachIndexed { index, (boxId, labelId, timeId) ->
            val isNext = index == nextPrayerIndex
            views.setInt(boxId, "setBackgroundResource", if (isNext) bgItemActiveRes else bgItemNormalRes)
            views.setTextViewText(labelId, prayerLabels[index])
            views.setTextColor(labelId, if (isNext) activeLabelColor else secondaryTextColor)
            views.setTextViewText(timeId, prayerTimesList[index].toLocalizedDigits(digitStyle))
            views.setTextColor(timeId, primaryTextColor)
        }

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun findNextPrayerIndex(times: List<String>, now: LocalTime): Int {
        for (i in times.indices) {
            val parsed = try {
                val parts = times[i].trim().split(":")
                LocalTime.of(parts[0].toInt(), parts[1].toInt())
            } catch (_: Exception) {
                LocalTime.NOON
            }
            if (now.isBefore(parsed)) {
                return i
            }
        }
        return 0
    }

    private fun getAppTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.PERSIAN -> "تقویم منار جام"
        AppLanguage.PASHTO -> "د منار جام تقویم"
        AppLanguage.ARABIC -> "تقويم منارة جام"
        AppLanguage.ENGLISH -> "Minar-e-Jam"
    }

    private fun getShortCalendarLabelWithMonth(
        type: CalendarType,
        lang: AppLanguage,
        monthNumber: String
    ): String = when (type) {
        CalendarType.SOLAR -> when (lang) {
            AppLanguage.PERSIAN -> "شمسی • ماه $monthNumber"
            AppLanguage.PASHTO -> "لمريز • $monthNumber"
            AppLanguage.ARABIC -> "شمسي • $monthNumber"
            AppLanguage.ENGLISH -> "Solar • M$monthNumber"
        }
        CalendarType.LUNAR -> when (lang) {
            AppLanguage.PERSIAN -> "قمری • ماه $monthNumber"
            AppLanguage.PASHTO -> "قمري • $monthNumber"
            AppLanguage.ARABIC -> "قمري • $monthNumber"
            AppLanguage.ENGLISH -> "Lunar • M$monthNumber"
        }
        CalendarType.GREGORIAN -> when (lang) {
            AppLanguage.PERSIAN -> "میلادی • ماه $monthNumber"
            AppLanguage.PASHTO -> "میلادي • $monthNumber"
            AppLanguage.ARABIC -> "ميلادي • $monthNumber"
            AppLanguage.ENGLISH -> "Greg • M$monthNumber"
        }
    }

    private fun getShortPrayerLabels(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.PERSIAN -> listOf("صبح", "طلوع", "ظهر", "عصر", "مغرب", "عشاء")
        AppLanguage.PASHTO -> listOf("سهار", "لمر خاته", "غرمه", "مازیګر", "ماښام", "خفتن")
        AppLanguage.ARABIC -> listOf("الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء")
        AppLanguage.ENGLISH -> listOf("Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha")
    }

    private fun formatRemainingTime(
        remainingSeconds: Long,
        lang: AppLanguage,
        digitStyle: DigitStyle
    ): String {
        val totalMinutes = ((remainingSeconds + 59) / 60).coerceAtLeast(1)
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        val hStr = hours.toInt().toLocalizedDigits(digitStyle)
        val mStr = mins.toInt().toLocalizedDigits(digitStyle)
        return when (lang) {
            AppLanguage.PERSIAN -> if (hours > 0) "$hStr ساعت و $mStr دقیقه مانده" else "$mStr دقیقه مانده"
            AppLanguage.PASHTO -> if (hours > 0) "$hStr ساعته او $mStr دقیقې پاتې" else "$mStr دقیقې پاتې"
            AppLanguage.ARABIC -> if (hours > 0) "متبقي $hStr س و $mStr د" else "متبقي $mStr دقيقة"
            AppLanguage.ENGLISH -> if (hours > 0) "${hStr}h ${mStr}m left" else "${mStr}m left"
        }
    }
}
