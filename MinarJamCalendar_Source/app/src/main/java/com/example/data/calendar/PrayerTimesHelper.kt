package com.example.data.calendar

import java.time.LocalDate

data class AfghanCity(
    val nameFa: String,
    val namePs: String,
    val nameAr: String,
    val nameEn: String,
    val lat: Double,
    val lng: Double
) {
    fun getName(lang: AppLanguage): String = when (lang) {
        AppLanguage.PERSIAN -> nameFa
        AppLanguage.PASHTO -> namePs
        AppLanguage.ARABIC -> nameAr
        AppLanguage.ENGLISH -> nameEn
    }

    fun toUserLocation(): com.example.data.service.UserLocation = com.example.data.service.UserLocation(
        latitude = lat,
        longitude = lng,
        cityName = nameFa,
        countryName = "افغانستان",
        timeZoneOffsetHours = 4.5,
        isAutoDetected = false
    )
}

data class PrayerTimes(
    val fajr: String,      // اذان صبح
    val sunrise: String,   // طلوع آفتاب
    val dhuhr: String,     // اذان ظهر
    val asr: String,       // اذان عصر (حنفی)
    val maghrib: String,   // اذان مغرب
    val isha: String       // اذان عشاء
)

object PrayerTimesHelper {

    val AFGHAN_CITIES = listOf(
        AfghanCity("کابل", "کابل", "كابل", "Kabul", 34.5553, 69.2075),
        AfghanCity("فیروزکوه (غور)", "فیروزکوه (غور)", "فيروزكوه (غور)", "Firoz Koh (Ghor)", 34.5244, 65.2514),
        AfghanCity("هرات", "هرات", "هرات", "Herat", 34.3529, 62.2040),
        AfghanCity("مزار شریف", "مزار شریف", "مزار شريف", "Mazar-i-Sharif", 36.7069, 67.1108),
        AfghanCity("قندهار", "کندهار", "قندهار", "Kandahar", 31.6288, 65.7372),
        AfghanCity("جلال‌آباد", "جلال آباد", "جلال آباد", "Jalalabad", 34.4261, 70.4515),
        AfghanCity("کندز", "کندز", "قندوز", "Kunduz", 36.7286, 68.8681),
        AfghanCity("غزنی", "غزني", "غزنة", "Ghazni", 33.5450, 68.4174),
        AfghanCity("بامیان", "بامیان", "باميان", "Bamyan", 34.8100, 67.8200),
        AfghanCity("فراه", "فراه", "فراه", "Farah", 32.3747, 62.1164),
        AfghanCity("شبرغان", "شبرغان", "شبرغان", "Sheberghan", 36.6676, 65.7529),
        AfghanCity("پل خمری", "پل خمري", "بل خمري", "Pol-e Khomri", 35.9450, 68.7083),
        AfghanCity("میمنه", "ميمنه", "ميمنة", "Maymana", 35.9214, 64.7836),
        AfghanCity("چاریکار", "چاریکار", "تشاريكار", "Charikar", 35.0136, 69.1714),
        AfghanCity("لشکرگاه", "لښکرګاه", "لشكر كاه", "Lashkargah", 31.5938, 64.3716),
        AfghanCity("فیض‌آباد", "فيض اباد", "فيض آباد", "Faizabad", 37.1166, 70.5800),
        AfghanCity("زرنج", "زرنج", "زرنج", "Zaranj", 30.9590, 61.8604),
        AfghanCity("خوست", "خوست", "خوست", "Khost", 33.3338, 69.9169),
        AfghanCity("گردیز", "ګردېز", "غرديز", "Gardez", 33.5978, 69.2259),
        AfghanCity("سرپل", "سرپل", "سر بل", "Sar-e Pol", 36.2154, 65.9325),
        AfghanCity("تالقان", "تالقان", "طالقان", "Taloqan", 36.7360, 69.5345),
        AfghanCity("قلعه نو", "قلعه نو", "قلعة نو", "Qala-e Naw", 34.9874, 63.1289),
        AfghanCity("نیلی", "نيلي", "نيلي", "Nili", 33.7218, 66.1302),
        AfghanCity("اسعدآباد", "اسعد اباد", "أسعد آباد", "Asadabad", 34.8731, 71.1470)
    )

    private const val AFGHANISTAN_TIMEZONE = 4.5 // UTC+4.5

    fun calculatePrayerTimes(city: AfghanCity, date: LocalDate): PrayerTimes {
        val dayOfYear = date.dayOfYear
        val lat = city.lat
        val lng = city.lng

        // Fractional year in radians
        val gamma = 2.0 * Math.PI / 365.25 * (dayOfYear - 1)

        // Equation of Time in minutes
        val eqTime = 229.18 * (0.000075 + 0.001868 * Math.cos(gamma) - 0.032077 * Math.sin(gamma)
                - 0.014615 * Math.cos(2 * gamma) - 0.040849 * Math.sin(2 * gamma))

        // Solar Declination in radians
        val decl = 0.006918 - 0.399912 * Math.cos(gamma) + 0.070257 * Math.sin(gamma) -
                0.006758 * Math.cos(2 * gamma) + 0.000907 * Math.sin(2 * gamma) -
                0.002697 * Math.cos(3 * gamma) + 0.00148 * Math.sin(3 * gamma)

        // Solar Noon in hours (Dhuhr)
        val solarNoonHours = 12.0 + AFGHANISTAN_TIMEZONE - (lng / 15.0) - (eqTime / 60.0)

        // Helper to compute hour angle for a given solar altitude angle alpha
        fun hourAngle(alphaDegrees: Double): Double {
            val alphaRad = Math.toRadians(alphaDegrees)
            val latRad = Math.toRadians(lat)
            val cosH = (Math.sin(alphaRad) - Math.sin(latRad) * Math.sin(decl)) / (Math.cos(latRad) * Math.cos(decl))
            val clamped = cosH.coerceIn(-1.0, 1.0)
            return Math.toDegrees(Math.acos(clamped)) / 15.0 // Convert to hours
        }

        // Fajr: Sun 18 degrees below horizon
        val hFajr = hourAngle(-18.0)
        val fajrHours = solarNoonHours - hFajr

        // Sunrise: Sun 0.833 degrees below horizon
        val hSunrise = hourAngle(-0.833)
        val sunriseHours = solarNoonHours - hSunrise
        val sunsetHours = solarNoonHours + hSunrise

        // Asr (Hanafi - shadow factor = 2 + shadow at noon)
        val latRad = Math.toRadians(lat)
        val tanLatDecl = Math.abs(latRad - decl)
        val asrAngleRad = Math.atan(1.0 / (2.0 + Math.tan(tanLatDecl)))
        val asrAlphaDeg = Math.toDegrees(asrAngleRad)
        val hAsr = hourAngle(asrAlphaDeg)
        val asrHours = solarNoonHours + hAsr

        // Maghrib: Sunset + 3 mins
        val maghribHours = sunsetHours + (3.0 / 60.0)

        // Isha: Sun 18 degrees below horizon
        val hIsha = hourAngle(-18.0)
        val ishaHours = solarNoonHours + hIsha

        return PrayerTimes(
            fajr = formatTime(fajrHours),
            sunrise = formatTime(sunriseHours),
            dhuhr = formatTime(solarNoonHours),
            asr = formatTime(asrHours),
            maghrib = formatTime(maghribHours),
            isha = formatTime(ishaHours)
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
        return String.format("%02d:%02d", hours, minutes)
    }
}
