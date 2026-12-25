package com.example.data.service

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.calendar.AppLanguage
import com.example.data.calendar.CalendarConverter
import com.example.data.calendar.CalendarData
import com.example.data.calendar.CalendarType
import com.example.data.calendar.DigitStyle
import com.example.data.calendar.HolidayRegion
import com.example.data.calendar.SolarNamingVariant
import com.example.data.calendar.toLocalizedDigits
import java.time.LocalDate
import java.util.Calendar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object DailyNotificationHelper {

    const val CHANNEL_ID = "daily_drawer_message_channel"
    const val NOTIFICATION_ID = 1001
    const val PREFS_NAME = "minar_jam_admin_prefs"

    const val KEY_DRAWER_ENABLED = "daily_drawer_notification_enabled"
    const val KEY_CUSTOM_ADMIN_MESSAGE = "admin_broadcast_drawer_message"

    val DAILY_MESSAGES = listOf(
        "حضرت محمد (ص): بهترین مردم سودمندترین آنان برای دیگران است.",
        "حضرت محمد (ص): مسلمان کسی است که مردم از زبان و دست او در امان و آسایش باشند.",
        "حضرت محمد (ص): خوش‌رویی و حسن خلق، کینه‌ها را می‌زداید و دوستی و محبت می‌آفریند.",
        "حضرت محمد (ص): هر کس راهی برای علم‌آموزی برود، خداوند راه بهشت را برایش آسان می‌سازد.",
        "حضرت محمد (ص): پاکیزگی نیمی از ایمان است و انسان پاکیزه محبوب درگاه الهی است.",
        "حضرت محمد (ص): صدقه دادن مال را کم نمی‌کند، بلکه برکت و پاداش آن را فزونی می‌بخشد.",
        "حضرت محمد (ص): داناترین مردم کسی است که دانش دیگران را به دانش خود بیفزاید.",
        "حضرت محمد (ص): به یکدیگر محبت کنید و گره از کار برادران دینی خود بگشایید.",
        "حضرت محمد (ص): به یکدیگر هدیه دهید تا بذر محبت در دل‌هایتان ریشه بدواند.",
        "حضرت محمد (ص): مهربانی در هیچ چیزی قرار نگرفت مگر اینکه آن را زینت بخشید.",
        "حضرت محمد (ص): روزیِ با برکت در کسب حلال و رعایت انصاف و امانت‌داری در کارهاست.",
        "حضرت محمد (ص): مومن آیینه‌ی مومن است و با نرمی و دلسوزی راهنمایی می‌کند.",
        "حضرت محمد (ص): سلامت و تندرستی و آسودگی، دو نعمت بزرگ الهی هستند؛ قدردانشان باشیم.",
        "حضرت محمد (ص): تبسم تو در روی برادر مسلمانت، صدقه‌ای ارزشمند به حساب می‌آید.",
        "حضرت محمد (ص): هیچ‌یک از شما ایمان واقعی ندارد مگر اینکه آنچه برای خود می‌پسندد برای برادرش نیز بپسندد.",
        "حضرت محمد (ص): بر شما باد راستگویی، چرا که راستگویی به نیکی و نیکی به بهشت رهنمون می‌شود.",
        "حضرت محمد (ص): قوی‌ترین شما کسی است که هنگام خشم، عنان نفس خود را مهار کند.",
        "حضرت محمد (ص): هر کس به خدا و روز قیامت ایمان دارد، سخن نیکو بگوید یا سکوت اختیار کند.",
        "حضرت محمد (ص): آسان بگیرید و سخت نگیرید، مژده دهید و مردم را ناامید و دل‌زده نسازید.",
        "حضرت محمد (ص): صله رحم و نیکی به خویشاوندان، مایه برکت عمر و فزونی رزق و روزی است.",
        "حضرت محمد (ص): برترین عمل نزد خداوند، نماز اول وقت و نیکی و احترام به والدین است.",
        "حضرت محمد (ص): بهترین خانه خانه‌ای است که در آن به یتیمی با اکرام و مهربانی رسیدگی شود.",
        "حضرت علی (رض): نیکی به پدر و مادر، بزرگ‌ترین واجب الهی و کلید گشایش روزی است.",
        "حضرت علی (رض): فرصت‌ها مانند ابرها می‌گذرند؛ فرصت‌های خیر و خدمت را غنیمت شمارید.",
        "حضرت علی (رض): صبوری در برابر سختی‌ها، کلید پیروزی و آرامش درون است.",
        "حضرت علی (رض): نادانی تاریکی است و دانش و آگاهی، چراغ راه سعادت انسان است.",
        "حضرت علی (رض): خود را به کارهای خیر و گفتار نیک عادت دهید تا محبوب دل‌ها شوید.",
        "حضرت علی (رض): ارزش و بهاء هر انسان، به اندازه همت، راستی و دانش اوست.",
        "قرآن کریم: أَلا بِذِکْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ (همانا با یاد خدا دل‌ها آرام می‌گیرد.)",
        "قرآن کریم: إِنَّ مَعَ الْعُسْرِ یُسْرًا (همانا همراه با هر سختی آسانی و گشایش است.)",
        "خدایا امروزمان را با نور هدایت، آرامش دل، تندرستی و رزق حلال سرشار فرما."
    )

    fun getTodayMessage(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val customMsg = prefs.getString(KEY_CUSTOM_ADMIN_MESSAGE, null)
        if (!customMsg.isNullOrBlank()) {
            return customMsg.trim()
        }
        val today = LocalDate.now()
        val index = kotlin.math.abs(today.dayOfYear + today.year * 31) % DAILY_MESSAGES.size
        return DAILY_MESSAGES[index]
    }

    fun isNotificationDrawerEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_DRAWER_ENABLED, true)
    }

    fun setNotificationDrawerEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_DRAWER_ENABLED, enabled).apply()
        if (enabled) {
            updateDailyDrawerNotification(context)
            scheduleDailyAlarm(context)
        } else {
            cancelDailyDrawerNotification(context)
        }
    }

    fun setCustomAdminMessage(context: Context, message: String?) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (message.isNullOrBlank()) {
            prefs.edit().remove(KEY_CUSTOM_ADMIN_MESSAGE).apply()
        } else {
            prefs.edit().putString(KEY_CUSTOM_ADMIN_MESSAGE, message.trim()).apply()
        }
        if (isNotificationDrawerEnabled(context)) {
            updateDailyDrawerNotification(context)
        }
    }

    fun getCustomAdminMessage(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_CUSTOM_ADMIN_MESSAGE, null)
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "پیام روزانه و تقویم در کشوی اعلانات",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "نمایش تاریخ جاری و پیام حکمت‌آموز روز در کشوی اعلانات (Notification Drawer)"
                setShowBadge(false)
                enableVibration(false)
                setSound(null, null)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun getNotificationContent(context: Context): Pair<String, String> {
        val todayDate = LocalDate.now()
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val holidayRegion = HolidayRegion.values().find {
            it.id == prefs.getString("holiday_region", "afghanistan")
        } ?: HolidayRegion.AFGHANISTAN
        val solarVariant = SolarNamingVariant.values().find {
            it.id == prefs.getString("solar_naming_variant", "afghan")
        } ?: SolarNamingVariant.AFGHAN
        val digitStyle = DigitStyle.values().find {
            it.name.equals(prefs.getString("digit_style", "EASTERN"), ignoreCase = true)
        } ?: DigitStyle.EASTERN
        val lang = AppLanguage.values().find {
            it.code == prefs.getString("app_language", "fa")
        } ?: AppLanguage.PERSIAN

        val tripleDate = CalendarConverter.fromGregorian(todayDate, 0)
        val jalali = tripleDate.jalaliDate
        val hijri = tripleDate.hijriDate
        val solarMonthName = CalendarData.getMonthName(CalendarType.SOLAR, jalali.month, lang, solarVariant)
        val hijriMonthName = CalendarData.getMonthName(CalendarType.LUNAR, hijri.month, lang)
        val gregorianMonthName = CalendarData.getMonthName(CalendarType.GREGORIAN, todayDate.monthValue, lang, solarVariant)
        val dayOfWeekName = CalendarData.getWeekdayName(todayDate.dayOfWeek, lang)

        val jDayStr = jalali.day.toLocalizedDigits(digitStyle)
        val jYearStr = jalali.year.toLocalizedDigits(digitStyle)
        val hDayStr = hijri.day.toLocalizedDigits(digitStyle)
        val hYearStr = hijri.year.toLocalizedDigits(digitStyle)
        val gDayStr = todayDate.dayOfMonth.toLocalizedDigits(digitStyle)
        val gYearStr = todayDate.year.toLocalizedDigits(digitStyle)

        val title = "🗓️ $dayOfWeekName $jDayStr $solarMonthName $jYearStr | $hDayStr $hijriMonthName"

        val dailyMessage = getTodayMessage(context)

        // Find today's occasion if any
        val occasions = CalendarConverter.getOccasionsForDate(tripleDate, holidayRegion)
        val occasionSummary = if (occasions.isNotEmpty()) {
            val occ = occasions.first()
            val holidayTag = if (occ.isHolidayFor(holidayRegion)) " (رخصتی عمومی)" else ""
            "🎉 مناسبت امروز: ${occ.titleFa}$holidayTag\n"
        } else {
            ""
        }

        val bigText = buildString {
            append("🗓️ $dayOfWeekName، $jDayStr $solarMonthName $jYearStr خورشیدی\n")
            append("🌙 $hDayStr $hijriMonthName $hYearStr هـ.ق  •  🌍 $gDayStr $gregorianMonthName $gYearStr میلادی\n")
            if (occasionSummary.isNotEmpty()) {
                append(occasionSummary)
            }
            append("✨ پیام روز:\n«$dailyMessage»")
        }

        return Pair(title, bigText)
    }

    fun updateDailyDrawerNotification(context: Context) {
        if (!isNotificationDrawerEnabled(context)) {
            cancelDailyDrawerNotification(context)
            return
        }

        createNotificationChannel(context)

        val (title, bigText) = getNotificationContent(context)
        val dailyMessage = getTodayMessage(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_calendar)
            .setContentTitle(title)
            .setContentText("✨ پیام روز: $dailyMessage")
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setOngoing(true) // Pinned in notification shade (کشوی اعلانات)
            .setAutoCancel(false)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setSubText("تقویم منار جام | پیام روز")

        try {
            val largeIconBitmap = BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher)
            if (largeIconBitmap != null) {
                notificationBuilder.setLargeIcon(largeIconBitmap)
            }
        } catch (_: Exception) {}

        try {
            val manager = NotificationManagerCompat.from(context)
            manager.notify(NOTIFICATION_ID, notificationBuilder.build())
        } catch (_: SecurityException) {
            // Android 13+ permission not yet granted; will show once permission is granted
        }
    }

    fun cancelDailyDrawerNotification(context: Context) {
        try {
            val manager = NotificationManagerCompat.from(context)
            manager.cancel(NOTIFICATION_ID)
        } catch (_: Exception) {}
    }

    private const val BROADCAST_ALERT_NOTIFICATION_ID = 1009
    private const val BROADCAST_CHANNEL_ID = "channel_minar_jam_admin_broadcast"

    private fun createBroadcastNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                BROADCAST_CHANNEL_ID,
                "پیام‌های مهم مدیریت تقویم منار جام",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "نمایش پیام‌های زنده ارسالی توسط مدیریت تقویم منار جام"
                enableVibration(true)
                setShowBadge(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun showNewBroadcastAlertNotification(context: Context, message: String) {
        if (message.isBlank()) return
        createBroadcastNotificationChannel(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1003,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, BROADCAST_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_calendar)
            .setContentTitle("📢 پیام جدید از مدیریت تقویم منار جام")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText("✨ پیام جدید مدیریت:\n«$message»"))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

        try {
            val manager = NotificationManagerCompat.from(context)
            manager.notify(BROADCAST_ALERT_NOTIFICATION_ID, builder.build())
        } catch (_: SecurityException) {}
    }

    fun scheduleDailyAlarm(context: Context) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, DailyNotificationReceiver::class.java).apply {
                action = DailyNotificationReceiver.ACTION_UPDATE_DAILY_NOTIFICATION
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                1002,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 5) // 5:00 AM daily
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                if (before(Calendar.getInstance())) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            alarmManager.setInexactRepeating(
                AlarmManager.RTC,
                calendar.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        } catch (_: Exception) {}
    }
}

class DailyNotificationReceiver : BroadcastReceiver() {
    companion object {
        const val ACTION_UPDATE_DAILY_NOTIFICATION = "com.example.action.UPDATE_DAILY_NOTIFICATION"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            ACTION_UPDATE_DAILY_NOTIFICATION -> {
                DailyNotificationHelper.updateDailyDrawerNotification(context)
                DailyNotificationHelper.scheduleDailyAlarm(context)

                // Background check for updated cloud broadcast announcements
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val payload = ServerSyncService.fetchCloudServerData(null)
                        payload?.let { data ->
                            val cloudMsg = data.broadcastMessage?.trim()
                            val currentMsg = DailyNotificationHelper.getCustomAdminMessage(context)?.trim()
                            if (cloudMsg != currentMsg) {
                                DailyNotificationHelper.setCustomAdminMessage(context, cloudMsg)
                                DailyNotificationHelper.updateDailyDrawerNotification(context)
                                if (!cloudMsg.isNullOrBlank()) {
                                    DailyNotificationHelper.showNewBroadcastAlertNotification(context, cloudMsg)
                                }
                            }
                        }
                    } catch (_: Exception) {
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
