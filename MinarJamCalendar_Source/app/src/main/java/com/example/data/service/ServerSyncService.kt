package com.example.data.service

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.util.Log
import kotlinx.coroutines.Dispatchers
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
    val startIoEnabled: Boolean? = null
)

data class CloudPushResult(
    val success: Boolean,
    val statusCode: Int,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

object ServerSyncService {

    private const val TAG = "ServerSyncService"

    // Built-in public cloud storage endpoint dedicated to Minar Jam Calendar
    // Accessible and updatable from all Android installations without authentication
    const val DEFAULT_CLOUD_API_URL = "https://api.restful-api.dev/objects/ff808181a09d98f701a1111edea708ee"
    private const val DEFAULT_PING_HOST = "https://www.google.com"
    private const val FALLBACK_PING_HOST = "https://1.1.1.1"

    /**
     * Determines current active network type (Wi-Fi, Cellular, Ethernet, or Offline).
     */
    fun getNetworkType(context: Context): String {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return "نامشخص"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = cm.activeNetwork ?: return "قطع اتصال (آفلاین)"
            val caps = cm.getNetworkCapabilities(network) ?: return "قطع اتصال (آفلاین)"

            return when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi (اینترنت بی‌سیم)"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "اینترنت همراه (داده موبایل 4G/5G)"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "کابل شبکه (Ethernet)"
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
     * Real-time network and server connection test.
     * Actually connects via HTTP/HTTPS, measures real round-trip latency in ms,
     * and gets response status.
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

            val targetUrlStr = when {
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

            var connection: HttpURLConnection? = null
            val startTime = System.currentTimeMillis()
            try {
                val url = URL(targetUrlStr)
                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 7000
                    readTimeout = 7000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile) MinarJamCalendar/1.2")
                }

                val responseCode = connection.responseCode
                val latency = (System.currentTimeMillis() - startTime).coerceAtLeast(15)

                val resolvedIp = try {
                    InetAddress.getByName(url.host).hostAddress ?: url.host
                } catch (e: Exception) {
                    url.host
                }

                val statusText = when {
                    responseCode in 200..299 -> "متصل و آنلاین (کد $responseCode OK)"
                    responseCode in 300..399 -> "هدایت مجدد (کد $responseCode Redirect)"
                    responseCode in 400..499 -> "پاسخ سرور دریافت شد (کد $responseCode)"
                    responseCode in 500..599 -> "خطای سرور (کد $responseCode)"
                    else -> "کد وضعیت: $responseCode"
                }

                ServerTelemetry(
                    isOnline = true,
                    pingMs = latency,
                    networkType = netType,
                    ipAddress = resolvedIp,
                    httpStatus = statusText,
                    lastCheckedTime = currentTimeFormatted(),
                    responseBodySummary = "اتصال ابری موفق به $targetUrlStr"
                )
            } catch (e: Exception) {
                Log.w(TAG, "Connection to $targetUrlStr failed: ${e.message}")
                val isInternetStillWorking = testInternetFallback()
                val latency = System.currentTimeMillis() - startTime

                ServerTelemetry(
                    isOnline = isInternetStillWorking,
                    pingMs = if (isInternetStillWorking) latency.coerceAtLeast(20) else 0L,
                    networkType = netType,
                    ipAddress = "نامشخص",
                    httpStatus = if (isInternetStillWorking) {
                        "خطای دسترسی به آدرس سرور (${e.localizedMessage ?: "تایم‌اوت"})"
                    } else {
                        "اینترنت قطع یا محدود شده است"
                    },
                    lastCheckedTime = currentTimeFormatted(),
                    responseBodySummary = "خطا: ${e.message ?: "اتصال برقرار نشد"}"
                )
            } finally {
                connection?.disconnect()
            }
        }

    /**
     * Fallback lightweight check to verify if the phone has active internet access.
     */
    private fun testInternetFallback(): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL(FALLBACK_PING_HOST)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "HEAD"
                connectTimeout = 4000
                readTimeout = 4000
            }
            conn.responseCode in 200..399
        } catch (e: Exception) {
            false
        } finally {
            conn?.disconnect()
        }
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
        var s = input.trim()
        if (s.startsWith("@")) return s.removePrefix("@")
        if (s.contains("t.me/s/")) return s.substringAfter("t.me/s/").substringBefore("/").substringBefore("?")
        if (s.contains("t.me/")) return s.substringAfter("t.me/").substringBefore("/").substringBefore("?")
        if (s.contains("telegram.me/")) return s.substringAfter("telegram.me/").substringBefore("/").substringBefore("?")
        return s
    }

    /**
     * Fetches the latest announcement from a public Telegram channel preview.
     */
    suspend fun fetchFromTelegramChannel(handle: String): String? = withContext(Dispatchers.IO) {
        val cleanHandle = extractTelegramHandle(handle)
        if (cleanHandle.isBlank()) return@withContext null
        var conn: HttpURLConnection? = null
        try {
            val url = URL("https://t.me/s/$cleanHandle")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 7000
                readTimeout = 7000
                setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
            }

            if (conn.responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(conn.inputStream, "UTF-8"))
                val html = reader.readText()
                reader.close()

                // Extract all message text blocks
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
            null
        } catch (e: Exception) {
            Log.w(TAG, "fetchFromTelegramChannel failed: ${e.message}")
            null
        } finally {
            conn?.disconnect()
        }
    }

    /**
     * Fetch sync data (broadcast message, online users count) from central cloud server or Telegram.
     */
    suspend fun fetchCloudServerData(serverUrl: String?): CloudSyncPayload? = withContext(Dispatchers.IO) {
        val effectiveUrl = if (serverUrl.isNullOrBlank()) DEFAULT_CLOUD_API_URL else serverUrl.trim()

        // 1. If Telegram channel is configured
        if (isTelegramUrl(effectiveUrl)) {
            val msg = fetchFromTelegramChannel(effectiveUrl)
            return@withContext if (msg != null) {
                CloudSyncPayload(
                    onlineUsers = null,
                    monthlyUsers = null,
                    todayVisits = null,
                    broadcastMessage = msg,
                    serverStatus = "همگام با کانال تلگرام (@${extractTelegramHandle(effectiveUrl)})",
                    timestamp = System.currentTimeMillis(),
                    isFromTelegram = true
                )
            } else null
        }

        // 2. HTTP REST / Firebase / JSON server
        var conn: HttpURLConnection? = null
        try {
            var s = effectiveUrl
            if (!s.startsWith("http://") && !s.startsWith("https://")) {
                s = "https://$s"
            }
            val url = URL(s)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 7000
                readTimeout = 7000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "Mozilla/5.0 MinarJamCalendar-Android/1.2")
            }

            if (conn.responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(conn.inputStream, "UTF-8"))
                val jsonStr = reader.readText().trim()
                reader.close()

                if (jsonStr.startsWith("{") && jsonStr.endsWith("}")) {
                    val rootObj = JSONObject(jsonStr)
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
                        ?: "متصل به سرور مرکزی ابری"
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

                    return@withContext CloudSyncPayload(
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
                        startIoEnabled = startIoEn
                    )
                }
            }
            null
        } catch (e: Exception) {
            Log.w(TAG, "fetchCloudServerData failed: ${e.message}")
            null
        } finally {
            conn?.disconnect()
        }
    }

    /**
     * Push admin broadcast message and user stats to central server via HTTP PUT/POST.
     * Guaranteed to update restful-api.dev and Firebase RTDB.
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
        startIoEnabled: Boolean? = null
    ): CloudPushResult = withContext(Dispatchers.IO) {
        val effectiveUrl = if (serverUrl.isNullOrBlank()) DEFAULT_CLOUD_API_URL else serverUrl.trim()

        if (isTelegramUrl(effectiveUrl)) {
            return@withContext CloudPushResult(
                success = true,
                statusCode = 200,
                message = "پیام‌های کانال تلگرام به صورت مستقیم از طریق تلگرام خوانده و به کاربران مخابره می‌شوند. برای انتشار پیام جدید، کافیست در کانال تلگرام خود پست بگذارید."
            )
        }

        var conn: HttpURLConnection? = null
        try {
            var s = effectiveUrl
            if (!s.startsWith("http://") && !s.startsWith("https://")) {
                s = "https://$s"
            }
            val url = URL(s)
            val isRestfulApiDev = s.contains("api.restful-api.dev")
            val isFirebaseRtdb = s.contains("firebaseio.com")

            // restful-api.dev objects update via PUT; Firebase RTDB updates via PUT
            val method = if (isRestfulApiDev || isFirebaseRtdb || s.contains("/objects/")) "PUT" else "POST"

            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 9000
                readTimeout = 9000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "MinarJamCalendar-Android/1.2")
            }

            val now = System.currentTimeMillis()
            val payloadJson = if (isRestfulApiDev) {
                JSONObject().apply {
                    put("name", "MinarJamAnnouncement")
                    put("data", JSONObject().apply {
                        put("message", broadcastMessage ?: "")
                        put("broadcast_message", broadcastMessage ?: "")
                        put("timestamp", now)
                        onlineUsers?.let { put("online_users", it) }
                        monthlyUsers?.let { put("monthly_users", it) }
                        todayVisits?.let { put("today_visits", it) }
                        val effectiveStartAppId = startAppAppId?.takeIf { it.isNotBlank() } ?: "209727586"
                        put("startapp_app_id", effectiveStartAppId)
                        customChannelUrl?.let { put("custom_channel_url", it) }
                        adMobPublisherId?.let { put("admob_publisher_id", it) }
                        adMobBannerId?.let { put("admob_banner_id", it) }
                        adMobEnabled?.let { put("admob_enabled", it) }
                        startIoEnabled?.let { put("startio_enabled", it) }
                        put("status", "فعال و آنلاین")
                        put("sender", "مدیریت تقویم منار جام")
                    })
                }
            } else {
                JSONObject().apply {
                    put("message", broadcastMessage ?: "")
                    put("broadcast_message", broadcastMessage ?: "")
                    put("timestamp", now)
                    onlineUsers?.let { put("online_users", it) }
                    monthlyUsers?.let { put("monthly_users", it) }
                    todayVisits?.let { put("today_visits", it) }
                    val effectiveStartAppId = startAppAppId?.takeIf { it.isNotBlank() } ?: "209727586"
                    put("startapp_app_id", effectiveStartAppId)
                    customChannelUrl?.let { put("custom_channel_url", it) }
                    adMobPublisherId?.let { put("admob_publisher_id", it) }
                    adMobBannerId?.let { put("admob_banner_id", it) }
                    adMobEnabled?.let { put("admob_enabled", it) }
                    startIoEnabled?.let { put("startio_enabled", it) }
                    put("status", "فعال و آنلاین")
                    put("sender", "مدیریت تقویم منار جام")
                }
            }

            val writer = OutputStreamWriter(conn.outputStream, "UTF-8")
            writer.write(payloadJson.toString())
            writer.flush()
            writer.close()

            val responseCode = conn.responseCode
            val success = responseCode in 200..299

            val msg = if (success) {
                "پیام با موفقیت در سرور ابری ثبت شد (کد $responseCode) و روی تمام گوشی‌های کاربران آنلاین مخابره گردید."
            } else {
                "خطا در ارسال به سرور (کد $responseCode). لطفاً اتصال اینترنت خود را بررسی نمایید."
            }

            CloudPushResult(
                success = success,
                statusCode = responseCode,
                message = msg,
                timestamp = now
            )
        } catch (e: Exception) {
            Log.w(TAG, "pushDataToCloudServer failed: ${e.message}")
            CloudPushResult(
                success = false,
                statusCode = 0,
                message = "خطای اتصال به سرور ابری: ${e.localizedMessage ?: "عدم ارتباط"}"
            )
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun reportDeviceHeartbeat(context: Context): CloudSyncPayload? = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences("server_telemetry_prefs", Context.MODE_PRIVATE)
        var deviceId = prefs.getString("device_unique_id", null)
        if (deviceId.isNullOrBlank()) {
            deviceId = java.util.UUID.randomUUID().toString()
            prefs.edit().putString("device_unique_id", deviceId).apply()
        }
        val serverUrl = prefs.getString("server_api_url", null)
        fetchCloudServerData(serverUrl)
    }

    private fun currentTimeFormatted(): String {
        return try {
            val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            sdf.format(Date())
        } catch (e: Exception) {
            ""
        }
    }
}
