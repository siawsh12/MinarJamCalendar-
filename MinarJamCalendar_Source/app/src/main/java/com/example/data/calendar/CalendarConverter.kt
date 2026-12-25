package com.example.data.calendar

import java.time.DayOfWeek
import java.time.LocalDate

data class TripleDate(
    val gregorianDate: LocalDate,
    val jalaliDate: JalaliDate,
    val hijriDate: HijriDate,
    val dayOfWeek: DayOfWeek
) {
    fun getFormattedSolar(lang: AppLanguage, digitStyle: DigitStyle, solarVariant: SolarNamingVariant = SolarNamingVariant.AFGHAN): String {
        val monthName = CalendarData.getMonthName(CalendarType.SOLAR, jalaliDate.month, lang, solarVariant)
        val dayStr = jalaliDate.day.toLocalizedDigits(digitStyle)
        val yearStr = jalaliDate.year.toLocalizedDigits(digitStyle)
        val suffix = when (lang) {
            AppLanguage.PERSIAN -> "هـ.ش"
            AppLanguage.PASHTO -> "هـ.ل"
            AppLanguage.ARABIC -> "هـ.ش"
            AppLanguage.ENGLISH -> "SH"
        }
        return "$dayStr $monthName $yearStr $suffix"
    }

    fun getFormattedHijri(lang: AppLanguage, digitStyle: DigitStyle): String {
        val monthName = CalendarData.getMonthName(CalendarType.LUNAR, hijriDate.month, lang)
        val dayStr = hijriDate.day.toLocalizedDigits(digitStyle)
        val yearStr = hijriDate.year.toLocalizedDigits(digitStyle)
        val suffix = when (lang) {
            AppLanguage.PERSIAN -> "هـ.ق"
            AppLanguage.PASHTO -> "هـ.ق"
            AppLanguage.ARABIC -> "هـ.ق"
            AppLanguage.ENGLISH -> "AH"
        }
        return "$dayStr $monthName $yearStr $suffix"
    }

    fun getFormattedGregorian(lang: AppLanguage, digitStyle: DigitStyle): String {
        val monthName = CalendarData.getMonthName(CalendarType.GREGORIAN, gregorianDate.monthValue, lang)
        val dayStr = gregorianDate.dayOfMonth.toLocalizedDigits(digitStyle)
        val yearStr = gregorianDate.year.toLocalizedDigits(digitStyle)
        val suffix = when (lang) {
            AppLanguage.PERSIAN, AppLanguage.PASHTO, AppLanguage.ARABIC -> "م"
            AppLanguage.ENGLISH -> "AD"
        }
        return "$dayStr $monthName $yearStr $suffix"
    }

    fun getFullWeekdayName(lang: AppLanguage): String {
        return CalendarData.getWeekdayName(dayOfWeek, lang)
    }

    fun getMoonPhase(): MoonPhase {
        return HijriCalendarHelper.getMoonPhase(hijriDate.day)
    }
}

object CalendarConverter {

    fun fromGregorian(date: LocalDate, hijriOffset: Int = 0): TripleDate {
        val jalali = JalaliCalendarHelper.gregorianToJalali(date)
        val hijri = HijriCalendarHelper.gregorianToHijri(date, hijriOffset)
        return TripleDate(
            gregorianDate = date,
            jalaliDate = jalali,
            hijriDate = hijri,
            dayOfWeek = date.dayOfWeek
        )
    }

    fun fromJalali(year: Int, month: Int, day: Int, hijriOffset: Int = 0): TripleDate {
        val gregorian = JalaliCalendarHelper.jalaliToGregorian(year, month, day)
        val hijri = HijriCalendarHelper.gregorianToHijri(gregorian, hijriOffset)
        return TripleDate(
            gregorianDate = gregorian,
            jalaliDate = JalaliDate(year, month, day),
            hijriDate = hijri,
            dayOfWeek = gregorian.dayOfWeek
        )
    }

    fun fromHijri(year: Int, month: Int, day: Int, hijriOffset: Int = 0): TripleDate {
        val gregorian = HijriCalendarHelper.hijriToGregorian(year, month, day, hijriOffset)
        val jalali = JalaliCalendarHelper.gregorianToJalali(gregorian)
        return TripleDate(
            gregorianDate = gregorian,
            jalaliDate = jalali,
            hijriDate = HijriDate(year, month, day),
            dayOfWeek = gregorian.dayOfWeek
        )
    }

    fun getOccasionsForDate(
        tripleDate: TripleDate,
        holidayRegion: HolidayRegion = HolidayRegion.AFGHANISTAN
    ): List<CalendarEvent> {
        val list = mutableListOf<CalendarEvent>()

        for (event in CalendarData.EVENTS_LIST) {
            val matches = when (event.calendarType) {
                CalendarType.SOLAR -> event.month == tripleDate.jalaliDate.month && event.day == tripleDate.jalaliDate.day
                CalendarType.LUNAR -> event.month == tripleDate.hijriDate.month && event.day == tripleDate.hijriDate.day
                CalendarType.GREGORIAN -> event.month == tripleDate.gregorianDate.monthValue && event.day == tripleDate.gregorianDate.dayOfMonth
            }
            if (matches && event.isVisibleIn(holidayRegion)) {
                list.add(event)
            }
        }
        return list
    }
}
