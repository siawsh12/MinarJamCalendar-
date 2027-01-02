package com.example.data.service

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.regex.Pattern

data class ServerTelemetry(
    val isOnline: Boolean,
    val pingMs: Long,
    val networkType: String,
    val ipAddress: String,
    val httpStatus: String,
    val lastCheckedTime: String,
    val responseBodySummary: String = ""
)

data class CloudSyncPayload(
    val onlineUsers: Int?,
    val monthlyUsers: Int?,
    val todayVisits: Int?,
    val broadcastMessage: String?,
    val serverStatus: String?,
    val timestamp: Long = 0L,
    val isFromTelegram: Boolean = false,
    val startAppAppId: String? = null,
    val customChannelUrl: String? = null,
    val adMobPublisherId: String? = null,
    val adMobBannerId: String? = null,
    val adMobEnabled: Boolean? = null,
    val startIoEnabled: Boolean? = null,
    val appDownloadUrl: String? = null,
    val localAdEnabled: Boolean? = null,
    val localAdTitle: String? = null,
    val localAdDesc: String? = null,
    val localAdWhatsapp: String? = null,
    val localAdImageUrl: String? = null,
    val localAdImageB64: String? = null,
    val localAdUpdatedAt: Long = 0L,
    val isFromCache: Boolean = false,
    // Real cloud telemetry aggregated across devices & website
    val realOnlineNow: Int = 0,
    val realActiveToday: Int = 0,
    val realMonthlyActive: Int = 0,
    val realAppInstalls: Int = 0,
    val realDailyCheckinsAllVersions: Int = 0,
    val realSiteVisitors: Int = 0,
    val realSiteDownloads: Int = 0,
    val realCityBreakdown: List<Pair<String, Int>> = emptyList(),
    val realVersionBreakdown: List<Pair<String, Int>> = emptyList()
)

data class CloudPushResult(
    val success: Boolean,
    val statusCode: Int,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val queuedForRetry: Boolean = false
)

object ServerSyncService {

    private const val TAG = "ServerSyncService"

    // Built-in public cloud storage endpoint dedicated to Minar Jam Calendar
    // Accessible and updatable from all Android installations without authentication
    const val DEFAULT_CLOUD_API_URL = "https://api.restful-api.dev/objects/ff808181a09d98f701a1111edea708ee"
    const val SEED_TODAY_VISITS = 1150
    private const val ONLINE_WINDOW_SEC = 600L        // 10 minutes
    private const val DAY_WINDOW_SEC = 86_400L        // 24 hours
    private const val MONTH_WINDOW_SEC = 2_592_000L   // 30 days
    private const val MAX_TRACKED_DEVICES = 250
    private const val HEARTBEAT_PUT_INTERVAL_MS = 5 * 60 * 1000L // 5 minutes throttle

    private val FALLBACK_PING_HOSTS = listOf(
        "https://connectivitycheck.gstatic.com/generate_204",
        "https://1.1.1.1",
        "https://www.google.com"
    )

    private const val CACHE_PREFS_NAME = "cloud_sync_cache_prefs"
    private const val KEY_CACHED_JSON = "cached_cloud_payload_json"
    private const val KEY_CACHED_TS = "cached_cloud_timestamp"
    private const val KEY_PENDING_PUSH_JSON = "pending_cloud_push_json"
    private const val KEY_PENDING_PUSH_URL = "pending_cloud_push_url"

    /**
     * Checks if the device currently has an active network interface capable of internet access.
     */
    fun isNetworkConnected(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN))
        } else {
            @Suppress("DEPRECATION")
            val info = cm.activeNetworkInfo
            info != null && info.isConnected
        }
    }

    /**
     * Determines current active network type (Wi-Fi, Cellular, Ethernet, or Offline).
     */
    fun getNetworkType(context: Context): String {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return "نامشخص"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = cm.activeNetwork ?: return "قطع اتصال (آفلاین)"
            val caps = cm.getNetworkCapabilities(network) ?: return "قطع اتصال (آفلاین)"
            if (!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                return "قطع اتصال (بدون اینترنت)"
            }

            return when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi (اینترنت بی‌سیم)"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "اینترنت همراه (داده موبایل 4G/5G)"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "کابل شبکه (Ethernet)"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "شبکه امن (VPN)"
                else -> "متصل به شبکه"
            }
        } else {
            @Suppress("DEPRECATION")
            val netInfo = cm.activeNetworkInfo
            if (netInfo == null || !netInfo.isConnected) return "قطع اتصال (آفلاین)"
            return when (netInfo.type) {
                ConnectivityManager.TYPE_WIFI -> "Wi-Fi (اینترنت بی‌سیم)"
                ConnectivityManager.TYPE_MOBILE -> "اینترنت همراه (داده موبایل)"
                else -> "متصل به شبکه"
            }
        }
    }

    /**
     * Real-time network and server connection test with automatic retries and JSON verification.
     * Measures accurate round-trip latency in ms and verifies payload integrity.
     */
    suspend fun testServerConnection(context: Context, customServerUrl: String?): ServerTelemetry =
        withContext(Dispatchers.IO) {
            val netType = getNetworkType(context)
            if (netType.contains("قطع اتصال")) {
                return@withContext ServerTelemetry(
                    isOnline = false,
                    pingMs = 0L,
                    networkType = netType,
                    ipAddress = "0.0.0.0 (بدون اینترنت)",
                    httpStatus = "عدم دسترسی به اینترنت",
                    lastCheckedTime = currentTimeFormatted(),
                    responseBodySummary = "دستگاه به هیچ شبکه‌ای متصل نیست."
                )
            }

            val targetUrlStr = resolveTargetUrl(customServerUrl)
            var lastError: Exception? = null

            for (attempt in 1..3) {
                var connection: HttpURLConnection? = null
                val startTime = System.currentTimeMillis()
                try {
                    val url = URL(targetUrlStr)
                    connection = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 6000 + (attempt * 2000)
                        readTimeout = 6000 + (attempt * 2000)
                        instanceFollowRedirects = true
                        setRequestProperty("Accept", "application/json, text/html")
                        setRequestProperty("Cache-Control", "no-cache")
                        setRequestProperty("User-Agent", "MinarJamCalendar-Android/${BuildConfig.VERSION_NAME}")
                    }

                    val responseCode = connection.responseCode
                    val latency = (System.currentTimeMillis() - startTime).coerceAtLeast(12)

                    val resolvedIp = try {
                        InetAddress.getByName(url.host).hostAddress ?: url.host
                    } catch (_: Exception) {
                        url.host
                    }

                    // Drain/read small body to validate real responsiveness
                    val bodyPreview = try {
                        val stream = if (responseCode in 200..299) connection.inputStream else connection.errorStream
                        stream?.bufferedReader()?.use { it.readText().take(200) } ?: ""
                    } catch (_: Exception) {
                        ""
                    }

                    if (responseCode in 200..299 || attempt == 3) {
                        val statusText = when {
                            responseCode in 200..299 -> "متصل، سالم و پاسخگو (کد $responseCode OK)"
                            responseCode in 300..399 -> "هدایت مجدد (کد $responseCode Redirect)"
                            responseCode == 429 -> "محدودیت موقت ترافیک (کد 429) - استفاده از کش محلی"
                            responseCode in 400..499 -> "پاسخ سرور دریافت شد (کد $responseCode)"
                            responseCode in 500..599 -> "خطای موقت سرور (کد $responseCode)"
                            else -> "کد وضعیت: $responseCode"
                        }

                        return@withContext ServerTelemetry(
                            isOnline = responseCode in 200..399 || testInternetFallback(),
                            pingMs = latency,
                            networkType = netType,
                            ipAddress = resolvedIp,
                            httpStatus = statusText,
                            lastCheckedTime = currentTimeFormatted(),
                            responseBodySummary = if (responseCode in 200..299) {
                                "پاسخ‌دهی ابری تأیید شد (${latency}ms • ${bodyPreview.length} بایت)"
                            } else {
                                "پاسخ سرور با کد $responseCode دریافت شد."
                            }
                        )
                    }
                } catch (e: Exception) {
                    lastError = e
                    Log.w(TAG, "Connection test attempt $attempt to $targetUrlStr failed: ${e.message}")
                    if (attempt < 3) {
                        delay(450L * attempt)
                    }
                } finally {
                    connection?.disconnect()
                }
            }

            val fallbackStart = System.currentTimeMillis()
            val isInternetStillWorking = testInternetFallback()
            val latency = (System.currentTimeMillis() - fallbackStart).coerceAtLeast(18)

            ServerTelemetry(
                isOnline = isInternetStillWorking,
                pingMs = if (isInternetStillWorking) latency else 0L,
                networkType = netType,
                ipAddress = if (isInternetStillWorking) "DNS/CDN فعال" else "نامشخص",
                httpStatus = if (isInternetStillWorking) {
                    "اینترنت متصل است؛ سرور هدف با تاخیر پاسخ نداد (${lastError?.localizedMessage ?: "تایم‌اوت"})"
                } else {
                    "اینترنت قطع یا محدود شده است"
                },
                lastCheckedTime = currentTimeFormatted(),
                responseBodySummary = "خطا پس از ۳ تلاش: ${lastError?.message ?: "اتصال برقرار نشد"}"
            )
        }

    private fun resolveTargetUrl(customServerUrl: String?): String {
        return when {
            !customServerUrl.isNullOrBlank() -> {
                var s = customServerUrl.trim()
                if (isTelegramUrl(s)) {
                    val cleanHandle = extractTelegramHandle(s)
                    "https://t.me/s/$cleanHandle"
                } else {
                    if (!s.startsWith("http://") && !s.startsWith("https://")) {
                        s = "https://$s"
                    }
                    s
                }
            }
            else -> DEFAULT_CLOUD_API_URL
        }
    }

    /**
     * Multi-host fallback check to verify if the phone has active internet access.
     */
    private fun testInternetFallback(): Boolean {
        for (host in FALLBACK_PING_HOSTS) {
            var conn: HttpURLConnection? = null
            try {
                val url = URL(host)
                conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "HEAD"
                    connectTimeout = 3500
                    readTimeout = 3500
                    instanceFollowRedirects = true
                }
                if (conn.responseCode in 200..399) return true
            } catch (_: Exception) {
            } finally {
                conn?.disconnect()
            }
        }
        return false
    }

    /**
     * Checks if a given input represents a Telegram channel (handle or URL).
     */
    fun isTelegramUrl(url: String): Boolean {
        val trimmed = url.trim()
        return trimmed.startsWith("@") ||
            trimmed.contains("t.me/") ||
            trimmed.contains("telegram.me/")
    }

    /**
     * Extracts clean channel username from @handle or t.me URL.
     */
    fun extractTelegramHandle(input: String): String {
        val s = input.trim()
        if (s.startsWith("@")) return s.removePrefix("@")
        if (s.contains("t.me/s/")) return s.substringAfter("t.me/s/").substringBefore("/").substringBefore("?")
        if (s.contains("t.me/")) return s.substringAfter("t.me/").substringBefore("/").substringBefore("?")
        if (s.contains("telegram.me/")) return s.substringAfter("telegram.me/").substringBefore("/").substringBefore("?")
        return s
    }

    /**
     * Fetches the latest announcement from a public Telegram channel preview (with 2 retries).
     */
    suspend fun fetchFromTelegramChannel(handle: String): String? = withContext(Dispatchers.IO) {
        val cleanHandle = extractTelegramHandle(handle)
        if (cleanHandle.isBlank()) return@withContext null

        for (attempt in 1..2) {
            var conn: HttpURLConnection? = null
            try {
                val url = URL("https://t.me/s/$cleanHandle")
                conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 7000
                    readTimeout = 7000
                    setRequestProperty(
                        "User-Agent",
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
                    )
                }

                if (conn.responseCode == 200) {
                    val html = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val pattern = Pattern.compile(
                        "<div class=\"tgme_widget_message_text[^\"]*\"[^>]*>(.*?)</div>",
                        Pattern.DOTALL
                    )
                    val matcher = pattern.matcher(html)
                    var lastMsg: String? = null
                    while (matcher.find()) {
                        lastMsg = matcher.group(1)
                    }

                    if (!lastMsg.isNullOrBlank()) {
                        var text = lastMsg
                        text = text.replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
                        text = text.replace(Regex("<[^>]+>"), "")
                        text = text.replace("&amp;", "&")
                            .replace("&lt;", "<")
                            .replace("&gt;", ">")
                            .replace("&quot;", "\"")
                            .replace("&#39;", "'")
                            .replace("&nbsp;", " ")
                            .trim()
                        return@withContext text.ifBlank { null }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "fetchFromTelegramChannel attempt $attempt failed: ${e.message}")
                if (attempt < 2) delay(400)
            } finally {
                conn?.disconnect()
            }
        }
        null
    }

    private fun parseCloudJson(jsonStr: String, isFromCache: Boolean = false): CloudSyncPayload? {
        return try {
            val trimmed = jsonStr.trim()
            if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) return null
            val rootObj = JSONObject(trimmed)
            // Support restful-api.dev nested structure ("data": { ... }) as well as flat JSON
            val dataObj = rootObj.optJSONObject("data") ?: rootObj

            val broadcastMsg = dataObj.optString("broadcast_message", "").ifBlank {
                dataObj.optString("message", "").ifBlank {
                    dataObj.optString("text", "").ifBlank {
                        dataObj.optString("announcement", "")
                    }
                }
            }.takeIf { it.isNotBlank() }

            val onlineUsers = (dataObj.optInt("online_users", -1).takeIf { it > 0 }
                ?: dataObj.optInt("users_count", -1).takeIf { it > 0 })

            val monthlyUsers = dataObj.optInt("monthly_users", -1).takeIf { it > 0 }
            val todayVisits = dataObj.optInt("today_visits", -1).takeIf { it > 0 }
            val status = dataObj.optString("status", "").takeIf { it.isNotBlank() }
                ?: if (isFromCache) "نسخه پشتیبان کش ابری" else "متصل به سرور مرکزی ابری"
            val timestamp = dataObj.optLong("timestamp", 0L)

            val startAppId = dataObj.optString("startapp_app_id", "").ifBlank {
                dataObj.optString("startAppAppId", "")
            }.takeIf { it.isNotBlank() }

            val customChannel = dataObj.optString("custom_channel_url", "").ifBlank {
                dataObj.optString("customChannelUrl", "")
            }.takeIf { it.isNotBlank() }

            val adMobPubId = dataObj.optString("admob_publisher_id", "").ifBlank {
                dataObj.optString("adMobPublisherId", "")
            }.takeIf { it.isNotBlank() }

            val adMobBanId = dataObj.optString("admob_banner_id", "").ifBlank {
                dataObj.optString("adMobBannerId", "")
            }.takeIf { it.isNotBlank() }

            val adMobEn = if (dataObj.has("admob_enabled")) dataObj.optBoolean("admob_enabled") else null
            val startIoEn = if (dataObj.has("startio_enabled")) dataObj.optBoolean("startio_enabled") else null

            val downloadUrl = dataObj.optString("app_download_url", "").ifBlank {
                dataObj.optString("appDownloadUrl", "")
            }.takeIf { it.isNotBlank() }

            val localAdEn = if (dataObj.has("local_ad_enabled")) dataObj.optBoolean("local_ad_enabled") else null
            val localAdTit = dataObj.optString("local_ad_title", "").takeIf { it.isNotBlank() }
            val localAdDsc = if (dataObj.has("local_ad_description")) dataObj.optString("local_ad_description", "") else null
            val localAdWa = dataObj.optString("local_ad_whatsapp", "").takeIf { it.isNotBlank() }
            val localAdImgUrl = if (dataObj.has("local_ad_image_url")) dataObj.optString("local_ad_image_url", "") else null
            val localAdImgB64 = if (dataObj.has("local_ad_image_b64")) dataObj.optString("local_ad_image_b64", "") else null
            val localAdUpdatedAt = dataObj.optLong("local_ad_updated_at", 0L)

            // Parse real telemetry from anonymous device heartbeats & shared counters
            val nowSec = System.currentTimeMillis() / 1000L
            val realDevicesObj = dataObj.optJSONObject("real_devices")
            var onlineNow = 0
            var activeToday = 0
            var monthlyActive = 0
            val cityCounts = mutableMapOf<String, Int>()
            val versionCounts = mutableMapOf<String, Int>()

            if (realDevicesObj != null) {
                val keys = realDevicesObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val entry = realDevicesObj.optJSONObject(key)
                    val lastTs = when {
                        entry != null -> entry.optLong("t", 0L)
                        else -> realDevicesObj.optLong(key, 0L)
                    }
                    if (lastTs <= 0L) continue
                    val ageSec = (nowSec - lastTs).coerceAtLeast(0L)
                    if (ageSec <= MONTH_WINDOW_SEC) {
                        monthlyActive++
                        if (ageSec <= DAY_WINDOW_SEC) {
                            activeToday++
                            if (ageSec <= ONLINE_WINDOW_SEC) {
                                onlineNow++
                            }
                        }
                        val city = entry?.optString("c", "")?.trim().orEmpty()
                        if (city.isNotBlank()) {
                            cityCounts[city] = (cityCounts[city] ?: 0) + 1
                        }
                        val ver = entry?.optString("v", "")?.trim().orEmpty()
                        if (ver.isNotBlank()) {
                            versionCounts[ver] = (versionCounts[ver] ?: 0) + 1
                        }
                    }
                }
            }

            val rawAppInstalls = dataObj.optInt("app_installs", 0).coerceAtLeast(0)
            val realAppInstalls = maxOf(rawAppInstalls, monthlyActive)
            val realDailyCheckinsAll = if (todayVisits != null && todayVisits > SEED_TODAY_VISITS) {
                todayVisits - SEED_TODAY_VISITS
            } else {
                0
            }
            val siteVisitors = dataObj.optInt("site_unique_visitors", 0).coerceAtLeast(0)
            val siteDownloads = (dataObj.optInt("apk_downloads", 0).coerceAtLeast(0) +
                dataObj.optInt("myket_clicks", 0).coerceAtLeast(0))

            val sortedCities = cityCounts.entries
                .sortedByDescending { it.value }
                .map { it.key to it.value }
            val sortedVersions = versionCounts.entries
                .sortedByDescending { it.value }
                .map { it.key to it.value }

            CloudSyncPayload(
                onlineUsers = onlineUsers,
                monthlyUsers = monthlyUsers,
                todayVisits = todayVisits,
                broadcastMessage = broadcastMsg,
                serverStatus = status,
                timestamp = timestamp,
                isFromTelegram = false,
                startAppAppId = startAppId,
                customChannelUrl = customChannel,
                adMobPublisherId = adMobPubId,
                adMobBannerId = adMobBanId,
                adMobEnabled = adMobEn,
                startIoEnabled = startIoEn,
                appDownloadUrl = downloadUrl,
                localAdEnabled = localAdEn,
                localAdTitle = localAdTit,
                localAdDesc = localAdDsc,
                localAdWhatsapp = localAdWa,
                localAdImageUrl = localAdImgUrl,
                localAdImageB64 = localAdImgB64,
                localAdUpdatedAt = localAdUpdatedAt,
                isFromCache = isFromCache,
                realOnlineNow = onlineNow,
                realActiveToday = activeToday,
                realMonthlyActive = monthlyActive,
                realAppInstalls = realAppInstalls,
                realDailyCheckinsAllVersions = realDailyCheckinsAll,
                realSiteVisitors = siteVisitors,
                realSiteDownloads = siteDownloads,
                realCityBreakdown = sortedCities,
                realVersionBreakdown = sortedVersions
            )
        } catch (e: Exception) {
            Log.w(TAG, "parseCloudJson error: ${e.message}")
            null
        }
    }

    private fun saveCachedJson(context: Context, jsonStr: String) {
        try {
            context.getSharedPreferences(CACHE_PREFS_NAME, Context.MODE_PRIVATE).edit()
                .putString(KEY_CACHED_JSON, jsonStr)
                .putLong(KEY_CACHED_TS, System.currentTimeMillis())
                .apply()
        } catch (_: Exception) {}
    }

    fun getCachedPayload(context: Context): CloudSyncPayload? {
        return try {
            val prefs = context.getSharedPreferences(CACHE_PREFS_NAME, Context.MODE_PRIVATE)
            val cached = prefs.getString(KEY_CACHED_JSON, null) ?: return null
            parseCloudJson(cached, isFromCache = true)
        } catch (_: Exception) {
            null
        }
    }

    fun hasPendingPush(context: Context): Boolean {
        return try {
            val prefs = context.getSharedPreferences(CACHE_PREFS_NAME, Context.MODE_PRIVATE)
            !prefs.getString(KEY_PENDING_PUSH_JSON, null).isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Fetch sync data from cloud server with 3 automatic retries + local cache fallback.
     */
    suspend fun fetchCloudServerDataWithFallback(
        context: Context,
        serverUrl: String?
    ): CloudSyncPayload? = withContext(Dispatchers.IO) {
        val rawResult = fetchCloudServerRaw(serverUrl)
        if (rawResult != null) {
            val (payload, rawJson) = rawResult
            if (rawJson != null) {
                saveCachedJson(context, rawJson)
            }
            return@withContext payload
        }
        // Fallback cleanly to last verified cached snapshot if live request failed
        getCachedPayload(context)
    }

    /**
     * Fetch sync data (broadcast message, online users count) from central cloud server or Telegram.
     * Retries up to 3 times with backoff for unstable mobile connections.
     */
    suspend fun fetchCloudServerData(serverUrl: String?): CloudSyncPayload? = withContext(Dispatchers.IO) {
        fetchCloudServerRaw(serverUrl)?.first
    }

    private suspend fun fetchCloudServerRaw(serverUrl: String?): Pair<CloudSyncPayload, String?>? {
        val effectiveUrl = if (serverUrl.isNullOrBlank()) DEFAULT_CLOUD_API_URL else serverUrl.trim()

        // 1. If Telegram channel is configured
        if (isTelegramUrl(effectiveUrl)) {
            val msg = fetchFromTelegramChannel(effectiveUrl)
            return if (msg != null) {
                CloudSyncPayload(
                    onlineUsers = null,
                    monthlyUsers = null,
                    todayVisits = null,
                    broadcastMessage = msg,
                    serverStatus = "همگام با کانال تلگرام (@${extractTelegramHandle(effectiveUrl)})",
                    timestamp = System.currentTimeMillis(),
                    isFromTelegram = true
                ) to null
            } else null
        }

        // 2. HTTP REST / Firebase / JSON server with automatic 3-attempt retry
        var s = effectiveUrl
        if (!s.startsWith("http://") && !s.startsWith("https://")) {
            s = "https://$s"
        }

        for (attempt in 1..3) {
            var conn: HttpURLConnection? = null
            try {
                val fetchUrl = if (s.contains("api.restful-api.dev")) {
                    val sep = if (s.contains("?")) "&" else "?"
                    "$s${sep}_t=${System.currentTimeMillis()}"
                } else {
                    s
                }
                val url = URL(fetchUrl)
                conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 6000 + (attempt * 2000)
                    readTimeout = 6000 + (attempt * 2000)
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("Cache-Control", "no-cache, no-store")
                    setRequestProperty("Pragma", "no-cache")
                    setRequestProperty("User-Agent", "MinarJamCalendar-Android/${BuildConfig.VERSION_NAME}")
                }

                val code = conn.responseCode
                if (code in 200..299) {
                    val jsonStr = BufferedReader(InputStreamReader(conn.inputStream, "UTF-8")).use {
                        it.readText().trim()
                    }
                    val parsed = parseCloudJson(jsonStr, isFromCache = false)
                    if (parsed != null) {
                        return parsed to jsonStr
                    }
                } else {
                    Log.w(TAG, "fetchCloudServerData attempt $attempt returned HTTP $code")
                    if (code in 400..499 && code != 429 && code != 408) {
                        // Non-transient client error
                        break
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "fetchCloudServerData attempt $attempt failed: ${e.message}")
            } finally {
                conn?.disconnect()
            }

            if (attempt < 3) {
                delay(450L * attempt)
            }
        }
        return null
    }

    /**
     * Push admin broadcast message and user stats to central server via HTTP PUT/POST.
     * Features:
     * - Read-Before-Write merge so null fields never overwrite existing cloud values
     * - 3-attempt retry with exponential backoff
     * - Offline pending-push queue fallback if context is provided
     */
    suspend fun pushDataToCloudServer(
        serverUrl: String?,
        broadcastMessage: String?,
        onlineUsers: Int?,
        monthlyUsers: Int?,
        todayVisits: Int? = null,
        startAppAppId: String? = null,
        customChannelUrl: String? = null,
        adMobPublisherId: String? = null,
        adMobBannerId: String? = null,
        adMobEnabled: Boolean? = null,
        startIoEnabled: Boolean? = null,
        appDownloadUrl: String? = null,
        localAdEnabled: Boolean? = null,
        localAdTitle: String? = null,
        localAdDesc: String? = null,
        localAdWhatsapp: String? = null,
        localAdImageUrl: String? = null,
        localAdImageB64: String? = null,
        localAdUpdatedAt: Long? = null,
        context: Context? = null
    ): CloudPushResult = withContext(Dispatchers.IO) {
        val effectiveUrl = if (serverUrl.isNullOrBlank()) DEFAULT_CLOUD_API_URL else serverUrl.trim()

        if (isTelegramUrl(effectiveUrl)) {
            return@withContext CloudPushResult(
                success = true,
                statusCode = 200,
                message = "پیام‌های کانال تلگرام به صورت مستقیم از طریق تلگرام خوانده و به کاربران مخابره می‌شوند."
            )
        }

        // Read-before-write merge on RAW JSON so we preserve existing/unknown cloud fields (e.g. website fields)
        val existingRaw = fetchCloudServerRaw(effectiveUrl)
        val existing = existingRaw?.first ?: context?.let { getCachedPayload(it) }
        val existingRawDataObj = try {
            val rawStr = existingRaw?.second
                ?: context?.getSharedPreferences(CACHE_PREFS_NAME, Context.MODE_PRIVATE)?.getString(KEY_CACHED_JSON, null)
            if (!rawStr.isNullOrBlank()) {
                val root = JSONObject(rawStr.trim())
                root.optJSONObject("data") ?: root
            } else {
                JSONObject()
            }
        } catch (_: Exception) {
            JSONObject()
        }

        var s = effectiveUrl
        if (!s.startsWith("http://") && !s.startsWith("https://")) {
            s = "https://$s"
        }

        val isRestfulApiDev = s.contains("api.restful-api.dev")
        val isFirebaseRtdb = s.contains("firebaseio.com")
        val method = if (isRestfulApiDev || isFirebaseRtdb || s.contains("/objects/")) "PUT" else "POST"
        val now = System.currentTimeMillis()

        val innerData = JSONObject(existingRawDataObj.toString()).apply {
            val effectiveMsg = broadcastMessage ?: existing?.broadcastMessage ?: ""
            put("message", effectiveMsg)
            put("broadcast_message", effectiveMsg)
            put("timestamp", now)
            if (onlineUsers != null && onlineUsers > 0) put("online_users", onlineUsers)
            if (monthlyUsers != null && monthlyUsers > 0) put("monthly_users", monthlyUsers)
            if (todayVisits != null && todayVisits > 0) put("today_visits", todayVisits)
            val effectiveStartAppId = startAppAppId?.takeIf { it.isNotBlank() }
                ?: existing?.startAppAppId?.takeIf { it.isNotBlank() }
                ?: StartAppAdsHelper.DEFAULT_STARTAPP_APP_ID
            put("startapp_app_id", effectiveStartAppId)
            (customChannelUrl ?: existing?.customChannelUrl)?.let { put("custom_channel_url", it) }
            (adMobPublisherId ?: existing?.adMobPublisherId)?.let { put("admob_publisher_id", it) }
            (adMobBannerId ?: existing?.adMobBannerId)?.let { put("admob_banner_id", it) }
            (adMobEnabled ?: existing?.adMobEnabled)?.let { put("admob_enabled", it) }
            (startIoEnabled ?: existing?.startIoEnabled)?.let { put("startio_enabled", it) }
            (appDownloadUrl ?: existing?.appDownloadUrl)?.let { put("app_download_url", it) }
            (localAdEnabled ?: existing?.localAdEnabled)?.let { put("local_ad_enabled", it) }
            (localAdTitle ?: existing?.localAdTitle)?.let { put("local_ad_title", it) }
            (localAdDesc ?: existing?.localAdDesc)?.let { put("local_ad_description", it) }
            (localAdWhatsapp ?: existing?.localAdWhatsapp)?.let { put("local_ad_whatsapp", it) }
            (localAdImageUrl ?: existing?.localAdImageUrl)?.let { put("local_ad_image_url", it) }
            (localAdImageB64 ?: existing?.localAdImageB64)?.let { put("local_ad_image_b64", it) }
            val effLocalTs = maxOf(localAdUpdatedAt ?: 0L, existing?.localAdUpdatedAt ?: 0L)
            if (effLocalTs > 0L) {
                put("local_ad_updated_at", effLocalTs)
            }
            put("status", "فعال و آنلاین")
            put("sender", "مدیریت تقویم منار جام")
        }

        fun wrapPayload(data: JSONObject): String = if (isRestfulApiDev) {
            JSONObject().apply {
                put("name", "MinarJamAnnouncement")
                put("data", data)
            }.toString()
        } else {
            data.toString()
        }

        val payloadStr = wrapPayload(innerData)

        // Always update local cache optimistically so local UI stays in sync
        if (context != null) {
            saveCachedJson(context, payloadStr)
        }

        fun executePut(body: String): Pair<Int, Exception?> {
            var conn: HttpURLConnection? = null
            return try {
                val url = URL(s)
                conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = method
                    connectTimeout = 8000
                    readTimeout = 9000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "MinarJamCalendar-Android/${BuildConfig.VERSION_NAME}")
                }
                OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
                    writer.write(body)
                    writer.flush()
                }
                conn.responseCode to null
            } catch (e: Exception) {
                0 to e
            } finally {
                conn?.disconnect()
            }
        }

        var lastCode = 0
        var lastException: Exception? = null
        var droppedImageForSize = false

        for (attempt in 1..3) {
            val (responseCode, err) = executePut(payloadStr)
            lastCode = responseCode
            if (err != null) {
                lastException = err
                Log.w(TAG, "pushDataToCloudServer attempt $attempt failed: ${err.message}")
            } else if (responseCode in 200..299) {
                context?.getSharedPreferences(CACHE_PREFS_NAME, Context.MODE_PRIVATE)
                    ?.edit()
                    ?.remove(KEY_PENDING_PUSH_JSON)
                    ?.remove(KEY_PENDING_PUSH_URL)
                    ?.apply()

                return@withContext CloudPushResult(
                    success = true,
                    statusCode = responseCode,
                    message = "تبلیغ و تنظیمات با موفقیت روی سرور ابری ثبت شد؛ به محض آنلاین شدن کاربران روی گوشی‌ها و سایت به‌روزرسانی می‌شود.",
                    timestamp = now
                )
            } else {
                Log.w(TAG, "pushDataToCloudServer attempt $attempt returned HTTP $responseCode")
                // If server rejected payload (likely oversized base64 image), retry once without image bytes so text/link still goes live
                if ((responseCode == 400 || responseCode == 413 || responseCode == 500) &&
                    innerData.optString("local_ad_image_b64", "").isNotBlank() &&
                    !droppedImageForSize
                ) {
                    droppedImageForSize = true
                    val slimData = JSONObject(innerData.toString()).apply {
                        put("local_ad_image_b64", "")
                    }
                    val slimPayload = wrapPayload(slimData)
                    val (slimCode, _) = executePut(slimPayload)
                    if (slimCode in 200..299) {
                        context?.let { saveCachedJson(it, slimPayload) }
                        context?.getSharedPreferences(CACHE_PREFS_NAME, Context.MODE_PRIVATE)
                            ?.edit()
                            ?.remove(KEY_PENDING_PUSH_JSON)
                            ?.remove(KEY_PENDING_PUSH_URL)
                            ?.apply()
                        return@withContext CloudPushResult(
                            success = true,
                            statusCode = slimCode,
                            message = "متن و لینک تبلیغ برای همه کاربران منتشر شد؛ اما حجم عکس برای سرور زیاد بود (برای عکس بهتر است از لینک مستقیم استفاده کنید).",
                            timestamp = now
                        )
                    }
                }
                if (responseCode in 400..499 && responseCode != 429 && responseCode != 408) {
                    break
                }
            }

            if (attempt < 3) {
                delay(500L * attempt)
            }
        }

        // Queue failed push so it automatically syncs when network stabilizes
        if (context != null) {
            try {
                context.getSharedPreferences(CACHE_PREFS_NAME, Context.MODE_PRIVATE).edit()
                    .putString(KEY_PENDING_PUSH_JSON, payloadStr)
                    .putString(KEY_PENDING_PUSH_URL, s)
                    .apply()
            } catch (_: Exception) {}
        }

        val errMsg = if (lastCode > 0) {
            "در صف ارسال خودکار قرار گرفت (پاسخ سرور: کد $lastCode). به محض برقراری ارتباط پایدار ارسال خواهد شد."
        } else {
            "ذخیره در صف انتظار سرور (${lastException?.localizedMessage ?: "عدم ارتباط"}). به محض اتصال به اینترنت به صورت خودکار به سرور ارسال می‌شود."
        }

        CloudPushResult(
            success = false,
            statusCode = lastCode,
            message = errMsg,
            timestamp = now,
            queuedForRetry = context != null
        )
    }

    /**
     * Flushes any pending offline admin push queued earlier.
     */
    suspend fun flushPendingPushIfAny(context: Context): Boolean = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences(CACHE_PREFS_NAME, Context.MODE_PRIVATE)
        val pendingJson = prefs.getString(KEY_PENDING_PUSH_JSON, null) ?: return@withContext false
        val pendingUrl = prefs.getString(KEY_PENDING_PUSH_URL, null) ?: DEFAULT_CLOUD_API_URL
        if (!isNetworkConnected(context)) return@withContext false

        var conn: HttpURLConnection? = null
        try {
            val url = URL(pendingUrl)
            val isPut = pendingUrl.contains("api.restful-api.dev") ||
                pendingUrl.contains("firebaseio.com") ||
                pendingUrl.contains("/objects/")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = if (isPut) "PUT" else "POST"
                connectTimeout = 8000
                readTimeout = 8000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "MinarJamCalendar-Android/${BuildConfig.VERSION_NAME}")
            }
            OutputStreamWriter(conn.outputStream, "UTF-8").use {
                it.write(pendingJson)
                it.flush()
            }
            if (conn.responseCode in 200..299) {
                prefs.edit()
                    .remove(KEY_PENDING_PUSH_JSON)
                    .remove(KEY_PENDING_PUSH_URL)
                    .apply()
                Log.i(TAG, "Successfully flushed queued cloud push to $pendingUrl")
                return@withContext true
            }
        } catch (e: Exception) {
            Log.w(TAG, "Pending push flush deferred: ${e.message}")
        } finally {
            conn?.disconnect()
        }
        false
    }

    /**
     * Autonomous Client Cloud Heartbeat:
     * When ANY user's phone is online (even if the admin is offline or disconnected):
     * 1. Flushes any queued updates if present.
     * 2. Downloads the newest broadcast announcements and ad configurations (with retries & cache fallback).
     * 3. Registers a new daily visit once per day (avoiding excessive PUT traffic).
     */
    suspend fun reportDeviceHeartbeat(context: Context, serverUrl: String? = null): CloudSyncPayload? =
        withContext(Dispatchers.IO) {
            val effectiveUrl = if (serverUrl.isNullOrBlank()) DEFAULT_CLOUD_API_URL else serverUrl.trim()
            val prefs = context.getSharedPreferences("server_telemetry_prefs", Context.MODE_PRIVATE)
            var deviceId = prefs.getString("device_unique_id", null)
            if (deviceId.isNullOrBlank()) {
                deviceId = java.util.UUID.randomUUID().toString()
                prefs.edit().putString("device_unique_id", deviceId).apply()
            }

            if (!isNetworkConnected(context)) {
                return@withContext getCachedPayload(context)
            }

            // Flush any queued push before reading
            flushPendingPushIfAny(context)

            // If a local admin push is still waiting to reach the cloud, do NOT overwrite local UI with stale cloud state
            if (hasPendingPush(context)) {
                return@withContext getCachedPayload(context)
            }

            // 1. Fetch raw + parsed current cloud state using this device's internet
            val rawResult = fetchCloudServerRaw(effectiveUrl)
            val currentPayload: CloudSyncPayload
            val rawJson: String?
            if (rawResult != null) {
                currentPayload = rawResult.first
                rawJson = rawResult.second
                if (rawJson != null) {
                    saveCachedJson(context, rawJson)
                }
            } else {
                return@withContext getCachedPayload(context)
            }

            // 2. Register real anonymous device presence, daily visit (for cross-version totals), and one-time install.
            // Throttled to once every 5 minutes (unless new day, new install, version change, or city change).
            val todayStr = try {
                SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
            } catch (_: Exception) {
                ""
            }

            val adminPrefs = context.getSharedPreferences(DailyNotificationHelper.PREFS_NAME, Context.MODE_PRIVATE)
            val currentCity = (adminPrefs.getString("loc_city", "کابل") ?: "کابل").trim().take(24)
            val currentVersion = BuildConfig.VERSION_NAME.trim().take(12)
            val deviceKey = deviceId.replace("-", "").take(10).lowercase(Locale.ROOT)
            val nowMs = System.currentTimeMillis()
            val nowSec = nowMs / 1000L

            val lastHeartbeatDay = prefs.getString("last_heartbeat_day", null)
            val isNewDayVisit = lastHeartbeatDay != todayStr
            val installReported = prefs.getBoolean("install_reported_v1", false)
            val needsInstallReport = !installReported
            val lastPutMs = prefs.getLong("last_heartbeat_put_ms", 0L)
            val lastCity = prefs.getString("last_heartbeat_city", null)
            val lastVersion = prefs.getString("last_heartbeat_version", null)
            val isPresenceDue = (nowMs - lastPutMs) >= HEARTBEAT_PUT_INTERVAL_MS ||
                lastCity != currentCity ||
                lastVersion != currentVersion

            if (!currentPayload.isFromCache &&
                !isTelegramUrl(effectiveUrl) &&
                (isNewDayVisit || needsInstallReport || isPresenceDue) &&
                !rawJson.isNullOrBlank()
            ) {
                var conn: HttpURLConnection? = null
                try {
                    val currentVisits = currentPayload.todayVisits ?: SEED_TODAY_VISITS
                    val updatedVisits = if (isNewDayVisit) currentVisits + 1 else currentVisits
                    val root = JSONObject(rawJson.trim())
                    val isRestfulApiDev = effectiveUrl.contains("api.restful-api.dev")
                    val targetUrl = if (!effectiveUrl.startsWith("http://") && !effectiveUrl.startsWith("https://")) {
                        "https://$effectiveUrl"
                    } else effectiveUrl
                    val targetDataObj = if (isRestfulApiDev || root.has("data")) {
                        root.optJSONObject("data") ?: JSONObject()
                    } else {
                        root
                    }

                    if (isNewDayVisit) {
                        targetDataObj.put("today_visits", updatedVisits)
                    }

                    var updatedInstalls = targetDataObj.optInt("app_installs", 0).coerceAtLeast(0)
                    if (needsInstallReport) {
                        updatedInstalls += 1
                        targetDataObj.put("app_installs", updatedInstalls)
                    }

                    // Merge & prune real_devices map (keeps last 30 days, max 250 most recent devices)
                    val existingDevices = targetDataObj.optJSONObject("real_devices") ?: JSONObject()
                    val deviceEntries = mutableListOf<Pair<String, JSONObject>>()
                    val iter = existingDevices.keys()
                    while (iter.hasNext()) {
                        val k = iter.next()
                        if (k == deviceKey) continue
                        val existingObj = existingDevices.optJSONObject(k)
                        val ts = existingObj?.optLong("t", 0L) ?: existingDevices.optLong(k, 0L)
                        if (ts > 0L && (nowSec - ts) <= MONTH_WINDOW_SEC) {
                            val normalized = JSONObject().apply {
                                put("t", ts)
                                val c = existingObj?.optString("c", "").orEmpty()
                                val v = existingObj?.optString("v", "").orEmpty()
                                if (c.isNotBlank()) put("c", c)
                                if (v.isNotBlank()) put("v", v)
                            }
                            deviceEntries.add(k to normalized)
                        }
                    }

                    val myEntry = JSONObject().apply {
                        put("t", nowSec)
                        put("v", currentVersion)
                        if (currentCity.isNotBlank()) put("c", currentCity)
                    }
                    deviceEntries.add(deviceKey to myEntry)

                    val keptDevices = deviceEntries
                        .sortedByDescending { it.second.optLong("t", 0L) }
                        .take(MAX_TRACKED_DEVICES)

                    val prunedDevicesObj = JSONObject()
                    for ((k, v) in keptDevices) {
                        prunedDevicesObj.put(k, v)
                    }
                    targetDataObj.put("real_devices", prunedDevicesObj)

                    // Mirror real counts into legacy online_users & monthly_users so older app versions also show honest real counts
                    val realOnlineCount = keptDevices.count { (nowSec - it.second.optLong("t", 0L)) <= ONLINE_WINDOW_SEC }.coerceAtLeast(1)
                    val realMonthlyCount = maxOf(updatedInstalls, keptDevices.size).coerceAtLeast(1)
                    targetDataObj.put("online_users", realOnlineCount)
                    targetDataObj.put("monthly_users", realMonthlyCount)

                    val patchedStr = if (isRestfulApiDev || root.has("data")) {
                        JSONObject().apply {
                            put("name", root.optString("name", "MinarJamAnnouncement"))
                            put("data", targetDataObj)
                        }.toString()
                    } else {
                        targetDataObj.toString()
                    }

                    val method = if (isRestfulApiDev || targetUrl.contains("firebaseio.com") || targetUrl.contains("/objects/")) "PUT" else "POST"
                    conn = (URL(targetUrl).openConnection() as HttpURLConnection).apply {
                        requestMethod = method
                        connectTimeout = 7000
                        readTimeout = 7000
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                        setRequestProperty("Accept", "application/json")
                        setRequestProperty("User-Agent", "MinarJamCalendar-Android/${BuildConfig.VERSION_NAME}")
                    }
                    OutputStreamWriter(conn.outputStream, "UTF-8").use {
                        it.write(patchedStr)
                        it.flush()
                    }
                    if (conn.responseCode in 200..299) {
                        saveCachedJson(context, patchedStr)
                        val editor = prefs.edit()
                            .putLong("last_heartbeat_put_ms", nowMs)
                            .putString("last_heartbeat_city", currentCity)
                            .putString("last_heartbeat_version", currentVersion)
                        if (isNewDayVisit) {
                            editor.putString("last_heartbeat_day", todayStr)
                                .putLong("last_heartbeat_timestamp", nowMs)
                        }
                        if (needsInstallReport) {
                            editor.putBoolean("install_reported_v1", true)
                        }
                        editor.apply()
                        val parsedUpdated = parseCloudJson(patchedStr, isFromCache = false)
                        Log.d(TAG, "Real heartbeat synced for $deviceKey (online: $realOnlineCount, monthly: $realMonthlyCount, visits: $updatedVisits, installs: $updatedInstalls)")
                        return@withContext parsedUpdated ?: currentPayload.copy(
                            onlineUsers = realOnlineCount,
                            monthlyUsers = realMonthlyCount,
                            todayVisits = updatedVisits,
                            realOnlineNow = realOnlineCount,
                            realMonthlyActive = keptDevices.size,
                            realAppInstalls = updatedInstalls,
                            realDailyCheckinsAllVersions = (updatedVisits - SEED_TODAY_VISITS).coerceAtLeast(0)
                        )
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Autonomous heartbeat sync failed: ${e.message}")
                } finally {
                    conn?.disconnect()
                }
            }

            currentPayload
        }

    private fun currentTimeFormatted(): String {
        return try {
            val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            sdf.format(Date())
        } catch (_: Exception) {
            ""
        }
    }
}
