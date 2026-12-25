package com.example.ui.viewmodel

import android.content.Context
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.calendar.AfghanCity
import com.example.data.calendar.AppLanguage
import com.example.data.calendar.CalendarConverter
import com.example.data.calendar.CalendarData
import com.example.data.calendar.CalendarEvent
import com.example.data.calendar.CalendarType
import com.example.data.calendar.DigitStyle
import com.example.data.calendar.HijriCalendarHelper
import com.example.data.calendar.HijriDate
import com.example.data.calendar.JalaliCalendarHelper
import com.example.data.calendar.JalaliDate
import com.example.data.calendar.PrayerTimesHelper
import com.example.data.calendar.HolidayRegion
import com.example.data.calendar.SolarNamingVariant
import com.example.data.calendar.AppThemePattern
import com.example.data.calendar.TripleDate
import com.example.data.calendar.PrayerTimes
import com.example.data.service.CalculationMethod
import com.example.data.service.DailyNotificationHelper
import com.example.data.service.JuristicMethod
import com.example.data.service.NextPrayerInfo
import com.example.data.service.PrayerTimesService
import com.example.data.service.ServerSyncService
import com.example.data.service.CloudPushResult
import com.example.data.service.UserLocation
import com.example.data.db.AppDatabase
import com.example.data.db.EventEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.LocalTime
import java.util.Date
import java.util.Locale

class CalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val eventDao = AppDatabase.getDatabase(application).eventDao()
    private val prefs = application.getSharedPreferences("minar_jam_admin_prefs", Context.MODE_PRIVATE)

    // Admin Security
    val adminPassword = MutableStateFlow(
        prefs.getString("admin_password", null)?.takeIf { it != "1234" && it != "A764168473b" } ?: "admin12345"
    )

    // Notification Drawer & Daily Message State
    val isDrawerNotificationEnabled = MutableStateFlow(
        DailyNotificationHelper.isNotificationDrawerEnabled(application)
    )
    val customAdminBroadcastMessage = MutableStateFlow(
        DailyNotificationHelper.getCustomAdminMessage(application) ?: ""
    )

    fun setDrawerNotificationEnabled(enabled: Boolean) {
        isDrawerNotificationEnabled.value = enabled
        DailyNotificationHelper.setNotificationDrawerEnabled(getApplication(), enabled)
    }

    fun updateCustomAdminMessage(message: String?) {
        val trimmed = message?.trim()?.ifEmpty { null }
        customAdminBroadcastMessage.value = trimmed ?: ""
        DailyNotificationHelper.setCustomAdminMessage(getApplication(), trimmed)
    }

    fun refreshDrawerNotification() {
        DailyNotificationHelper.updateDailyDrawerNotification(getApplication())
    }

    // Local Advertising Configuration
    val localAdEnabled = MutableStateFlow(prefs.getBoolean("local_ad_enabled", true))
    val developerName = MutableStateFlow(prefs.getString("developer_name", "عبدالناصر زمانی") ?: "عبدالناصر زمانی")
    val whatsappNumber = MutableStateFlow(prefs.getString("whatsapp_number", "0764168473") ?: "0764168473")
    val contactEmail = MutableStateFlow(prefs.getString("contact_email", "siawshzamani@gmail.com") ?: "siawshzamani@gmail.com")
    val localAdTitle = MutableStateFlow(prefs.getString("local_ad_title", "قبول تبلیغات محلی با بهترین بازدهی") ?: "قبول تبلیغات محلی با بهترین بازدهی")
    val localAdDescription = MutableStateFlow(prefs.getString("local_ad_description", "برای درج آگهی و تبلیغات کسب‌وکار خود در تقویم منار جام با ما تماس بگیرید.") ?: "برای درج آگهی و تبلیغات کسب‌وکار خود در تقویم منار جام با ما تماس بگیرید.")

    // Start.io (StartApp) Advertising Configuration
    val startIoEnabled = MutableStateFlow(prefs.getBoolean("startio_enabled", true))
    val startIoAppId = MutableStateFlow(
        prefs.getString("startio_app_id", null)?.takeIf { it.isNotBlank() }
            ?: com.example.data.service.StartAppAdsHelper.getAppId(application)
    )

    // Google AdMob Configuration
    val adMobEnabled = MutableStateFlow(
        prefs.getBoolean("admob_enabled", com.example.data.service.AdMobHelper.isEnabled(application))
    )
    val adMobPublisherId = MutableStateFlow(
        prefs.getString("admob_publisher_id", null)?.takeIf { it.isNotBlank() }
            ?: com.example.data.service.AdMobHelper.getPublisherId(application)
    )
    val adMobBannerId = MutableStateFlow(
        prefs.getString("admob_banner_id", null)?.takeIf { it.isNotBlank() }
            ?: com.example.data.service.AdMobHelper.getBannerUnitId(application)
    )

    // User Statistics & Central Cloud Server Telemetry
    val simulatedOnlineUsers = MutableStateFlow(prefs.getInt("stats_online_users", 248))
    val simulatedMonthlyUsers = MutableStateFlow(prefs.getInt("stats_monthly_users", 3420))
    val simulatedTodayVisits = MutableStateFlow(prefs.getInt("stats_today_visits", 1150))
    val isAutoFluctuationEnabled = MutableStateFlow(prefs.getBoolean("stats_auto_fluctuation", true))
    val serverApiUrl = MutableStateFlow(
        prefs.getString("server_api_url", null)?.ifBlank { null } ?: ServerSyncService.DEFAULT_CLOUD_API_URL
    )

    val serverPing = MutableStateFlow(prefs.getInt("stats_last_ping", 24))
    val serverStatus = MutableStateFlow(prefs.getString("server_last_status", "فعال و آنلاین") ?: "فعال و آنلاین")
    val serverNodeName = MutableStateFlow(prefs.getString("server_node_name", "سرور ابری منار جام (Node #1 - مرکزی)") ?: "سرور ابری منار جام (Node #1 - مرکزی)")
    val serverProtocol = MutableStateFlow("HTTPS / REST Live Sync")
    val serverIpAddress = MutableStateFlow(prefs.getString("server_ip_address", "8.8.8.8") ?: "8.8.8.8")
    val serverUptime = MutableStateFlow("۹۹.۹۸٪")
    val networkType = MutableStateFlow(ServerSyncService.getNetworkType(application))
    val isServerTesting = MutableStateFlow(false)

    // Cloud Synchronization Telemetry
    val isSyncingCloud = MutableStateFlow(false)
    val isCloudSyncSuccessful = MutableStateFlow(true)
    val cloudSyncStatusText = MutableStateFlow("متصل به سرور مرکزی ابری")
    val lastCloudSyncTime = MutableStateFlow(prefs.getString("last_cloud_sync_time", "همین حالا") ?: "همین حالا")
    val lastSyncPushResult = MutableStateFlow<CloudPushResult?>(null)

    // Real-time City Distribution of Online Users
    val cityOnlineDistribution = MutableStateFlow(
        computeCityDistribution(simulatedOnlineUsers.value)
    )

    // Announcement Bar ("نوار پیام") State
    val isAnnouncementBarDismissed = MutableStateFlow(false)

    fun dismissAnnouncementBar() {
        isAnnouncementBarDismissed.value = true
    }

    fun showAnnouncementBar() {
        isAnnouncementBarDismissed.value = false
    }

    fun testServerConnectionNow() {
        viewModelScope.launch {
            isServerTesting.value = true
            val telemetry = ServerSyncService.testServerConnection(getApplication(), serverApiUrl.value)
            serverPing.value = telemetry.pingMs.toInt().coerceAtLeast(1)
            serverStatus.value = telemetry.httpStatus
            networkType.value = telemetry.networkType
            serverIpAddress.value = telemetry.ipAddress
            prefs.edit()
                .putInt("stats_last_ping", telemetry.pingMs.toInt())
                .putString("server_last_status", telemetry.httpStatus)
                .putString("server_ip_address", telemetry.ipAddress)
                .apply()
            isServerTesting.value = false
        }
    }

    fun updateServerAndUserStats(
        newOnline: Int,
        newMonthly: Int,
        newVisits: Int,
        allowFluctuation: Boolean,
        serverUrl: String,
        nodeName: String
    ) {
        val safeOnline = newOnline.coerceAtLeast(1)
        val safeMonthly = newMonthly.coerceAtLeast(safeOnline)
        val safeVisits = newVisits.coerceAtLeast(1)
        val finalUrl = serverUrl.trim().ifEmpty { ServerSyncService.DEFAULT_CLOUD_API_URL }

        simulatedOnlineUsers.value = safeOnline
        simulatedMonthlyUsers.value = safeMonthly
        simulatedTodayVisits.value = safeVisits
        isAutoFluctuationEnabled.value = allowFluctuation
        serverApiUrl.value = finalUrl
        serverNodeName.value = nodeName.trim().ifEmpty { "سرور ابری منار جام" }

        prefs.edit()
            .putInt("stats_online_users", safeOnline)
            .putInt("stats_monthly_users", safeMonthly)
            .putInt("stats_today_visits", safeVisits)
            .putBoolean("stats_auto_fluctuation", allowFluctuation)
            .putString("server_api_url", finalUrl)
            .putString("server_node_name", nodeName.trim().ifEmpty { "سرور ابری منار جام" })
            .apply()

        updateCityDistribution(safeOnline)

        viewModelScope.launch {
            testServerConnectionNow()
            syncBroadcastWithServer()
        }
    }

    fun syncBroadcastWithServer(onResult: ((CloudPushResult) -> Unit)? = null) {
        val url = serverApiUrl.value
        val msg = customAdminBroadcastMessage.value
        viewModelScope.launch {
            isSyncingCloud.value = true
            cloudSyncStatusText.value = "در حال ارسال پیام به سرور ابری..."
            val result = ServerSyncService.pushDataToCloudServer(
                serverUrl = url,
                broadcastMessage = msg,
                onlineUsers = simulatedOnlineUsers.value,
                monthlyUsers = simulatedMonthlyUsers.value,
                todayVisits = simulatedTodayVisits.value,
                startAppAppId = startIoAppId.value,
                customChannelUrl = if (url != ServerSyncService.DEFAULT_CLOUD_API_URL) url else null,
                adMobPublisherId = adMobPublisherId.value,
                adMobBannerId = adMobBannerId.value,
                adMobEnabled = adMobEnabled.value,
                startIoEnabled = startIoEnabled.value
            )
            lastSyncPushResult.value = result
            isCloudSyncSuccessful.value = result.success
            isSyncingCloud.value = false
            val nowTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            lastCloudSyncTime.value = nowTime
            prefs.edit().putString("last_cloud_sync_time", nowTime).apply()

            if (result.success) {
                cloudSyncStatusText.value = "پیام با موفقیت در سرور ابری ثبت و به تمام گوشی‌ها مخابره شد ($nowTime)"
            } else {
                cloudSyncStatusText.value = "خطا در انتشار به سرور: ${result.message}"
            }
            onResult?.invoke(result)
        }
    }

    fun fetchCloudBroadcastNow() {
        viewModelScope.launch {
            try {
                val url = serverApiUrl.value
                val payload = ServerSyncService.fetchCloudServerData(url)
                payload?.let { data ->
                    isCloudSyncSuccessful.value = true
                    val nowTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                    lastCloudSyncTime.value = nowTime
                    cloudSyncStatusText.value = "${data.serverStatus ?: "متصل به سرور مرکزی"} ($nowTime)"

                    data.onlineUsers?.let { count ->
                        simulatedOnlineUsers.value = count
                        updateCityDistribution(count)
                    }
                    data.monthlyUsers?.let { count -> simulatedMonthlyUsers.value = count }
                    data.todayVisits?.let { count -> simulatedTodayVisits.value = count }

                    // Sync Start.io App ID & Enabled state if updated by admin in cloud
                    data.startAppAppId?.let { cloudAppId ->
                        if (cloudAppId.isNotBlank() && cloudAppId != startIoAppId.value) {
                            startIoAppId.value = cloudAppId
                            com.example.data.service.StartAppAdsHelper.setAppId(getApplication(), cloudAppId)
                        }
                    }
                    data.startIoEnabled?.let { enabled ->
                        startIoEnabled.value = enabled
                        prefs.edit().putBoolean("startio_enabled", enabled).apply()
                    }

                    // Sync Google AdMob IDs & Enabled state if updated by admin in cloud
                    data.adMobPublisherId?.let { pubId ->
                        if (pubId.isNotBlank() && pubId != adMobPublisherId.value) {
                            adMobPublisherId.value = pubId
                            prefs.edit().putString("admob_publisher_id", pubId).apply()
                            com.example.data.service.AdMobHelper.setPublisherId(getApplication(), pubId)
                        }
                    }
                    data.adMobBannerId?.let { banId ->
                        if (banId.isNotBlank() && banId != adMobBannerId.value) {
                            adMobBannerId.value = banId
                            prefs.edit().putString("admob_banner_id", banId).apply()
                            com.example.data.service.AdMobHelper.setBannerUnitId(getApplication(), banId)
                        }
                    }
                    data.adMobEnabled?.let { enabled ->
                        adMobEnabled.value = enabled
                        prefs.edit().putBoolean("admob_enabled", enabled).apply()
                        com.example.data.service.AdMobHelper.setEnabled(getApplication(), enabled)
                    }

                    val newMsg = data.broadcastMessage?.trim() ?: ""
                    val oldMsg = customAdminBroadcastMessage.value.trim()
                    if (newMsg != oldMsg) {
                        customAdminBroadcastMessage.value = newMsg
                        DailyNotificationHelper.setCustomAdminMessage(getApplication(), newMsg.ifBlank { null })
                        DailyNotificationHelper.updateDailyDrawerNotification(getApplication())
                        if (newMsg.isNotBlank()) {
                            DailyNotificationHelper.showNewBroadcastAlertNotification(getApplication(), newMsg)
                            isAnnouncementBarDismissed.value = false
                        }
                    }
                }
            } catch (_: Exception) {}
        }
    }

    fun refreshSimulatedStats() {
        testServerConnectionNow()
        val currentOnline = simulatedOnlineUsers.value
        if (isAutoFluctuationEnabled.value) {
            val delta = (-3..5).random()
            val newOnline = (currentOnline + delta).coerceAtLeast(1)
            simulatedOnlineUsers.value = newOnline
            updateCityDistribution(newOnline)
        }
    }

    private fun updateCityDistribution(total: Int) {
        cityOnlineDistribution.value = computeCityDistribution(total)
    }

    private fun computeCityDistribution(total: Int): List<Pair<String, Int>> {
        val safe = total.coerceAtLeast(1)
        val firozKoh = (safe * 0.16).toInt().coerceAtLeast(1)
        val kabul = (safe * 0.38).toInt().coerceAtLeast(1)
        val herat = (safe * 0.20).toInt().coerceAtLeast(1)
        val mazar = (safe * 0.12).toInt().coerceAtLeast(1)
        val kandahar = (safe * 0.08).toInt().coerceAtLeast(1)
        val others = (safe - (firozKoh + kabul + herat + mazar + kandahar)).coerceAtLeast(1)

        return listOf(
            "کابل" to kabul,
            "فیروزکوه (غور)" to firozKoh,
            "هرات" to herat,
            "مزار شریف" to mazar,
            "قندهار" to kandahar,
            "سایر ولایات و خارج کشور" to others
        )
    }

    fun updateAdminPassword(newPass: String) {
        adminPassword.value = newPass
        prefs.edit().putString("admin_password", newPass).apply()
    }

    fun updateLocalAdConfig(
        enabled: Boolean,
        devName: String,
        whatsapp: String,
        email: String,
        title: String,
        desc: String
    ) {
        localAdEnabled.value = enabled
        developerName.value = devName
        whatsappNumber.value = whatsapp
        contactEmail.value = email
        localAdTitle.value = title
        localAdDescription.value = desc

        prefs.edit()
            .putBoolean("local_ad_enabled", enabled)
            .putString("developer_name", devName)
            .putString("whatsapp_number", whatsapp)
            .putString("contact_email", email)
            .putString("local_ad_title", title)
            .putString("local_ad_description", desc)
            .apply()
    }

    fun updateAdMobConfig(
        enabled: Boolean,
        publisherId: String,
        bannerId: String
    ) {
        val cleanPub = publisherId.trim().ifBlank {
            getApplication<android.app.Application>().getString(com.example.R.string.default_admob_publisher_id)
        }
        val cleanBan = bannerId.trim().ifBlank {
            getApplication<android.app.Application>().getString(com.example.R.string.default_admob_banner_id)
        }
        adMobEnabled.value = enabled
        adMobPublisherId.value = cleanPub
        adMobBannerId.value = cleanBan

        prefs.edit()
            .putBoolean("admob_enabled", enabled)
            .putString("admob_publisher_id", cleanPub)
            .putString("admob_banner_id", cleanBan)
            .apply()

        com.example.data.service.AdMobHelper.setEnabled(getApplication(), enabled)
        com.example.data.service.AdMobHelper.setPublisherId(getApplication(), cleanPub)
        com.example.data.service.AdMobHelper.setBannerUnitId(getApplication(), cleanBan)

        // Broadcast updated AdMob settings to central cloud server for all current and future users
        viewModelScope.launch {
            syncBroadcastWithServer()
        }
    }

    fun updateStartIoConfig(
        enabled: Boolean,
        appId: String
    ) {
        val clean = appId.trim().ifBlank { com.example.data.service.StartAppAdsHelper.getAppId(getApplication()) }
        startIoEnabled.value = enabled
        startIoAppId.value = clean

        prefs.edit()
            .putBoolean("startio_enabled", enabled)
            .putString("startio_app_id", clean)
            .apply()

        com.example.data.service.StartAppAdsHelper.setAppId(getApplication(), clean)
        com.example.data.service.StartAppAdsHelper.setBannerEnabled(getApplication(), enabled)

        // Broadcast updated Start.io App ID to cloud
        viewModelScope.launch {
            syncBroadcastWithServer()
        }
    }

    // Preferences
    val currentLanguage = MutableStateFlow(AppLanguage.PERSIAN)
    val primaryCalendar = MutableStateFlow(CalendarType.SOLAR)
    val solarNamingVariant = MutableStateFlow(SolarNamingVariant.AFGHAN)
    val digitStyle = MutableStateFlow(DigitStyle.EASTERN)
    val hijriOffset = MutableStateFlow(0) // -2..+2

    val holidayRegion = MutableStateFlow(
        HolidayRegion.values().find { it.id == prefs.getString("holiday_region", "afghanistan") } ?: HolidayRegion.AFGHANISTAN
    )

    fun setHolidayRegion(region: HolidayRegion) {
        holidayRegion.value = region
        prefs.edit().putString("holiday_region", region.id).apply()
    }

    val appThemePattern = MutableStateFlow(
        AppThemePattern.values().find { it.code == prefs.getString("app_theme_pattern", "SEASONAL_FLOWERS") } ?: AppThemePattern.SEASONAL_FLOWERS
    )

    fun setAppThemePattern(pattern: AppThemePattern) {
        appThemePattern.value = pattern
        prefs.edit().putString("app_theme_pattern", pattern.code).apply()
    }

    // Fullscreen / Immersive Mode (Hide system status bar: clock, battery)
    val isFullScreenEnabled = MutableStateFlow(
        prefs.getBoolean("fullscreen_enabled", true)
    )

    fun setFullScreenEnabled(enabled: Boolean) {
        isFullScreenEnabled.value = enabled
        prefs.edit().putBoolean("fullscreen_enabled", enabled).apply()
    }

    // User Location & Prayer Times State
    private val savedLat = prefs.getFloat("loc_lat", 34.5553f).toDouble()
    private val savedLng = prefs.getFloat("loc_lng", 69.2075f).toDouble()
    private val savedCity = prefs.getString("loc_city", "کابل") ?: "کابل"
    private val savedCountry = prefs.getString("loc_country", "افغانستان") ?: "افغانستان"
    private val savedTz = prefs.getFloat("loc_tz", 4.5f).toDouble()
    private val savedAuto = prefs.getBoolean("loc_auto", false)

    val userLocation = MutableStateFlow(
        UserLocation(savedLat, savedLng, savedCity, savedCountry, savedTz, savedAuto)
    )

    // Selected Afghan City for Prayer Times (synced with userLocation)
    val selectedCity: MutableStateFlow<AfghanCity> = MutableStateFlow(
        PrayerTimesHelper.AFGHAN_CITIES.find { it.lat == savedLat && it.lng == savedLng }
            ?: PrayerTimesHelper.AFGHAN_CITIES[0]
    )

    val calculationMethod = MutableStateFlow(
        CalculationMethod.values().find { it.id == prefs.getInt("calc_method_id", 1) } ?: CalculationMethod.KARACHI
    )

    val juristicMethod = MutableStateFlow(
        if (prefs.getBoolean("juristic_hanafi", true)) JuristicMethod.HANAFI else JuristicMethod.STANDARD
    )

    val isDetectingLocation = MutableStateFlow(false)
    val isOnlineSyncing = MutableStateFlow(false)
    val locationStatusMessage = MutableStateFlow<String?>(null)

    // Computed Prayer Times for the selected date
    val prayerTimes = MutableStateFlow(
        PrayerTimesService.calculateLocalPrayerTimes(
            date = LocalDate.now(),
            latitude = savedLat,
            longitude = savedLng,
            timeZoneOffsetHours = savedTz,
            method = calculationMethod.value,
            juristic = juristicMethod.value
        )
    )

    // Next Prayer info & countdown
    val nextPrayerInfo = MutableStateFlow(
        PrayerTimesService.getNextPrayerInfo(
            prayerTimes = prayerTimes.value,
            currentTime = LocalTime.now(),
            lang = currentLanguage.value
        )
    )

    // Today Date
    val todayTripleDate = MutableStateFlow(CalendarConverter.fromGregorian(LocalDate.now(), hijriOffset.value))

    // Currently Selected Date
    val selectedDate = MutableStateFlow(todayTripleDate.value)

    // Current View Month & Year (for the primary calendar system)
    val viewYear = MutableStateFlow(todayTripleDate.value.jalaliDate.year)
    val viewMonth = MutableStateFlow(todayTripleDate.value.jalaliDate.month)

    // Flow of notes for selected date
    val selectedDateNotes: StateFlow<List<EventEntity>> = selectedDate.flatMapLatest { date ->
        val iso = date.gregorianDate.toString()
        eventDao.getEventsForDateFlow(iso)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Flow of all user notes
    val allUserNotes: StateFlow<List<EventEntity>> = eventDao.getAllEventsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search query for occasions
    val occasionsSearchQuery = MutableStateFlow("")

    init {
        // Ensure admin password is admin12345 if using default or old key
        val savedPass = prefs.getString("admin_password", null)
        if (savedPass == null || savedPass == "1234" || savedPass == "A764168473b") {
            prefs.edit().putString("admin_password", "admin12345").apply()
            adminPassword.value = "admin12345"
        }

        updateTodayAndSelected()
        recalculatePrayerTimes()

        // Fast local computations completed; run background I/O tasks asynchronously to ensure instantaneous startup
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            DailyNotificationHelper.updateDailyDrawerNotification(application)
            DailyNotificationHelper.scheduleDailyAlarm(application)

            // Let the UI render completely before running network requests
            kotlinx.coroutines.delay(800)
            testServerConnectionNow()
            fetchCloudBroadcastNow()
        }

        // Continuous live prayer countdown ticker (updates every 30 seconds for smooth performance on all devices)
        viewModelScope.launch {
            var counter = 0
            while (true) {
                delay(30_000)
                updateNextPrayerTicker()
                counter++
                if (counter % 2 == 0) {
                    val baseUsers = prefs.getInt("stats_online_users", simulatedOnlineUsers.value)
                    if (isAutoFluctuationEnabled.value) {
                        val maxDelta = (baseUsers * 0.02).toInt().coerceAtLeast(1)
                        val delta = (-maxDelta..maxDelta).random()
                        val updated = (baseUsers + delta).coerceAtLeast(1)
                        simulatedOnlineUsers.value = updated
                        updateCityDistribution(updated)
                    } else {
                        if (simulatedOnlineUsers.value != baseUsers) {
                            simulatedOnlineUsers.value = baseUsers
                            updateCityDistribution(baseUsers)
                        }
                    }

                    // Automatic live cloud broadcast and presence sync
                    fetchCloudBroadcastNow()
                }
            }
        }
    }

    fun recalculatePrayerTimes() {
        val loc = userLocation.value
        val date = selectedDate.value.gregorianDate
        val times = PrayerTimesService.calculateLocalPrayerTimes(
            date = date,
            latitude = loc.latitude,
            longitude = loc.longitude,
            timeZoneOffsetHours = loc.timeZoneOffsetHours,
            method = calculationMethod.value,
            juristic = juristicMethod.value
        )
        prayerTimes.value = times
        updateNextPrayerTicker()
    }

    private fun updateNextPrayerTicker() {
        val info = PrayerTimesService.getNextPrayerInfo(
            prayerTimes = prayerTimes.value,
            currentTime = LocalTime.now(),
            lang = currentLanguage.value
        )
        nextPrayerInfo.value = info
    }

    fun detectUserLocation(context: Context) {
        viewModelScope.launch {
            isDetectingLocation.value = true
            locationStatusMessage.value = null
            val detected = withContext(Dispatchers.IO) {
                PrayerTimesService.detectDeviceLocation(context)
            }
            if (detected != null) {
                userLocation.value = detected
                prefs.edit()
                    .putFloat("loc_lat", detected.latitude.toFloat())
                    .putFloat("loc_lng", detected.longitude.toFloat())
                    .putString("loc_city", detected.cityName)
                    .putString("loc_country", detected.countryName)
                    .putFloat("loc_tz", detected.timeZoneOffsetHours.toFloat())
                    .putBoolean("loc_auto", true)
                    .apply()

                // Check if matches an Afghan city for selectedCity backwards compatibility
                val matchingAfghanCity = PrayerTimesHelper.AFGHAN_CITIES.minByOrNull {
                    val dLat = it.lat - detected.latitude
                    val dLng = it.lng - detected.longitude
                    dLat * dLat + dLng * dLng
                }
                if (matchingAfghanCity != null) {
                    selectedCity.value = matchingAfghanCity
                }

                recalculatePrayerTimes()
                locationStatusMessage.value = "موقعیت شما با موفقیت شناسایی شد: ${detected.getDisplayName(currentLanguage.value)}"
            } else {
                locationStatusMessage.value = "امکان دریافت موقعیت از GPS وجود نداشت. لطفاً مطمئن شوید لوکیشن گوشی روشن است."
            }
            isDetectingLocation.value = false
        }
    }

    fun setUserLocation(loc: UserLocation) {
        userLocation.value = loc
        prefs.edit()
            .putFloat("loc_lat", loc.latitude.toFloat())
            .putFloat("loc_lng", loc.longitude.toFloat())
            .putString("loc_city", loc.cityName)
            .putString("loc_country", loc.countryName)
            .putFloat("loc_tz", loc.timeZoneOffsetHours.toFloat())
            .putBoolean("loc_auto", loc.isAutoDetected)
            .apply()
        recalculatePrayerTimes()
    }

    fun setSelectedCity(city: AfghanCity) {
        selectedCity.value = city
        setUserLocation(city.toUserLocation())
    }

    fun setCalculationMethod(method: CalculationMethod) {
        calculationMethod.value = method
        prefs.edit().putInt("calc_method_id", method.id).apply()
        recalculatePrayerTimes()
    }

    fun setJuristicMethod(juristic: JuristicMethod) {
        juristicMethod.value = juristic
        prefs.edit().putBoolean("juristic_hanafi", juristic == JuristicMethod.HANAFI).apply()
        recalculatePrayerTimes()
    }

    fun fetchOnlinePrayerTimes() {
        viewModelScope.launch {
            isOnlineSyncing.value = true
            locationStatusMessage.value = null
            val loc = userLocation.value
            val date = selectedDate.value.gregorianDate
            val result = PrayerTimesService.fetchPrayerTimesFromApi(
                latitude = loc.latitude,
                longitude = loc.longitude,
                date = date,
                methodId = calculationMethod.value.id
            )
            result.onSuccess { onlineTimes ->
                prayerTimes.value = onlineTimes
                updateNextPrayerTicker()
                locationStatusMessage.value = "اوقات شرعی با موفقیت از سرور آنلاین دریافت شد."
            }.onFailure {
                recalculatePrayerTimes()
                locationStatusMessage.value = "اتصال آنلاین برقرار نشد. اوقات شرعی با محاسبات دقیق محلی نمایش داده شد."
            }
            isOnlineSyncing.value = false
        }
    }

    fun clearLocationStatusMessage() {
        locationStatusMessage.value = null
    }

    fun updateTodayAndSelected() {
        val today = CalendarConverter.fromGregorian(LocalDate.now(), hijriOffset.value)
        todayTripleDate.value = today
        if (selectedDate.value.gregorianDate == LocalDate.now()) {
            selectedDate.value = today
        }
        syncViewWithSelectedDate(selectedDate.value)
        recalculatePrayerTimes()
    }

    fun setLanguage(lang: AppLanguage) {
        currentLanguage.value = lang
        updateNextPrayerTicker()
    }

    fun setPrimaryCalendar(type: CalendarType) {
        primaryCalendar.value = type
        syncViewWithSelectedDate(selectedDate.value)
    }

    fun setSolarNamingVariant(variant: SolarNamingVariant) {
        solarNamingVariant.value = variant
    }

    fun setDigitStyle(style: DigitStyle) {
        digitStyle.value = style
    }

    fun setHijriOffset(offset: Int) {
        hijriOffset.value = offset
        updateTodayAndSelected()
    }

    fun selectDate(tripleDate: TripleDate) {
        selectedDate.value = tripleDate
        recalculatePrayerTimes()
    }

    fun syncViewWithSelectedDate(date: TripleDate) {
        when (primaryCalendar.value) {
            CalendarType.SOLAR -> {
                viewYear.value = date.jalaliDate.year
                viewMonth.value = date.jalaliDate.month
            }
            CalendarType.LUNAR -> {
                viewYear.value = date.hijriDate.year
                viewMonth.value = date.hijriDate.month
            }
            CalendarType.GREGORIAN -> {
                viewYear.value = date.gregorianDate.year
                viewMonth.value = date.gregorianDate.monthValue
            }
        }
    }

    fun navigateMonth(delta: Int) {
        var m = viewMonth.value + delta
        var y = viewYear.value

        when (primaryCalendar.value) {
            CalendarType.SOLAR -> {
                while (m > 12) { m -= 12; y += 1 }
                while (m < 1) { m += 12; y -= 1 }
                viewYear.value = y
                viewMonth.value = m
            }
            CalendarType.LUNAR -> {
                while (m > 12) { m -= 12; y += 1 }
                while (m < 1) { m += 12; y -= 1 }
                viewYear.value = y
                viewMonth.value = m
            }
            CalendarType.GREGORIAN -> {
                while (m > 12) { m -= 12; y += 1 }
                while (m < 1) { m += 12; y -= 1 }
                viewYear.value = y
                viewMonth.value = m
            }
        }
    }

    fun jumpToToday() {
        val today = CalendarConverter.fromGregorian(LocalDate.now(), hijriOffset.value)
        selectedDate.value = today
        syncViewWithSelectedDate(today)
        recalculatePrayerTimes()
    }

    fun addNote(title: String, description: String, category: String, isHoliday: Boolean) {
        viewModelScope.launch {
            val iso = selectedDate.value.gregorianDate.toString()
            val event = EventEntity(
                title = title,
                description = description,
                gregorianDateIso = iso,
                category = category,
                isHoliday = isHoliday
            )
            eventDao.insertEvent(event)
        }
    }

    fun deleteNote(eventId: Int) {
        viewModelScope.launch {
            eventDao.deleteEventById(eventId)
        }
    }

    // Generator for month days array for the calendar grid
    fun generateMonthGridDays(): List<TripleDate?> {
        val daysList = mutableListOf<TripleDate?>()
        val offset = hijriOffset.value

        when (primaryCalendar.value) {
            CalendarType.SOLAR -> {
                val year = viewYear.value
                val month = viewMonth.value
                val jalaliFirst = JalaliDate(year, month, 1)
                val firstGreg = JalaliCalendarHelper.jalaliToGregorian(year, month, 1)
                val dayOfWeek = firstGreg.dayOfWeek

                // Saturday-based padding (0 = Saturday, 1 = Sunday ... 6 = Friday)
                val leadingPadding = when (dayOfWeek) {
                    java.time.DayOfWeek.SATURDAY -> 0
                    java.time.DayOfWeek.SUNDAY -> 1
                    java.time.DayOfWeek.MONDAY -> 2
                    java.time.DayOfWeek.TUESDAY -> 3
                    java.time.DayOfWeek.WEDNESDAY -> 4
                    java.time.DayOfWeek.THURSDAY -> 5
                    java.time.DayOfWeek.FRIDAY -> 6
                }

                repeat(leadingPadding) { daysList.add(null) }

                val maxDays = jalaliFirst.daysInMonth()
                for (d in 1..maxDays) {
                    daysList.add(CalendarConverter.fromJalali(year, month, d, offset))
                }
            }
            CalendarType.LUNAR -> {
                val year = viewYear.value
                val month = viewMonth.value
                val hijriFirst = HijriDate(year, month, 1)
                val firstGreg = HijriCalendarHelper.hijriToGregorian(year, month, 1, offset)
                val dayOfWeek = firstGreg.dayOfWeek

                val leadingPadding = when (dayOfWeek) {
                    java.time.DayOfWeek.SATURDAY -> 0
                    java.time.DayOfWeek.SUNDAY -> 1
                    java.time.DayOfWeek.MONDAY -> 2
                    java.time.DayOfWeek.TUESDAY -> 3
                    java.time.DayOfWeek.WEDNESDAY -> 4
                    java.time.DayOfWeek.THURSDAY -> 5
                    java.time.DayOfWeek.FRIDAY -> 6
                }

                repeat(leadingPadding) { daysList.add(null) }

                val maxDays = hijriFirst.daysInMonth()
                for (d in 1..maxDays) {
                    daysList.add(CalendarConverter.fromHijri(year, month, d, offset))
                }
            }
            CalendarType.GREGORIAN -> {
                val year = viewYear.value
                val month = viewMonth.value
                val firstGreg = LocalDate.of(year, month, 1)
                val dayOfWeek = firstGreg.dayOfWeek

                val leadingPadding = when (dayOfWeek) {
                    java.time.DayOfWeek.SATURDAY -> 0
                    java.time.DayOfWeek.SUNDAY -> 1
                    java.time.DayOfWeek.MONDAY -> 2
                    java.time.DayOfWeek.TUESDAY -> 3
                    java.time.DayOfWeek.WEDNESDAY -> 4
                    java.time.DayOfWeek.THURSDAY -> 5
                    java.time.DayOfWeek.FRIDAY -> 6
                }

                repeat(leadingPadding) { daysList.add(null) }

                val maxDays = firstGreg.lengthOfMonth()
                for (d in 1..maxDays) {
                    val gregDate = LocalDate.of(year, month, d)
                    daysList.add(CalendarConverter.fromGregorian(gregDate, offset))
                }
            }
        }
        return daysList
    }
}
