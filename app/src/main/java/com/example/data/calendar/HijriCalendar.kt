package com.example.data.calendar

import java.time.LocalDate

data class HijriDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..30
) {
    fun daysInMonth(): Int {
        // Tabular Hijri months alternate 30, 29, 30, 29... Month 12 has 30 in leap year
        return if (month % 2 != 0 || (month == 12 && isLeapYear())) 30 else 29
    }

    fun isLeapYear(): Boolean {
        // 11 leap years in 30 year cycle
        val r = year % 30
        return r in listOf(2, 5, 7, 10, 13, 16, 18, 21, 24, 26, 29)
    }
}

enum class MoonPhase(val titleFa: String, val titlePs: String, val titleAr: String, val titleEn: String, val iconSymbol: String) {
    NEW_MOON("ماه نو (هلال اول)", "نوې مياشت", "محاق (هلال جديد)", "New Moon", "🌑"),
    WAXING_CRESCENT("هلال فزون‌یافته", "هلال", "هلال المتزايد", "Waxing Crescent", "🌒"),
    FIRST_QUARTER("تربیع اول", "لومړۍ ربعه", "التربيع الأول", "First Quarter", "🌓"),
    WAXING_GIBBOUS("تثلیث اول", "زیاتیدونکی بدر", "الأحدب المتزايد", "Waxing Gibbous", "🌔"),
    FULL_MOON("ماه کامل (بدر)", "پوره مياشت (بدر)", "البدر (القمر الكامل)", "Full Moon", "🌕"),
    WANING_GIBBOUS("تثلیث دوم", "کمیدونکی بدر", "الأحدب المتناقص", "Waning Gibbous", "🌖"),
    LAST_QUARTER("تربیع دوم", "وروستۍ ربعه", "التربيع الثاني", "Third Quarter", "🌗"),
    WANING_CRESCENT("هلال کاسته", "وروستی هلال", "هلال المتناقص", "Waning Crescent", "🌘");

    fun getTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.PERSIAN -> titleFa
        AppLanguage.PASHTO -> titlePs
        AppLanguage.ARABIC -> titleAr
        AppLanguage.ENGLISH -> titleEn
    }
}

object HijriCalendarHelper {

    fun gregorianToHijri(gy: Int, gm: Int, gd: Int, offsetDays: Int = 0): HijriDate {
        val targetDate = try {
            LocalDate.of(gy, gm, gd).plusDays(offsetDays.toLong())
        } catch (e: Exception) {
            LocalDate.of(gy, gm, gd)
        }
        val y = targetDate.year
        val m = targetDate.monthValue
        val d = targetDate.dayOfMonth

        val a = (14 - m) / 12
        val y2 = y + 4800 - a
        val m2 = m + 12 * a - 3

        val jd = d + (153 * m2 + 2) / 5 + 365 * y2 + y2 / 4 - y2 / 100 + y2 / 400 - 32045

        val l = jd - 1948440 + 10632
        val n = (l - 1) / 10631
        val l2 = l - 10631 * n + 354
        val j = ((10985 - l2) / 5316) * ((50 * l2) / 17719) + ((l2 / 5670)) * ((43 * l2) / 15238)
        val l3 = l2 - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        var hyMonth = (24 * l3) / 709
        var hyDay = l3 - (709 * hyMonth) / 24
        var hyYear = 30 * n + j - 30

        if (hyMonth < 1) hyMonth = 1
        if (hyMonth > 12) hyMonth = 12
        if (hyDay < 1) hyDay = 1
        if (hyDay > 30) hyDay = 30

        return HijriDate(hyYear, hyMonth, hyDay)
    }

    fun gregorianToHijri(date: LocalDate, offsetDays: Int = 0): HijriDate {
        return gregorianToHijri(date.year, date.monthValue, date.dayOfMonth, offsetDays)
    }

    fun hijriToGregorian(hy: Int, hm: Int, hd: Int, offsetDays: Int = 0): LocalDate {
        val jd = ((11 * hy + 3) / 30) + 354 * hy + 30 * hm - (hm - 1) / 2 + hd + 1948440 - 385
        val l = jd + 68569
        val n = (4 * l) / 146097
        val l2 = l - (146097 * n + 3) / 4
        val i = (4000 * (l2 + 1)) / 1464001
        val l3 = l2 - (1461 * i) / 4 + 31
        val j = (80 * l3) / 2447
        val gd = l3 - (2447 * j) / 80
        val l4 = j / 11
        val gm = j + 2 - 12 * l4
        val gy = 100 * (n - 49) + i + l4
        return LocalDate.of(gy, gm, gd).minusDays(offsetDays.toLong())
    }

    fun getMoonPhase(hijriDay: Int): MoonPhase {
        return when (hijriDay) {
            1, 30 -> MoonPhase.NEW_MOON
            in 2..6 -> MoonPhase.WAXING_CRESCENT
            in 7..9 -> MoonPhase.FIRST_QUARTER
            in 10..13 -> MoonPhase.WAXING_GIBBOUS
            in 14..16 -> MoonPhase.FULL_MOON
            in 17..21 -> MoonPhase.WANING_GIBBOUS
            in 22..24 -> MoonPhase.LAST_QUARTER
            else -> MoonPhase.WANING_CRESCENT
        }
    }
}
