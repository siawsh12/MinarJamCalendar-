package com.example.ui.components

import androidx.compose.foundation.Image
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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
import com.example.ui.theme.LocalIsDarkTheme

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
    val headerTitle = remember(primaryCalendar, viewYear, viewMonth, language, digitStyle, solarNamingVariant) {
        val monthName = CalendarData.getMonthName(primaryCalendar, viewMonth, language, solarNamingVariant)
        val yearStr = viewYear.toLocalizedDigits(digitStyle)
        "$monthName $yearStr"
    }

    // Nature theme color for the month being viewed
    val natureSolarMonth = if (primaryCalendar == CalendarType.SOLAR) viewMonth else selectedDate.jalaliDate.month
    val natureTheme = remember(natureSolarMonth) {
        CalendarData.getSeasonalNatureTheme(natureSolarMonth)
    }
    val natureAccentColor = Color(natureTheme.accentColorHex)
    val isDarkTheme = LocalIsDarkTheme.current

    val cardContainerColor = if (isDarkTheme) Color(0xFF0A1922) else Color(0xFFF7F4EC)
    val cardBorderBrush = if (isDarkTheme) {
        Brush.linearGradient(listOf(Color(0x88FFD54F), Color(0x7726C6DA), Color(0x88FFD54F)))
    } else {
        Brush.linearGradient(listOf(Color(0xB8C89B2B), Color(0x9900897B), Color(0xB8C89B2B)))
    }
    val scrimColors = if (isDarkTheme) {
        listOf(Color(0xB5071B24), Color(0x8E092A2A), Color(0xB8081626))
    } else {
        listOf(Color(0xCCFBF9F3), Color(0xB0F4EFE4), Color(0xCCF6F2E8))
    }
    val headerAccentColor = if (isDarkTheme) Color(0xFFFFE082) else Color(0xFF7A5200)
    val headerPillBg = if (isDarkTheme) Color(0x550A2229) else Color(0xDDFDFBF6)
    val weekdayBarBg = if (isDarkTheme) Color(0x5206161E) else Color(0xCCE9E4D8)
    val fridayTextColor = if (isDarkTheme) Color(0xFFFF758F) else Color(0xFFC62828)
    val weekdayTextColor = if (isDarkTheme) Color(0xFFB2DFDB) else Color(0xFF1A4B47)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .border(
                width = 1.dp,
                brush = cardBorderBrush,
                shape = RoundedCornerShape(18.dp)
            )
            .testTag("calendar_grid_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardContainerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Artistic Minaret of Jam Background behind Calendar Numbers
            Image(
                painter = painterResource(id = R.drawable.img_minar_jam_clean_1794658101201),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = if (isDarkTheme) 0.48f else 0.34f,
                modifier = Modifier.matchParentSize()
            )

            // Chic jewel-toned (dark) or alabaster-parchment (light) gradient veil so Minaret of Jam shines through while digits remain crisp
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Brush.verticalGradient(colors = scrimColors))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 9.dp, vertical = 8.dp)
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
                            tint = headerAccentColor
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = headerPillBg,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                Brush.horizontalGradient(
                                    listOf(
                                        if (isDarkTheme) Color(0x99FFD54F) else Color(0xBBC89B2B),
                                        natureAccentColor.copy(alpha = 0.85f)
                                    )
                                )
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = natureTheme.emojiIcon,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = headerTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp
                                    ),
                                    color = headerAccentColor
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
                            tint = headerAccentColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                // Weekday Headers (Sat..Fri)
                val shortDays = remember(language) { CalendarData.getWeekdayShortNames(language) }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = weekdayBarBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        shortDays.forEachIndexed { index, day ->
                            val isFridayCol = (index == 6)
                            Text(
                                text = day,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (isFridayCol) fridayTextColor else weekdayTextColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))

                // 7 Column Month Days Grid (Compact rows framed over Minaret of Jam background)
                val noteDates = remember(userNotes) {
                    userNotes.map { it.gregorianDateIso }.toSet()
                }
                val weeks = remember(monthDays) { monthDays.chunked(7) }
                val holidayDates = remember(monthDays, holidayRegion) {
                    monthDays.asSequence()
                        .filterNotNull()
                        .filter { day ->
                            CalendarConverter.getOccasionsForDate(day, holidayRegion)
                                .any { it.isHolidayFor(holidayRegion) }
                        }
                        .map { it.gregorianDate }
                        .toSet()
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("days_grid"),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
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
                                        .aspectRatio(1.16f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (tripleDate != null) {
                                        val isToday = tripleDate.gregorianDate == todayDate.gregorianDate
                                        val isSelected = tripleDate.gregorianDate == selectedDate.gregorianDate
                                        val isFriday = tripleDate.dayOfWeek == DayOfWeek.FRIDAY
                                        val hasNotes = noteDates.contains(tripleDate.gregorianDate.toString())
                                        val isHoliday = holidayDates.contains(tripleDate.gregorianDate)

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
                                            isDarkTheme = isDarkTheme,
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
                                            .aspectRatio(1.16f)
                                    )
                                }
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
    isDarkTheme: Boolean,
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

    val activeAccent = if (isDarkTheme) {
        when (themePattern) {
            AppThemePattern.SEASONAL_FLOWERS -> Color(0xFF26E2B3)
            AppThemePattern.FLORAL_NATURE -> Color(0xFF4CAF50)
            AppThemePattern.TAZHIB_CLASSIC -> Color(0xFFFFD54F)
            AppThemePattern.CALLIGRAPHY_ART -> Color(0xFFFFB74D)
            else -> natureAccentColor
        }
    } else {
        MaterialTheme.colorScheme.primary
    }

    val selectedTextColor = Color(0xFF1A1400)

    val textColor = when {
        isSelected -> selectedTextColor
        isFriday || isHoliday -> if (isDarkTheme) Color(0xFFFF758F) else Color(0xFFB71C1C)
        isToday -> if (isDarkTheme) Color(0xFFFFE082) else Color(0xFF005B4F)
        else -> if (isDarkTheme) Color.White else Color(0xFF18222D)
    }

    val subTextColor = when {
        isSelected -> selectedTextColor.copy(alpha = 0.80f)
        isFriday || isHoliday -> if (isDarkTheme) Color(0xFFFFB3C1).copy(alpha = 0.8f) else Color(0xFFC62828).copy(alpha = 0.82f)
        else -> if (isDarkTheme) Color(0xFFB2DFDB).copy(alpha = 0.78f) else Color(0xFF455A64).copy(alpha = 0.85f)
    }

    val cellBrush = if (isDarkTheme) {
        when {
            isSelected -> Brush.linearGradient(listOf(Color(0xFFFFD54F), Color(0xFFFFB300)))
            isToday -> Brush.linearGradient(listOf(Color(0x6600E5A0), Color(0x5526C6DA)))
            isFriday || isHoliday -> Brush.linearGradient(listOf(Color(0x47FF4D6D), Color(0x2E800F2F)))
            themePattern == AppThemePattern.TAZHIB_CLASSIC -> Brush.linearGradient(listOf(Color(0x591B3A57), Color(0x4D10253A)))
            else -> Brush.linearGradient(listOf(Color(0x540E2A33), Color(0x47091B24)))
        }
    } else {
        when {
            isSelected -> Brush.linearGradient(listOf(Color(0xFFFFD54F), Color(0xFFFFB300)))
            isToday -> Brush.linearGradient(listOf(Color(0x4D00BFA5), Color(0x4026C6DA)))
            isFriday || isHoliday -> Brush.linearGradient(listOf(Color(0x33E53935), Color(0x22C62828)))
            themePattern == AppThemePattern.TAZHIB_CLASSIC -> Brush.linearGradient(listOf(Color(0xC2FFFDF6), Color(0xB3F4EDE0)))
            else -> Brush.linearGradient(listOf(Color(0xC7FFFFFF), Color(0xB3F3EFE6)))
        }
    }

    val cellBorderModifier = if (isDarkTheme) {
        when {
            isSelected -> Modifier.border(1.2.dp, Color(0xFFFFF8E1), RoundedCornerShape(10.dp))
            isToday -> Modifier.border(1.5.dp, Color(0xFF4DD0E1), RoundedCornerShape(10.dp))
            isFriday || isHoliday -> Modifier.border(0.7.dp, Color(0x77FF758F), RoundedCornerShape(10.dp))
            else -> Modifier.border(0.6.dp, Color(0x4580CBC4), RoundedCornerShape(10.dp))
        }
    } else {
        when {
            isSelected -> Modifier.border(1.4.dp, Color(0xFFB28704), RoundedCornerShape(10.dp))
            isToday -> Modifier.border(1.6.dp, Color(0xFF00796B), RoundedCornerShape(10.dp))
            isFriday || isHoliday -> Modifier.border(0.8.dp, Color(0x88E57373), RoundedCornerShape(10.dp))
            else -> Modifier.border(0.7.dp, Color(0x4D8D7B5A), RoundedCornerShape(10.dp))
        }
    }

    Box(
        modifier = Modifier
            .padding(1.5.dp)
            .aspectRatio(1.16f)
            .clip(RoundedCornerShape(10.dp))
            .background(cellBrush)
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
                fontSize = 14.sp,
                fontWeight = if (isSelected || isToday) FontWeight.ExtraBold else FontWeight.Bold,
                color = textColor
            )

            // Sub numbers (Secondary calendars)
            Row(
                modifier = Modifier.padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = subLeft,
                    fontSize = 7.5.sp,
                    color = subTextColor
                )
                Spacer(modifier = Modifier.size(2.dp))
                Text(
                    text = subRight,
                    fontSize = 7.5.sp,
                    color = subTextColor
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
