package com.example

import com.example.data.calendar.CalendarConverter
import com.example.data.calendar.CalendarData
import com.example.data.calendar.CalendarType
import com.example.data.calendar.EventScope
import com.example.data.calendar.HolidayRegion
import com.example.data.calendar.JalaliDate
import com.example.data.calendar.TripleDate
import com.example.data.service.CalculationMethod
import com.example.data.service.JuristicMethod
import com.example.data.service.PrayerTimesService
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun testIranHolidaysAreNotHolidaysInAfghanistan() {
        // Iranian-specific holidays must NOT be holidays in Afghanistan
        val iranEvents = CalendarData.EVENTS_LIST.filter { it.scope == EventScope.IRAN }
        assertTrue(iranEvents.isNotEmpty())
        for (event in iranEvents) {
            assertFalse(
                "Event '${event.titleFa}' must not be a holiday in Afghanistan",
                event.isHolidayInAfghanistan
            )
            assertFalse(
                "Event '${event.titleFa}' must not be holiday for AFGHANISTAN region",
                event.isHolidayFor(HolidayRegion.AFGHANISTAN)
            )
            assertFalse(
                "Event '${event.titleFa}' should not be visible in AFGHANISTAN region",
                event.isVisibleIn(HolidayRegion.AFGHANISTAN)
            )
        }

        // Test Afghanistan official public holidays are properly marked
        val afghanHolidays = CalendarData.EVENTS_LIST.filter { it.isHolidayInAfghanistan }
        assertTrue("Afghanistan should have official holidays", afghanHolidays.isNotEmpty())

        val nowruz = CalendarData.EVENTS_LIST.find { it.calendarType == CalendarType.SOLAR && it.month == 1 && it.day == 1 }
        assertNotNull(nowruz)
        assertTrue(nowruz!!.isHolidayInAfghanistan)

        val sovietWithdrawal = CalendarData.EVENTS_LIST.find { it.calendarType == CalendarType.SOLAR && it.month == 11 && it.day == 26 }
        assertNotNull(sovietWithdrawal)
        assertTrue(sovietWithdrawal!!.isHolidayInAfghanistan)

        val sawr8 = CalendarData.EVENTS_LIST.find { it.calendarType == CalendarType.SOLAR && it.month == 2 && it.day == 8 }
        assertNotNull(sawr8)
        assertTrue(sawr8!!.isHolidayInAfghanistan)

        val independence = CalendarData.EVENTS_LIST.find { it.calendarType == CalendarType.SOLAR && it.month == 5 && it.day == 28 }
        assertNotNull(independence)
        assertTrue(independence!!.isHolidayInAfghanistan)
    }

    @Test
    fun testPrayerTimesCalculation_Kabul() {
        val date = LocalDate.of(2026, 10, 1)
        val kabulLat = 34.5553
        val kabulLng = 69.2075
        val tz = 4.5

        val times = PrayerTimesService.calculateLocalPrayerTimes(
            date = date,
            latitude = kabulLat,
            longitude = kabulLng,
            timeZoneOffsetHours = tz,
            method = CalculationMethod.KARACHI,
            juristic = JuristicMethod.HANAFI
        )

        assertNotNull(times)
        assertTrue(times.fajr.matches(Regex("\\d{2}:\\d{2}")))
        assertTrue(times.sunrise.matches(Regex("\\d{2}:\\d{2}")))
        assertTrue(times.dhuhr.matches(Regex("\\d{2}:\\d{2}")))
        assertTrue(times.asr.matches(Regex("\\d{2}:\\d{2}")))
        assertTrue(times.maghrib.matches(Regex("\\d{2}:\\d{2}")))
        assertTrue(times.isha.matches(Regex("\\d{2}:\\d{2}")))

        // Chronological order verification
        assertTrue(times.fajr < times.sunrise)
        assertTrue(times.sunrise < times.dhuhr)
        assertTrue(times.dhuhr < times.asr)
        assertTrue(times.asr < times.maghrib)
        assertTrue(times.maghrib < times.isha)
    }

    @Test
    fun testNextPrayerCountdown() {
        val date = LocalDate.of(2026, 10, 1)
        val times = PrayerTimesService.calculateLocalPrayerTimes(
            date = date,
            latitude = 34.5553,
            longitude = 69.2075,
            timeZoneOffsetHours = 4.5
        )

        val nextInfo = PrayerTimesService.getNextPrayerInfo(
            prayerTimes = times,
            currentTime = LocalTime.of(12, 0)
        )

        assertNotNull(nextInfo)
        assertNotNull(nextInfo.nextPrayerName)
        assertTrue(nextInfo.remainingSeconds > 0)
        assertTrue(nextInfo.progress in 0f..1f)
    }
}
