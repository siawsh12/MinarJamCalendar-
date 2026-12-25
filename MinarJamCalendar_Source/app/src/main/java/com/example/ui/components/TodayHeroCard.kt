package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.calendar.AppLanguage
import com.example.data.calendar.CalendarConverter
import com.example.data.calendar.CalendarData
import com.example.data.calendar.DigitStyle
import com.example.data.calendar.SolarNamingVariant
import com.example.data.calendar.TripleDate
import com.example.data.calendar.toLocalizedDigits
import com.example.data.service.NextPrayerInfo
import com.example.data.calendar.HolidayRegion
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DarkPrimary
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.HolidayRoseRed

@Composable
fun TodayHeroCard(
    todayDate: TripleDate,
    selectedDate: TripleDate,
    language: AppLanguage,
    digitStyle: DigitStyle,
    solarNamingVariant: SolarNamingVariant = SolarNamingVariant.AFGHAN,
    holidayRegion: HolidayRegion = HolidayRegion.AFGHANISTAN,
    nextPrayerInfo: NextPrayerInfo? = null,
    onJumpToToday: () -> Unit
) {
    val todayOccasions = CalendarConverter.getOccasionsForDate(todayDate, holidayRegion)
    val moonPhase = todayDate.getMoonPhase()
    val natureTheme = CalendarData.getSeasonalNatureTheme(todayDate.jalaliDate.month)

    val natureAccentColor = Color(natureTheme.accentColorHex)
    val natureContainerColor = Color(natureTheme.containerColorHex)

    val isViewingToday = todayDate.gregorianDate == selectedDate.gregorianDate

    val todayLabel = when (language) {
        AppLanguage.PERSIAN -> "امروز"
        AppLanguage.PASHTO -> "نن"
        AppLanguage.ARABIC -> "اليوم"
        AppLanguage.ENGLISH -> "Today"
    }

    val solarLabel = when (language) {
        AppLanguage.PERSIAN -> "شمسی"
        AppLanguage.PASHTO -> "لمریز"
        AppLanguage.ARABIC -> "شمسي"
        AppLanguage.ENGLISH -> "Solar"
    }

    val hijriLabel = when (language) {
        AppLanguage.PERSIAN -> "قمری"
        AppLanguage.PASHTO -> "قمري"
        AppLanguage.ARABIC -> "قمري"
        AppLanguage.ENGLISH -> "Hijri"
    }

    val gregLabel = when (language) {
        AppLanguage.PERSIAN -> "میلادی"
        AppLanguage.PASHTO -> "میلادي"
        AppLanguage.ARABIC -> "ميلادي"
        AppLanguage.ENGLISH -> "Gregorian"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .border(1.dp, DarkOutline, RoundedCornerShape(20.dp))
            .testTag("today_hero_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            natureContainerColor,
                            DarkBackground
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column {
                // Header Row with Season Badge & Today Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = natureAccentColor.copy(alpha = 0.2f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, natureAccentColor.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "${natureTheme.emojiIcon} $todayLabel: ${todayDate.getFullWeekdayName(language)}",
                            color = natureAccentColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Moon Phase Badge
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = "${moonPhase.iconSymbol} ${moonPhase.getTitle(language)}",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }

                        if (!isViewingToday) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DarkPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onJumpToToday() }
                                    .testTag("jump_today_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Today,
                                        contentDescription = "Jump to Today",
                                        tint = DarkBackground,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = todayLabel,
                                        color = DarkBackground,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Seasonal Nature Title Pill
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.3f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "🌿 ${natureTheme.getSeasonName(language)}",
                        color = natureAccentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Triple Date Cards Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Solar Hijri Date
                    DateTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Brightness5,
                        iconTint = natureAccentColor,
                        label = solarLabel,
                        dateText = todayDate.getFormattedSolar(language, digitStyle, solarNamingVariant)
                    )

                    // Lunar Hijri Date
                    DateTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.NightsStay,
                        iconTint = Color(0xFF80DEEA),
                        label = hijriLabel,
                        dateText = todayDate.getFormattedHijri(language, digitStyle)
                    )

                    // Gregorian Date
                    DateTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Public,
                        iconTint = Color(0xFFA5D6A7),
                        label = gregLabel,
                        dateText = todayDate.getFormattedGregorian(language, digitStyle)
                    )
                }

                // Today Occasions Banner if any
                if (todayOccasions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = HolidayRoseRed.copy(alpha = 0.25f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HolidayRoseRed.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.EventNote,
                                contentDescription = "Occasion",
                                tint = HolidayRoseRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = todayOccasions.joinToString(" • ") { it.getTitle(language) },
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                if (nextPrayerInfo != null) {
                    val remainingWord = when (language) {
                        AppLanguage.PERSIAN -> "مانده"
                        AppLanguage.PASHTO -> "پاتې"
                        AppLanguage.ARABIC -> "متبقي"
                        AppLanguage.ENGLISH -> "left"
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.35f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DarkPrimary.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Mosque,
                                    contentDescription = "Next Prayer",
                                    tint = DarkPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${nextPrayerInfo.nextPrayerName}: ${nextPrayerInfo.nextPrayerTime.toLocalizedDigits(digitStyle)}",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${nextPrayerInfo.remainingFormatted.toLocalizedDigits(digitStyle)} $remainingWord",
                                color = DarkPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DateTile(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    label: String,
    dateText: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.08f)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = dateText,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

