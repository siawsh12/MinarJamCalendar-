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
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.lerp
import com.example.data.calendar.HolidayRegion
import com.example.ui.theme.LocalIsDarkTheme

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
    val todayOccasions = remember(todayDate, holidayRegion) {
        CalendarConverter.getOccasionsForDate(todayDate, holidayRegion)
    }
    val moonPhase = remember(todayDate) { todayDate.getMoonPhase() }
    val natureTheme = remember(todayDate) {
        CalendarData.getSeasonalNatureTheme(todayDate.jalaliDate.month)
    }
    val occasionsText = remember(todayOccasions, language) {
        todayOccasions.joinToString(" • ") { it.getTitle(language) }
    }

    val isDarkTheme = LocalIsDarkTheme.current
    val rawNatureAccent = Color(natureTheme.accentColorHex)
    val natureAccentColor = if (isDarkTheme) rawNatureAccent else lerp(rawNatureAccent, Color(0xFF141E18), 0.42f)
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
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .testTag("today_hero_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = if (isDarkTheme) {
                            listOf(natureContainerColor, MaterialTheme.colorScheme.background)
                        } else {
                            listOf(rawNatureAccent.copy(alpha = 0.16f), MaterialTheme.colorScheme.surface)
                        }
                    )
                )
                .padding(horizontal = 12.dp, vertical = 10.dp)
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
                        color = natureAccentColor.copy(alpha = if (isDarkTheme) 0.2f else 0.12f),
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
                            color = if (isDarkTheme) Color.White.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
                        ) {
                            Text(
                                text = "${moonPhase.iconSymbol} ${moonPhase.getTitle(language)}",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }

                        if (!isViewingToday) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary,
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
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = todayLabel,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Seasonal Nature Title Pill
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isDarkTheme) Color.Black.copy(alpha = 0.28f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "🌿 ${natureTheme.getSeasonName(language)}",
                        color = natureAccentColor,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Triple Date Cards Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Solar Hijri Date
                    DateTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Brightness5,
                        iconTint = natureAccentColor,
                        label = solarLabel,
                        dateText = todayDate.getFormattedSolar(language, digitStyle, solarNamingVariant),
                        isDarkTheme = isDarkTheme
                    )

                    // Lunar Hijri Date
                    DateTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.NightsStay,
                        iconTint = if (isDarkTheme) Color(0xFF80DEEA) else Color(0xFF0277BD),
                        label = hijriLabel,
                        dateText = todayDate.getFormattedHijri(language, digitStyle),
                        isDarkTheme = isDarkTheme
                    )

                    // Gregorian Date
                    DateTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Public,
                        iconTint = if (isDarkTheme) Color(0xFFA5D6A7) else Color(0xFF2E7D32),
                        label = gregLabel,
                        dateText = todayDate.getFormattedGregorian(language, digitStyle),
                        isDarkTheme = isDarkTheme
                    )
                }

                // Today Occasions Banner if any
                if (todayOccasions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = if (isDarkTheme) 0.22f else 0.10f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.EventNote,
                                contentDescription = "Occasion",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = occasionsText,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 11.sp,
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
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isDarkTheme) Color.Black.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Mosque,
                                    contentDescription = "Next Prayer",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "${nextPrayerInfo.nextPrayerName}: ${nextPrayerInfo.nextPrayerTime.toLocalizedDigits(digitStyle)}",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${nextPrayerInfo.remainingFormatted.toLocalizedDigits(digitStyle)} $remainingWord",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 10.5.sp,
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
    dateText: String,
    isDarkTheme: Boolean = true
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        border = if (isDarkTheme) null else androidx.compose.foundation.BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = label,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = dateText,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

