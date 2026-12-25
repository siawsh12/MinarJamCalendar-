package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.calendar.CalendarType
import com.example.data.calendar.DigitStyle
import com.example.data.calendar.HijriCalendarHelper
import com.example.data.calendar.HijriDate
import com.example.data.calendar.JalaliCalendarHelper
import com.example.data.calendar.JalaliDate
import com.example.data.calendar.TripleDate
import com.example.data.calendar.toLocalizedDigits
import com.example.ui.theme.DarkPrimary
import com.example.ui.viewmodel.CalendarViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConverterScreen(viewModel: CalendarViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val digitStyle by viewModel.digitStyle.collectAsState()
    val hijriOffset by viewModel.hijriOffset.collectAsState()
    val holidayRegion by viewModel.holidayRegion.collectAsState()

    var inputType by remember { mutableStateOf(CalendarType.SOLAR) }

    val todayTriple = viewModel.todayTripleDate.value

    var inputYear by remember(inputType) {
        mutableStateOf(
            when (inputType) {
                CalendarType.SOLAR -> todayTriple.jalaliDate.year
                CalendarType.LUNAR -> todayTriple.hijriDate.year
                CalendarType.GREGORIAN -> todayTriple.gregorianDate.year
            }
        )
    }

    var inputMonth by remember(inputType) {
        mutableStateOf(
            when (inputType) {
                CalendarType.SOLAR -> todayTriple.jalaliDate.month
                CalendarType.LUNAR -> todayTriple.hijriDate.month
                CalendarType.GREGORIAN -> todayTriple.gregorianDate.monthValue
            }
        )
    }

    var inputDay by remember(inputType) {
        mutableStateOf(
            when (inputType) {
                CalendarType.SOLAR -> todayTriple.jalaliDate.day
                CalendarType.LUNAR -> todayTriple.hijriDate.day
                CalendarType.GREGORIAN -> todayTriple.gregorianDate.dayOfMonth
            }
        )
    }

    // Convert result
    val convertedTripleDate: TripleDate = remember(inputType, inputYear, inputMonth, inputDay, hijriOffset) {
        try {
            when (inputType) {
                CalendarType.SOLAR -> CalendarConverter.fromJalali(inputYear, inputMonth, inputDay, hijriOffset)
                CalendarType.LUNAR -> CalendarConverter.fromHijri(inputYear, inputMonth, inputDay, hijriOffset)
                CalendarType.GREGORIAN -> CalendarConverter.fromGregorian(LocalDate.of(inputYear, inputMonth, inputDay), hijriOffset)
            }
        } catch (e: Exception) {
            todayTriple
        }
    }

    val titleText = when (language) {
        AppLanguage.PERSIAN -> "مبدل پیشرفته تاریخ"
        AppLanguage.PASHTO -> "د نیټې پرمختللی بدلونکی"
        AppLanguage.ARABIC -> "محول التواريخ المتقدم"
        AppLanguage.ENGLISH -> "Advanced Date Converter"
    }

    val selectSourceTypeLabel = when (language) {
        AppLanguage.PERSIAN -> "تقویم مبدأ"
        AppLanguage.PASHTO -> "مبدأ تقویم"
        AppLanguage.ARABIC -> "التقويم المصدر"
        AppLanguage.ENGLISH -> "Source Calendar"
    }

    val yearLabel = when (language) {
        AppLanguage.PERSIAN -> "سال"
        AppLanguage.PASHTO -> "کال"
        AppLanguage.ARABIC -> "السنة"
        AppLanguage.ENGLISH -> "Year"
    }

    val monthLabel = when (language) {
        AppLanguage.PERSIAN -> "ماه"
        AppLanguage.PASHTO -> "میاشت"
        AppLanguage.ARABIC -> "الشهر"
        AppLanguage.ENGLISH -> "Month"
    }

    val dayLabel = when (language) {
        AppLanguage.PERSIAN -> "روز"
        AppLanguage.PASHTO -> "ورځ"
        AppLanguage.ARABIC -> "اليوم"
        AppLanguage.ENGLISH -> "Day"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Top Card - Inputs
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("converter_input_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.SwapVert,
                        contentDescription = "Convert",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = selectSourceTypeLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Source Calendar Type Selector
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    CalendarType.values().forEachIndexed { index, type ->
                        SegmentedButton(
                            selected = inputType == type,
                            onClick = { inputType = type },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = 3),
                            modifier = Modifier.testTag("seg_btn_${type.name}")
                        ) {
                            Text(
                                text = type.getTitle(language),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Inputs Row: Year, Month, Day
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Day Selector (1..31)
                    var dayExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = dayExpanded,
                        onExpandedChange = { dayExpanded = !dayExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = inputDay.toLocalizedDigits(digitStyle),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(dayLabel, fontSize = 11.sp) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dayExpanded) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .menuAnchor()
                                .testTag("converter_day_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = dayExpanded,
                            onDismissRequest = { dayExpanded = false }
                        ) {
                            for (d in 1..31) {
                                DropdownMenuItem(
                                    text = { Text(d.toLocalizedDigits(digitStyle)) },
                                    onClick = {
                                        inputDay = d
                                        dayExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Month Selector (1..12)
                    var monthExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = monthExpanded,
                        onExpandedChange = { monthExpanded = !monthExpanded },
                        modifier = Modifier.weight(1.5f)
                    ) {
                        OutlinedTextField(
                            value = CalendarData.getMonthName(inputType, inputMonth, language),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(monthLabel, fontSize = 11.sp) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthExpanded) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .menuAnchor()
                                .testTag("converter_month_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = monthExpanded,
                            onDismissRequest = { monthExpanded = false }
                        ) {
                            for (m in 1..12) {
                                DropdownMenuItem(
                                    text = { Text(CalendarData.getMonthName(inputType, m, language)) },
                                    onClick = {
                                        inputMonth = m
                                        monthExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Year Input Field
                    OutlinedTextField(
                        value = inputYear.toLocalizedDigits(digitStyle),
                        onValueChange = { str ->
                            val clean = str.filter { it.isDigit() }
                            if (clean.length <= 4) {
                                clean.toIntOrNull()?.let { inputYear = it }
                            }
                        },
                        label = { Text(yearLabel, fontSize = 11.sp) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("converter_year_input")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Conversion Result Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("converter_result_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "✨ ${convertedTripleDate.getFullWeekdayName(language)}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Solar Hijri Output
                ConvertedOutputTile(
                    icon = Icons.Default.Brightness5,
                    iconTint = DarkPrimary,
                    label = CalendarType.SOLAR.getTitle(language),
                    valueText = convertedTripleDate.getFormattedSolar(language, digitStyle)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Lunar Hijri Output
                ConvertedOutputTile(
                    icon = Icons.Default.NightsStay,
                    iconTint = Color(0xFF0288D1),
                    label = CalendarType.LUNAR.getTitle(language),
                    valueText = convertedTripleDate.getFormattedHijri(language, digitStyle)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Gregorian Output
                ConvertedOutputTile(
                    icon = Icons.Default.Public,
                    iconTint = Color(0xFF388E3C),
                    label = CalendarType.GREGORIAN.getTitle(language),
                    valueText = convertedTripleDate.getFormattedGregorian(language, digitStyle)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Extra Info (Zodiac, Moon Phase, Occasions)
                val zodiac = CalendarData.getZodiacSign(convertedTripleDate.jalaliDate.month, language)
                val moonPhase = convertedTripleDate.getMoonPhase()
                val occasions = CalendarConverter.getOccasionsForDate(convertedTripleDate, holidayRegion)

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "✨ $zodiac",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${moonPhase.iconSymbol} ${moonPhase.getTitle(language)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        if (occasions.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "📌 " + occasions.joinToString(" • ") { it.getTitle(language) },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConvertedOutputTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    label: String,
    valueText: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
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
                text = valueText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
