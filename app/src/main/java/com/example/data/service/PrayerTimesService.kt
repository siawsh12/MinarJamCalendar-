package com.example.data.service

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.data.calendar.AfghanCity
import com.example.data.calendar.AppLanguage
import com.example.data.calendar.PrayerTimes
import com.example.data.calendar.PrayerTimesHelper
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

data class UserLocation(
    val latitude: Double,
    val longitude: Double,
    val cityName: String,
    val countryName: String = "",
    val timeZoneOffsetHours: Double = 4.5,
    val isAutoDetected: Boolean = false
) {
    fun getDisplayName(lang: AppLanguage): String {
        val separator = if (lang == AppLanguage.ENGLISH) ", " else "، "
        return if (countryName.isNotBlank() && !countryName.equals(cityName, ignoreCase = true)) {
            "$cityName$separator$countryName"
        } else {
            cityName
        }
    }
}

data class LocationDetectResult(
    val location: UserLocation? = null,
    val usedIpFallback: Boolean = false,
    val permissionDenied: Boolean = false,
    val providersDisabled: Boolean = false
)

enum class CalculationMethod(
    val id: Int,
    val titleFa: String,
    val titlePs: String,
    val titleAr: String,
    val titleEn: String,
    val fajrAngle: Double,
    val ishaAngle: Double
) {
    KARACHI(
        1,
        "دانشگاه علوم اسلامی کراچی (افغانستان/پاکستان)",
        "د کراچۍ اسلامي پوهنتون (افغانستان/پاکستان)",
        "جامعة العلوم الإسلامية بكراتشي",
        "Karachi (Afghanistan / Pakistan)",
        18.0,
        18.0
    ),
    MWL(
        3,
        "رابطه جهان اسلام (MWL)",
        "د اسلامي نړۍ تړون (MWL)",
        "رابطة العالم الإسلامي (MWL)",
        "Muslim World League (MWL)",
        18.0,
        17.0
    ),
    TEHRAN(
        7,
        "موسسه ژئوفیزیک دانشگاه تهران",
        "د تهران پوهنتون جیوفیزیک انسټیټیوټ",
        "معهد الجيوفيزياء بجامعة طهران",
        "Tehran Geophysics",
        17.7,
        14.0
    ),
    EGYPT(
        5,
        "سازمان عمومی مساحت مصر",
        "د مصر د سروې عمومي اداره",
        "الهيئة المصرية العامة للمساحة",
        "Egyptian General Authority",
        19.5,
        17.5
    ),
    MAKKAH(
        4,
        "دانشگاه ام‌القری مکه مکرمه",
        "د مکې مکرمې ام‌القری پوهنتون",
        "جامعة أم القرى بمكة المكرمة",
        "Umm Al-Qura (Makkah)",
        18.5,
        19.0
    );

    fun getTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.PERSIAN -> titleFa
        AppLanguage.PASHTO -> titlePs
        AppLanguage.ARABIC -> titleAr
        AppLanguage.ENGLISH -> titleEn
    }
}

enum class JuristicMethod(
    val titleFa: String,
    val titlePs: String,
    val titleAr: String,
    val titleEn: String,
    val shadowFactor: Double
) {
    HANAFI(
        "فقه حنفی (عصر استاندارد افغانستان)",
        "حنفي فقهه (د افغانستان معیاري عصر)",
        "المذهب الحنفي (العصر)",
        "Hanafi (Standard Afghanistan)",
        2.0
    ),
    STANDARD(
        "فقه شافعی / جعفری / عام",
        "شافعي / جعفري / عامه فقهه",
        "الشافعي / المالكي / الحنبلي",
        "Shafi'i / Maliki / Hanbali",
        1.0
    );

    fun getTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.PERSIAN -> titleFa
        AppLanguage.PASHTO -> titlePs
        AppLanguage.ARABIC -> titleAr
        AppLanguage.ENGLISH -> titleEn
    }
}

data class NextPrayerInfo(
    val currentPrayerName: String,
    val nextPrayerName: String,
    val nextPrayerTime: String,
    val remainingSeconds: Long,
    val remainingFormatted: String,
    val progress: Float
)

object PrayerTimesService {

    private const val TAG = "PrayerTimesService"
    private const val MAX_CACHED_FIX_AGE_MS = 15 * 60 * 1000L

    /**
     * Local calculation logic using astronomical solar equations.
     * Works 100% offline anywhere on Earth.
     */
    fun calculateLocalPrayerTimes(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        timeZoneOffsetHours: Double,
        method: CalculationMethod = CalculationMethod.KARACHI,
        juristic: JuristicMethod = JuristicMethod.HANAFI
    ): PrayerTimes {
        val dayOfYear = date.dayOfYear

        // Fractional year in radians
        val gamma = 2.0 * Math.PI / 365.25 * (dayOfYear - 1)

        // Equation of Time in minutes
        val eqTime = 229.18 * (0.000075 + 0.001868 * cos(gamma) - 0.032077 * sin(gamma)
                - 0.014615 * cos(2 * gamma) - 0.040849 * sin(2 * gamma))

        // Solar Declination in radians
        val decl = 0.006918 - 0.399912 * cos(gamma) + 0.070257 * sin(gamma) -
                0.006758 * cos(2 * gamma) + 0.000907 * sin(2 * gamma) -
                0.002697 * cos(3 * gamma) + 0.00148 * sin(3 * gamma)

        // Solar Noon in hours (Dhuhr)
        val solarNoonHours = 12.0 + timeZoneOffsetHours - (longitude / 15.0) - (eqTime / 60.0)

        // Helper to compute hour angle for a given solar altitude angle alpha
        fun hourAngle(alphaDegrees: Double): Double {
            val alphaRad = Math.toRadians(alphaDegrees)
            val latRad = Math.toRadians(latitude)
            val cosH = (sin(alphaRad) - sin(latRad) * sin(decl)) / (cos(latRad) * cos(decl))
            val clamped = cosH.coerceIn(-1.0, 1.0)
            return Math.toDegrees(acos(clamped)) / 15.0 // Convert to hours
        }

        // Fajr: Sun angle below horizon based on calculation method
        val hFajr = hourAngle(-method.fajrAngle)
        val fajrHours = solarNoonHours - hFajr

        // Sunrise: Sun 0.833 degrees below horizon (atmospheric refraction)
        val hSunrise = hourAngle(-0.833)
        val sunriseHours = solarNoonHours - hSunrise
        val sunsetHours = solarNoonHours + hSunrise

        // Asr calculation (Hanafi = shadow factor 2, Standard = shadow factor 1)
        val latRad = Math.toRadians(latitude)
        val tanLatDecl = abs(latRad - decl)
        val asrAngleRad = atan(1.0 / (juristic.shadowFactor + tan(tanLatDecl)))
        val asrAlphaDeg = Math.toDegrees(asrAngleRad)
        val hAsr = hourAngle(asrAlphaDeg)
        val asrHours = solarNoonHours + hAsr

        // Maghrib: Sunset + 3 minutes safety margin
        val maghribHours = sunsetHours + (3.0 / 60.0)

        // Isha: Sun angle below horizon
        val ishaHours = if (method == CalculationMethod.MAKKAH) {
            // Makkah: 90 minutes after Maghrib
            maghribHours + 1.5
        } else {
            val hIsha = hourAngle(-method.ishaAngle)
            solarNoonHours + hIsha
        }

        return PrayerTimes(
            fajr = formatTime(fajrHours),
            sunrise = formatTime(sunriseHours),
            dhuhr = formatTime(solarNoonHours),
            asr = formatTime(asrHours),
            maghrib = formatTime(maghribHours),
            isha = formatTime(ishaHours)
        )
    }

    /**
     * Public API integration (Aladhan public API).
     * Returns Result<PrayerTimes>. If offline or error, caller seamlessly falls back to local calculator.
     */
    suspend fun fetchPrayerTimesFromApi(
        latitude: Double,
        longitude: Double,
        date: LocalDate,
        methodId: Int = 1
    ): Result<PrayerTimes> = withContext(Dispatchers.IO) {
        try {
            val dateStr = String.format(Locale.US, "%02d-%02d-%04d", date.dayOfMonth, date.monthValue, date.year)
            val urlString = "https://api.aladhan.com/v1/timings/$dateStr?latitude=$latitude&longitude=$longitude&method=$methodId"
            val url = URL(urlString)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 4500
                readTimeout = 4500
                setRequestProperty("Accept", "application/json")
            }

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = reader.use { it.readText() }
                connection.disconnect()

                val json = JSONObject(response)
                val data = json.getJSONObject("data")
                val timings = data.getJSONObject("timings")

                fun cleanTime(timeWithTz: String): String {
                    // API returns "04:32 (EEST)" -> clean to "04:32"
                    return timeWithTz.split(" ")[0].trim()
                }

                val prayerTimes = PrayerTimes(
                    fajr = cleanTime(timings.getString("Fajr")),
                    sunrise = cleanTime(timings.getString("Sunrise")),
                    dhuhr = cleanTime(timings.getString("Dhuhr")),
                    asr = cleanTime(timings.getString("Asr")),
                    maghrib = cleanTime(timings.getString("Maghrib")),
                    isha = cleanTime(timings.getString("Isha"))
                )
                Result.success(prayerTimes)
            } else {
                connection.disconnect()
                Result.failure(Exception("HTTP error code: ${connection.responseCode}"))
            }
        } catch (e: Exception) {
            Log.w(TAG, "API prayer fetch failed: ${e.message}, falling back to local calculation.")
            Result.failure(e)
        }
    }

    /**
     * Compute countdown to the next prayer, current prayer period, and progress percentage.
     */
    fun getNextPrayerInfo(
        prayerTimes: PrayerTimes,
        currentTime: LocalTime = LocalTime.now(),
        lang: AppLanguage = AppLanguage.PERSIAN
    ): NextPrayerInfo {
        fun parseTime(t: String): LocalTime {
            return try {
                val parts = t.trim().split(":")
                LocalTime.of(parts[0].toInt(), parts[1].toInt())
            } catch (e: Exception) {
                LocalTime.NOON
            }
        }

        val fajrTime = parseTime(prayerTimes.fajr)
        val sunriseTime = parseTime(prayerTimes.sunrise)
        val dhuhrTime = parseTime(prayerTimes.dhuhr)
        val asrTime = parseTime(prayerTimes.asr)
        val maghribTime = parseTime(prayerTimes.maghrib)
        val ishaTime = parseTime(prayerTimes.isha)

        val prayerSchedule = listOf(
            Triple(fajrTime, getPrayerName("fajr", lang), prayerTimes.fajr),
            Triple(sunriseTime, getPrayerName("sunrise", lang), prayerTimes.sunrise),
            Triple(dhuhrTime, getPrayerName("dhuhr", lang), prayerTimes.dhuhr),
            Triple(asrTime, getPrayerName("asr", lang), prayerTimes.asr),
            Triple(maghribTime, getPrayerName("maghrib", lang), prayerTimes.maghrib),
            Triple(ishaTime, getPrayerName("isha", lang), prayerTimes.isha)
        )

        var currentPrayer = prayerSchedule.last()
        var nextPrayer = prayerSchedule.first()

        for (i in prayerSchedule.indices) {
            val (time, _, _) = prayerSchedule[i]
            if (currentTime.isBefore(time)) {
                nextPrayer = prayerSchedule[i]
                currentPrayer = if (i > 0) prayerSchedule[i - 1] else prayerSchedule.last()
                break
            }
        }

        val currentSeconds = currentTime.toSecondOfDay().toLong()
        val nextSeconds = nextPrayer.first.toSecondOfDay().toLong()

        val remainingSec = if (nextSeconds >= currentSeconds) {
            nextSeconds - currentSeconds
        } else {
            // Next prayer is tomorrow morning (Fajr)
            (86400L - currentSeconds) + nextSeconds
        }

        val hours = remainingSec / 3600
        val minutes = (remainingSec % 3600) / 60
        val seconds = remainingSec % 60

        val formatted = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)

        // Calculate progress between current and next prayer
        val curTimeSec = currentPrayer.first.toSecondOfDay().toLong()
        val totalInterval = if (nextSeconds >= curTimeSec) {
            (nextSeconds - curTimeSec).coerceAtLeast(1)
        } else {
            (86400L - curTimeSec + nextSeconds).coerceAtLeast(1)
        }
        val elapsed = (totalInterval - remainingSec).coerceIn(0, totalInterval)
        val progress = (elapsed.toFloat() / totalInterval.toFloat()).coerceIn(0f, 1f)

        return NextPrayerInfo(
            currentPrayerName = currentPrayer.second,
            nextPrayerName = nextPrayer.second,
            nextPrayerTime = nextPrayer.third,
            remainingSeconds = remainingSec,
            remainingFormatted = formatted,
            progress = progress
        )
    }

    private fun getPrayerName(key: String, lang: AppLanguage): String = when (key) {
        "fajr" -> when (lang) {
            AppLanguage.PERSIAN -> "اذان صبح"
            AppLanguage.PASHTO -> "د سهار اذان"
            AppLanguage.ARABIC -> "صلاة الفجر"
            AppLanguage.ENGLISH -> "Fajr"
        }
        "sunrise" -> when (lang) {
            AppLanguage.PERSIAN -> "طلوع آفتاب"
            AppLanguage.PASHTO -> "د لمر ختو وخت"
            AppLanguage.ARABIC -> "الشروق"
            AppLanguage.ENGLISH -> "Sunrise"
        }
        "dhuhr" -> when (lang) {
            AppLanguage.PERSIAN -> "اذان ظهر"
            AppLanguage.PASHTO -> "د غرمې اذان"
            AppLanguage.ARABIC -> "صلاة الظهر"
            AppLanguage.ENGLISH -> "Dhuhr"
        }
        "asr" -> when (lang) {
            AppLanguage.PERSIAN -> "اذان عصر"
            AppLanguage.PASHTO -> "د مازیګر اذان"
            AppLanguage.ARABIC -> "صلاة العصر"
            AppLanguage.ENGLISH -> "Asr"
        }
        "maghrib" -> when (lang) {
            AppLanguage.PERSIAN -> "اذان مغرب"
            AppLanguage.PASHTO -> "د ماښام اذان"
            AppLanguage.ARABIC -> "صلاة المغرب"
            AppLanguage.ENGLISH -> "Maghrib"
        }
        "isha" -> when (lang) {
            AppLanguage.PERSIAN -> "اذان عشاء"
            AppLanguage.PASHTO -> "د خفتن اذان"
            AppLanguage.ARABIC -> "صلاة العشاء"
            AppLanguage.ENGLISH -> "Isha"
        }
        else -> ""
    }

    /**
     * Robust multi-stage location detector:
     * 1. Checks fresh cached fix across Fused/Network/GPS/Passive providers.
     * 2. Actively requests a fresh GPS/Network/Fused fix (getCurrentLocation / requestLocationUpdates) with timeout.
     * 3. Falls back to stale cached fix if present.
     * 4. Falls back to IP-based geolocation over HTTPS when GPS is off/unavailable indoors.
     */
    @SuppressLint("MissingPermission")
    suspend fun detectDeviceLocation(
        context: Context,
        lang: AppLanguage = AppLanguage.PERSIAN
    ): LocationDetectResult {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasAnyPermission = hasFine || hasCoarse

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val activeProviders = buildList {
            if (locationManager != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    runCatching {
                        if (locationManager.isProviderEnabled(LocationManager.FUSED_PROVIDER)) {
                            add(LocationManager.FUSED_PROVIDER)
                        }
                    }
                }
                runCatching {
                    if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                        add(LocationManager.NETWORK_PROVIDER)
                    }
                }
                runCatching {
                    if (hasFine && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                        add(LocationManager.GPS_PROVIDER)
                    }
                }
            }
        }

        val allKnownProviders = buildList {
            addAll(activeProviders)
            if (locationManager != null) {
                runCatching {
                    if (locationManager.isProviderEnabled(LocationManager.PASSIVE_PROVIDER)) {
                        add(LocationManager.PASSIVE_PROVIDER)
                    }
                }
                // Include all providers registered on device for getLastKnownLocation check
                runCatching {
                    locationManager.getProviders(false)?.forEach { p ->
                        if (p !in this) add(p)
                    }
                }
            }
        }

        var freshLocation: Location? = null
        var staleLocation: Location? = null
        val nowMs = System.currentTimeMillis()

        if (hasAnyPermission && locationManager != null) {
            for (provider in allKnownProviders) {
                try {
                    val candidate = locationManager.getLastKnownLocation(provider)
                    if (candidate != null && isValidCoord(candidate.latitude, candidate.longitude)) {
                        val ageMs = nowMs - candidate.time
                        if (ageMs in 0..MAX_CACHED_FIX_AGE_MS) {
                            if (freshLocation == null || candidate.time > freshLocation.time) {
                                freshLocation = candidate
                            }
                        } else {
                            if (staleLocation == null || candidate.time > staleLocation.time) {
                                staleLocation = candidate
                            }
                        }
                    }
                } catch (e: SecurityException) {
                    Log.w(TAG, "LastKnownLocation permission error ($provider): ${e.message}")
                } catch (_: Exception) {}
            }

            if (freshLocation == null && activeProviders.isNotEmpty()) {
                freshLocation = requestLiveFix(context, locationManager, activeProviders)
            }
        }

        val hardwareLoc = freshLocation ?: staleLocation
        if (hardwareLoc != null) {
            val userLoc = buildUserLocation(
                context = context,
                latitude = hardwareLoc.latitude,
                longitude = hardwareLoc.longitude,
                lang = lang,
                presetCity = null,
                presetCountry = null,
                presetTzHours = null
            )
            return LocationDetectResult(location = userLoc, usedIpFallback = false)
        }

        // Hardware GPS/Network returned nothing (e.g. indoor, disabled, or permission denied) -> try IP geolocation if online
        val ipUserLoc = fetchLocationViaIp(context, lang)
        if (ipUserLoc != null) {
            return LocationDetectResult(
                location = ipUserLoc,
                usedIpFallback = true,
                permissionDenied = !hasAnyPermission,
                providersDisabled = activeProviders.isEmpty()
            )
        }

        return LocationDetectResult(
            location = null,
            permissionDenied = !hasAnyPermission,
            providersDisabled = activeProviders.isEmpty()
        )
    }

    private fun isValidCoord(lat: Double, lng: Double): Boolean {
        return !(lat == 0.0 && lng == 0.0) && lat in -90.0..90.0 && lng in -180.0..180.0
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestLiveFix(
        context: Context,
        locationManager: LocationManager,
        providers: List<String>
    ): Location? = withTimeoutOrNull(7500L) {
        withContext(Dispatchers.Main.immediate) {
            val deferred = CompletableDeferred<Location?>()
            val signals = mutableListOf<CancellationSignal>()
            val listeners = mutableListOf<LocationListener>()

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    for (provider in providers) {
                        val signal = CancellationSignal()
                        signals.add(signal)
                        try {
                            locationManager.getCurrentLocation(
                                provider,
                                signal,
                                context.mainExecutor
                            ) { loc ->
                                if (loc != null && isValidCoord(loc.latitude, loc.longitude) && !deferred.isCompleted) {
                                    deferred.complete(loc)
                                }
                            }
                        } catch (e: Exception) {
                            Log.w(TAG, "getCurrentLocation failed for $provider: ${e.message}")
                        }
                    }
                } else {
                    for (provider in providers) {
                        val listener = object : LocationListener {
                            override fun onLocationChanged(location: Location) {
                                if (isValidCoord(location.latitude, location.longitude) && !deferred.isCompleted) {
                                    deferred.complete(location)
                                }
                            }
                            @Deprecated("Deprecated in Android API")
                            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                            override fun onProviderEnabled(provider: String) {}
                            override fun onProviderDisabled(provider: String) {}
                        }
                        listeners.add(listener)
                        try {
                            locationManager.requestLocationUpdates(
                                provider,
                                0L,
                                0f,
                                listener,
                                Looper.getMainLooper()
                            )
                        } catch (e: Exception) {
                            Log.w(TAG, "requestLocationUpdates failed for $provider: ${e.message}")
                        }
                    }
                }

                deferred.await()
            } finally {
                signals.forEach { runCatching { it.cancel() } }
                listeners.forEach { runCatching { locationManager.removeUpdates(it) } }
            }
        }
    }

    private suspend fun fetchLocationViaIp(
        context: Context,
        lang: AppLanguage
    ): UserLocation? = withContext(Dispatchers.IO) {
        // Endpoint 1: ipwho.is (no API key, returns lat, lon, city, country, timezone.offset)
        try {
            val conn = (URL("https://ipwho.is/").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 4500
                readTimeout = 4500
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()
                val json = JSONObject(body)
                if (json.optBoolean("success", false)) {
                    val lat = json.optDouble("latitude", Double.NaN)
                    val lng = json.optDouble("longitude", Double.NaN)
                    if (!lat.isNaN() && !lng.isNaN() && isValidCoord(lat, lng)) {
                        val city = json.optString("city", "").trim()
                        val country = json.optString("country", "").trim()
                        val tzSec = json.optJSONObject("timezone")?.optInt("offset", Int.MIN_VALUE)
                        val tzHours = if (tzSec != null && tzSec != Int.MIN_VALUE) tzSec / 3600.0 else null
                        return@withContext buildUserLocation(
                            context = context,
                            latitude = lat,
                            longitude = lng,
                            lang = lang,
                            presetCity = city.takeIf { it.isNotBlank() },
                            presetCountry = country.takeIf { it.isNotBlank() },
                            presetTzHours = tzHours
                        )
                    }
                }
            } else {
                conn.disconnect()
            }
        } catch (e: Exception) {
            Log.w(TAG, "ipwho.is lookup failed: ${e.message}")
        }

        // Endpoint 2: ipapi.co fallback
        try {
            val conn = (URL("https://ipapi.co/json/").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 4500
                readTimeout = 4500
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "MinarJamCalendar/1.3")
            }
            if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()
                val json = JSONObject(body)
                val lat = json.optDouble("latitude", Double.NaN)
                val lng = json.optDouble("longitude", Double.NaN)
                if (!lat.isNaN() && !lng.isNaN() && isValidCoord(lat, lng)) {
                    val city = json.optString("city", "").trim()
                    val country = json.optString("country_name", "").trim()
                    val utcOffsetStr = json.optString("utc_offset", "").trim() // e.g. +0430
                    val tzHours = parseUtcOffsetHours(utcOffsetStr)
                    return@withContext buildUserLocation(
                        context = context,
                        latitude = lat,
                        longitude = lng,
                        lang = lang,
                        presetCity = city.takeIf { it.isNotBlank() },
                        presetCountry = country.takeIf { it.isNotBlank() },
                        presetTzHours = tzHours
                    )
                }
            } else {
                conn.disconnect()
            }
        } catch (e: Exception) {
            Log.w(TAG, "ipapi.co lookup failed: ${e.message}")
        }

        null
    }

    private fun parseUtcOffsetHours(raw: String): Double? {
        if (raw.length < 5) return null
        return try {
            val sign = if (raw.startsWith("-")) -1.0 else 1.0
            val digits = raw.removePrefix("+").removePrefix("-")
            val hh = digits.substring(0, 2).toInt()
            val mm = digits.substring(2, 4).toInt()
            sign * (hh + mm / 60.0)
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun buildUserLocation(
        context: Context,
        latitude: Double,
        longitude: Double,
        lang: AppLanguage,
        presetCity: String?,
        presetCountry: String?,
        presetTzHours: Double?
    ): UserLocation = withContext(Dispatchers.IO) {
        val defaultTz = TimeZone.getDefault()
        val offsetHours = presetTzHours ?: (defaultTz.getOffset(System.currentTimeMillis()) / 3600000.0)

        var cityName = presetCity ?: ""
        var countryName = presetCountry ?: ""

        // Reverse geocode when city name isn't resolved yet (or to get localized city name from Geocoder)
        if (cityName.isBlank() || lang != AppLanguage.ENGLISH) {
            val geocoded = reverseGeocode(context, latitude, longitude, lang)
            if (!geocoded.first.isNullOrBlank()) {
                cityName = geocoded.first!!
            }
            if (!geocoded.second.isNullOrBlank()) {
                countryName = geocoded.second!!
            }
        }

        // If Geocoder is absent/offline, check if coordinate is near one of the built-in Afghan cities (< 90km)
        if (cityName.isBlank()) {
            val nearestAfghan = PrayerTimesHelper.AFGHAN_CITIES.minByOrNull { city ->
                val result = FloatArray(1)
                Location.distanceBetween(latitude, longitude, city.lat, city.lng, result)
                result[0]
            }
            if (nearestAfghan != null) {
                val dist = FloatArray(1)
                Location.distanceBetween(latitude, longitude, nearestAfghan.lat, nearestAfghan.lng, dist)
                if (dist[0] < 90_000f) {
                    cityName = nearestAfghan.getName(lang)
                    if (countryName.isBlank()) {
                        countryName = when (lang) {
                            AppLanguage.PERSIAN, AppLanguage.PASHTO -> "افغانستان"
                            AppLanguage.ARABIC -> "أفغانستان"
                            AppLanguage.ENGLISH -> "Afghanistan"
                        }
                    }
                }
            }
        }

        if (cityName.isBlank()) {
            cityName = String.format(Locale.US, "%.2f°, %.2f°", latitude, longitude)
        }

        UserLocation(
            latitude = latitude,
            longitude = longitude,
            cityName = cityName,
            countryName = countryName,
            timeZoneOffsetHours = offsetHours,
            isAutoDetected = true
        )
    }

    private suspend fun reverseGeocode(
        context: Context,
        latitude: Double,
        longitude: Double,
        lang: AppLanguage
    ): Pair<String?, String?> {
        if (!Geocoder.isPresent()) return null to null
        val locale = when (lang) {
            AppLanguage.PERSIAN -> Locale("fa")
            AppLanguage.PASHTO -> Locale("ps")
            AppLanguage.ARABIC -> Locale("ar")
            AppLanguage.ENGLISH -> Locale.ENGLISH
        }
        return try {
            val geocoder = Geocoder(context, locale)
            val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                withTimeoutOrNull(2500L) {
                    val result = CompletableDeferred<List<android.location.Address>?>()
                    geocoder.getFromLocation(latitude, longitude, 1) { list ->
                        result.complete(list)
                    }
                    result.await()
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(latitude, longitude, 1)
            }
            val addr = addresses?.firstOrNull()
            val city = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea
            val country = addr?.countryName
            city to country
        } catch (e: Exception) {
            Log.w(TAG, "Reverse geocoding failed: ${e.message}")
            null to null
        }
    }

    private fun formatTime(decimalHours: Double): String {
        var hours = decimalHours.toInt()
        var minutes = Math.round((decimalHours - hours) * 60).toInt()
        if (minutes >= 60) {
            minutes -= 60
            hours += 1
        }
        hours = (hours % 24 + 24) % 24
        return String.format(Locale.US, "%02d:%02d", hours, minutes)
    }
}
