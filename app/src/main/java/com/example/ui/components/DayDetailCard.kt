package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.calendar.AppLanguage
import com.example.data.calendar.CalendarConverter
import com.example.data.calendar.CalendarData
import com.example.data.calendar.DigitStyle
import com.example.data.calendar.HolidayRegion
import com.example.data.calendar.SolarNamingVariant
import com.example.data.calendar.TripleDate
import androidx.compose.ui.graphics.lerp
import com.example.data.db.EventEntity
import com.example.ui.theme.LocalIsDarkTheme

@Composable
fun DayDetailCard(
    selectedDate: TripleDate,
    userNotes: List<EventEntity>,
    language: AppLanguage,
    digitStyle: DigitStyle,
    solarNamingVariant: SolarNamingVariant = SolarNamingVariant.AFGHAN,
    holidayRegion: HolidayRegion = HolidayRegion.AFGHANISTAN,
    onAddNoteClick: () -> Unit,
    onDeleteNoteClick: (Int) -> Unit
) {
    val occasions = remember(selectedDate, holidayRegion) {
        CalendarConverter.getOccasionsForDate(selectedDate, holidayRegion)
    }
    val zodiac = remember(selectedDate, language) {
        CalendarData.getZodiacSign(selectedDate.jalaliDate.month, language)
    }
    val moonPhase = remember(selectedDate) { selectedDate.getMoonPhase() }
    val natureTheme = remember(selectedDate) {
        CalendarData.getSeasonalNatureTheme(selectedDate.jalaliDate.month)
    }
    val isDarkTheme = LocalIsDarkTheme.current
    val rawNatureAccent = Color(natureTheme.accentColorHex)
    val natureAccentColor = if (isDarkTheme) rawNatureAccent else lerp(rawNatureAccent, Color(0xFF141E18), 0.42f)

    val addNoteLabel = when (language) {
        AppLanguage.PERSIAN -> "افزودن یادداشت"
        AppLanguage.PASHTO -> "لیکل / زیاتول"
        AppLanguage.ARABIC -> "إضافة ملاحظة"
        AppLanguage.ENGLISH -> "Add Note"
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
            .testTag("day_detail_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Title Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Event,
                        contentDescription = "Details",
                        tint = natureAccentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${selectedDate.getFullWeekdayName(language)}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Button(
                    onClick = onAddNoteClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("add_note_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = addNoteLabel, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dates List
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    DetailDateRow(
                        icon = Icons.Default.Brightness5,
                        iconTint = natureAccentColor,
                        label = solarLabel,
                        value = selectedDate.getFormattedSolar(language, digitStyle, solarNamingVariant)
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                    )
                    DetailDateRow(
                        icon = Icons.Default.NightsStay,
                        iconTint = if (isDarkTheme) Color(0xFF80DEEA) else Color(0xFF0277BD),
                        label = hijriLabel,
                        value = selectedDate.getFormattedHijri(language, digitStyle)
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                    )
                    DetailDateRow(
                        icon = Icons.Default.Public,
                        iconTint = if (isDarkTheme) Color(0xFFA5D6A7) else Color(0xFF2E7D32),
                        label = gregLabel,
                        value = selectedDate.getFormattedGregorian(language, digitStyle)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Zodiac & Moon Phase Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("✨ ", fontSize = 12.sp)
                        Text(
                            text = zodiac,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${moonPhase.iconSymbol} ", fontSize = 12.sp)
                        Text(
                            text = moonPhase.getTitle(language),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Occasions / Events List
            if (occasions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (language == AppLanguage.PERSIAN) "مناسبت‌های رسمی" else if (language == AppLanguage.PASHTO) "رسمي مناسبتونه" else if (language == AppLanguage.ARABIC) "المناسبات الرسمية" else "Official Occasions",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(6.dp))

                occasions.forEach { occasion ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = if (occasion.isHoliday) MaterialTheme.colorScheme.error.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = null,
                                tint = if (occasion.isHoliday) MaterialTheme.colorScheme.error else natureAccentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = occasion.getTitle(language),
                                fontSize = 13.sp,
                                fontWeight = if (occasion.isHoliday) FontWeight.Bold else FontWeight.Medium,
                                color = if (occasion.isHoliday) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // User Notes / Personal Reminders
            if (userNotes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (language == AppLanguage.PERSIAN) "یادداشت‌های شخصی" else if (language == AppLanguage.PASHTO) "شخصي یادښتونه" else if (language == AppLanguage.ARABIC) "الملاحظات الشخصية" else "Personal Notes",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))

                userNotes.forEach { note ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = note.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (note.description.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = note.description,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                }
                            }

                            IconButton(
                                onClick = { onDeleteNoteClick(note.id) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Note",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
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
private fun DetailDateRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }

        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
