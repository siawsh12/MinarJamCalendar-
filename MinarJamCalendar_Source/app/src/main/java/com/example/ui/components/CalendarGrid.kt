package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import java.time.DayOfWeek
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.calendar.AppLanguage
import com.example.data.calendar.AppThemePattern
import com.example.data.calendar.CalendarConverter
import com.example.data.calendar.CalendarData
import com.example.data.calendar.CalendarType
import com.example.data.calendar.DigitStyle
import com.example.data.calendar.TripleDate
import com.example.data.calendar.HolidayRegion
import com.example.data.calendar.toLocalizedDigits
import com.example.data.db.EventEntity
import com.example.data.calendar.SolarNamingVariant
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.HolidayRoseRed

@Composable
fun CalendarGrid(
    primaryCalendar: CalendarType,
    viewYear: Int,
    viewMonth: Int,
    monthDays: List<TripleDate?>,
    selectedDate: TripleDate,
    todayDate: TripleDate,
    userNotes: List<EventEntity>,
    language: AppLanguage,
    digitStyle: DigitStyle,
    solarNamingVariant: SolarNamingVariant = SolarNamingVariant.AFGHAN,
    themePattern: AppThemePattern = AppThemePattern.DEFAULT_DARK,
    holidayRegion: HolidayRegion = HolidayRegion.AFGHANISTAN,
    onNavigateMonth: (Int) -> Unit,
    onSelectDate: (TripleDate) -> Unit
) {
    val monthName = CalendarData.getMonthName(primaryCalendar, viewMonth, language, solarNamingVariant)
    val yearStr = viewYear.toLocalizedDigits(digitStyle)
    val headerTitle = "$monthName $yearStr"

    // Nature theme color for the month being viewed
    val natureTheme = CalendarData.getSeasonalNatureTheme(if (primaryCalendar == CalendarType.SOLAR) viewMonth else selectedDate.jalaliDate.month)
    val natureAccentColor = Color(natureTheme.accentColorHex)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .border(1.dp, DarkOutline, RoundedCornerShape(20.dp))
            .testTag("calendar_grid_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Month Navigation Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onNavigateMonth(-1) },
                    modifier = Modifier.testTag("prev_month_button")
                ) {
                    Icon(
                        imageVector = if (language.isRtl) Icons.AutoMirrored.Filled.ArrowForward else Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Previous Month",
                        tint = natureAccentColor
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = natureAccentColor.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, natureAccentColor.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = natureTheme.emojiIcon,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = headerTitle,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                ),
                                color = natureAccentColor
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { onNavigateMonth(1) },
                    modifier = Modifier.testTag("next_month_button")
                ) {
                    Icon(
                        imageVector = if (language.isRtl) Icons.AutoMirrored.Filled.ArrowBack else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Next Month",
                        tint = natureAccentColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Weekday Headers (Sat..Fri)
            val shortDays = CalendarData.getWeekdayShortNames(language)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                shortDays.forEachIndexed { index, day ->
                    val isFridayCol = (index == 6)
                    Text(
                        text = day,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (isFridayCol) HolidayRoseRed else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 7 Column Month Days Grid (Clean week rows to avoid nested scroll bugs and clipped days)
            val noteDates = userNotes.map { it.gregorianDateIso }.toSet()
            val weeks = monthDays.chunked(7)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("days_grid"),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                weeks.forEach { weekDays ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        weekDays.forEach { tripleDate ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                if (tripleDate != null) {
                                    val isToday = tripleDate.gregorianDate == todayDate.gregorianDate
                                    val isSelected = tripleDate.gregorianDate == selectedDate.gregorianDate
                                    val isFriday = tripleDate.dayOfWeek == DayOfWeek.FRIDAY
                                    val hasNotes = noteDates.contains(tripleDate.gregorianDate.toString())

                                    val occasions = CalendarConverter.getOccasionsForDate(tripleDate, holidayRegion)
                                    val isHoliday = occasions.any { it.isHolidayFor(holidayRegion) }

                                    DayCell(
                                        tripleDate = tripleDate,
                                        primaryCalendar = primaryCalendar,
                                        isToday = isToday,
                                        isSelected = isSelected,
                                        isFriday = isFriday,
                                        isHoliday = isHoliday,
                                        hasNotes = hasNotes,
                                        digitStyle = digitStyle,
                                        natureAccentColor = natureAccentColor,
                                        themePattern = themePattern,
                                        onClick = { onSelectDate(tripleDate) }
                                    )
                                }
                            }
                        }
                        if (weekDays.size < 7) {
                            repeat(7 - weekDays.size) {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    tripleDate: TripleDate,
    primaryCalendar: CalendarType,
    isToday: Boolean,
    isSelected: Boolean,
    isFriday: Boolean,
    isHoliday: Boolean,
    hasNotes: Boolean,
    digitStyle: DigitStyle,
    natureAccentColor: Color,
    themePattern: AppThemePattern,
    onClick: () -> Unit
) {
    val primaryNum = when (primaryCalendar) {
        CalendarType.SOLAR -> tripleDate.jalaliDate.day
        CalendarType.LUNAR -> tripleDate.hijriDate.day
        CalendarType.GREGORIAN -> tripleDate.gregorianDate.dayOfMonth
    }.toLocalizedDigits(digitStyle)

    // Secondary numbers
    val secondarySolar = tripleDate.jalaliDate.day.toLocalizedDigits(digitStyle)
    val secondaryHijri = tripleDate.hijriDate.day.toLocalizedDigits(digitStyle)
    val secondaryGreg = tripleDate.gregorianDate.dayOfMonth.toLocalizedDigits(digitStyle)

    val subLeft = if (primaryCalendar == CalendarType.SOLAR) secondaryHijri else secondarySolar
    val subRight = if (primaryCalendar == CalendarType.GREGORIAN) secondaryHijri else secondaryGreg

    val activeAccent = when (themePattern) {
        AppThemePattern.SEASONAL_FLOWERS -> natureAccentColor
        AppThemePattern.FLORAL_NATURE -> Color(0xFF4CAF50)
        AppThemePattern.TAZHIB_CLASSIC -> Color(0xFFFFD700)
        AppThemePattern.CALLIGRAPHY_ART -> Color(0xFFFFB74D)
        else -> natureAccentColor
    }

    val selectedTextColor = when (themePattern) {
        AppThemePattern.SEASONAL_FLOWERS -> Color(0xFF0F1A12)
        AppThemePattern.FLORAL_NATURE -> Color(0xFF0A140E)
        AppThemePattern.TAZHIB_CLASSIC -> Color(0xFF0A101C)
        AppThemePattern.CALLIGRAPHY_ART -> Color(0xFF261605)
        else -> MaterialTheme.colorScheme.onPrimary
    }

    val textColor = when {
        isSelected -> selectedTextColor
        isFriday || isHoliday -> HolidayRoseRed
        else -> MaterialTheme.colorScheme.onSurface
    }

    val cellBackground = when {
        isSelected -> activeAccent
        isToday -> activeAccent.copy(alpha = 0.25f)
        themePattern == AppThemePattern.SEASONAL_FLOWERS -> natureAccentColor.copy(alpha = 0.08f)
        themePattern == AppThemePattern.FLORAL_NATURE -> Color(0xFF81C784).copy(alpha = 0.08f)
        themePattern == AppThemePattern.TAZHIB_CLASSIC -> Color(0xFF1D2E4D).copy(alpha = 0.45f)
        themePattern == AppThemePattern.CALLIGRAPHY_ART -> Color(0xFF29221D).copy(alpha = 0.6f)
        else -> Color.Transparent
    }

    val cellBorderModifier = when {
        isToday && !isSelected -> Modifier.border(1.5.dp, activeAccent, RoundedCornerShape(12.dp))
        !isSelected && themePattern == AppThemePattern.SEASONAL_FLOWERS -> Modifier.border(0.5.dp, natureAccentColor.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
        !isSelected && themePattern == AppThemePattern.FLORAL_NATURE -> Modifier.border(0.5.dp, Color(0xFFA5D6A7).copy(alpha = 0.25f), RoundedCornerShape(12.dp))
        !isSelected && themePattern == AppThemePattern.TAZHIB_CLASSIC -> Modifier.border(0.5.dp, Color(0xFFFFD700).copy(alpha = 0.25f), RoundedCornerShape(12.dp))
        !isSelected && themePattern == AppThemePattern.CALLIGRAPHY_ART -> Modifier.border(0.5.dp, Color(0xFFFFB74D).copy(alpha = 0.2f), RoundedCornerShape(12.dp))
        else -> Modifier
    }

    Box(
        modifier = Modifier
            .padding(2.dp)
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(cellBackground)
            .then(cellBorderModifier)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Main Day Number
            Text(
                text = primaryNum,
                fontSize = 15.sp,
                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.SemiBold,
                color = textColor
            )

            // Sub numbers (Secondary calendars)
            Row(
                modifier = Modifier.padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = subLeft,
                    fontSize = 8.sp,
                    color = if (isSelected) selectedTextColor.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                )
                Spacer(modifier = Modifier.size(2.dp))
                Text(
                    text = subRight,
                    fontSize = 8.sp,
                    color = if (isSelected) selectedTextColor.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                )
            }

            // Note Dot Badge
            if (hasNotes) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) selectedTextColor else activeAccent)
                )
            }
        }
    }
}
