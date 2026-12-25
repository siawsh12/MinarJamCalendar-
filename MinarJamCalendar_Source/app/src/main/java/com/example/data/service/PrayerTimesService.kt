package com.example.data.service

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.util.Log
import com.example.data.calendar.AfghanCity
import com.example.data.calendar.AppLanguage
import com.example.data.calendar.PrayerTimes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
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
        return if (countryName.isNotBlank() && countryName != cityName) {
            "$cityName، $countryName"
        } else {
            cityName
        }
    }
}

enum class CalculationMethod(
    val id: Int,
    val titleFa: String,
    val fajrAngle: Double,
    val ishaAngle: Double
) {
    KARACHI(1, "دانشگاه علوم اسلامی کراچی (افغانستان/پاکستان)", 18.0, 18.0),
    MWL(3, "رابطه جهان اسلام (MWL)", 18.0, 17.0),
    TEHRAN(7, "موسسه ژئوفیزیک دانشگاه تهران", 17.7, 14.0),
    EGYPT(5, "سازمان عمومی مساحت مصر", 19.5, 17.5),
    MAKKAH(4, "دانشگاه ام‌القری مکه مکرمه", 18.5, 19.0) // 90 min after Maghrib
}

enum class JuristicMethod(val titleFa: String, val shadowFactor: Double) {
    HANAFI("فقه حنفی (عصر استاندارد افغانستان)", 2.0),
    STANDARD("فقه شافعی / جعفری / عام", 1.0)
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
            val dateStr = String.format("%02d-%02d-%04d", date.dayOfMonth, date.monthValue, date.year)
            val urlString = "https://api.aladhan.com/v1/timings/$dateStr?latitude=$latitude&longitude=$longitude&method=$methodId"
            val url = URL(urlString)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 4000
                readTimeout = 4000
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

        val formatted = when (lang) {
            AppLanguage.PERSIAN, AppLanguage.PASHTO -> String.format("%02d:%02d:%02d", hours, minutes, seconds)
            AppLanguage.ARABIC -> String.format("%02d:%02d:%02d", hours, minutes, seconds)
            AppLanguage.ENGLISH -> String.format("%02d:%02d:%02d", hours, minutes, seconds)
        }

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
     * Detects user's actual location using Android LocationManager & Geocoder.
     */
    @SuppressLint("MissingPermission")
    fun detectDeviceLocation(context: Context): UserLocation? {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null

        var bestLocation: Location? = null

        try {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                bestLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            }
        } catch (e: SecurityException) {
            Log.w(TAG, "GPS permission not granted: ${e.message}")
        }

        if (bestLocation == null) {
            try {
                if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    bestLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                }
            } catch (e: SecurityException) {
                Log.w(TAG, "Network location permission not granted: ${e.message}")
            }
        }

        if (bestLocation == null) {
            try {
                if (locationManager.isProviderEnabled(LocationManager.PASSIVE_PROVIDER)) {
                    bestLocation = locationManager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                }
            } catch (e: SecurityException) {
                Log.w(TAG, "Passive location permission not granted: ${e.message}")
            }
        }

        val location = bestLocation ?: return null

        // Calculate local timezone offset
        val defaultTz = TimeZone.getDefault()
        val offsetHours = defaultTz.getOffset(System.currentTimeMillis()) / 3600000.0

        var cityName = ""
        var countryName = ""

        try {
            if (Geocoder.isPresent()) {
                val geocoder = Geocoder(context, Locale.getDefault())
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                if (!addresses.isNullOrEmpty()) {
                    val addr = addresses[0]
                    cityName = addr.locality
                        ?: addr.subAdminArea
                        ?: addr.adminArea
                        ?: ""
                    countryName = addr.countryName ?: ""
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Reverse geocoding failed: ${e.message}")
        }

        if (cityName.isBlank()) {
            cityName = String.format(Locale.US, "%.2f°, %.2f°", location.latitude, location.longitude)
        }

        return UserLocation(
            latitude = location.latitude,
            longitude = location.longitude,
            cityName = cityName,
            countryName = countryName,
            timeZoneOffsetHours = offsetHours,
            isAutoDetected = true
        )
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
