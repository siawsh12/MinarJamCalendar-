package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.calendar.CalendarConverter
import com.example.data.calendar.JalaliCalendarHelper
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name string resource`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("تقویم منار جام", appName)
  }

  @Test
  fun `test jalali conversion`() {
    val date = LocalDate.of(2026, 7, 24)
    val jalali = JalaliCalendarHelper.gregorianToJalali(date)
    assertEquals(1405, jalali.year)
    assertEquals(5, jalali.month) // Mordad / Asad
    assertEquals(2, jalali.day)
  }
}
