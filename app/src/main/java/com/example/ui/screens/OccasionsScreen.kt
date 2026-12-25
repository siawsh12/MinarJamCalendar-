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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.calendar.CalendarData
import com.example.data.calendar.CalendarEvent
import com.example.data.calendar.CalendarType
import com.example.data.calendar.DigitStyle
import com.example.data.calendar.EventScope
import com.example.data.calendar.HolidayRegion
import com.example.data.calendar.toLocalizedDigits
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.viewmodel.CalendarViewModel

@Composable
fun OccasionsScreen(viewModel: CalendarViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val digitStyle by viewModel.digitStyle.collectAsState()
    val holidayRegion by viewModel.holidayRegion.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilterType by remember { mutableStateOf<CalendarType?>(null) }
    var selectedScopeFilter by remember { mutableStateOf<EventScope?>(null) }
    var holidaysOnlyFilter by remember { mutableStateOf(false) }

    val screenTitle = when (language) {
        AppLanguage.PERSIAN -> "مناسبت‌ها و رخصتی‌های رسمی"
        AppLanguage.PASHTO -> "مناسبتونه او رسمي رخصتۍ"
        AppLanguage.ARABIC -> "المناسبات والعطلات الرسمية"
        AppLanguage.ENGLISH -> "Holidays & Occasions"
    }

    val searchPlaceholder = when (language) {
        AppLanguage.PERSIAN -> "جستجو در مناسبت‌ها..."
        AppLanguage.PASHTO -> "په مناسبتونو کې لټون..."
        AppLanguage.ARABIC -> "البحث في المناسبات..."
        AppLanguage.ENGLISH -> "Search occasions..."
    }

    val holidaysOnlyLabel = when (language) {
        AppLanguage.PERSIAN -> "فقط رخصتی‌ها"
        AppLanguage.PASHTO -> "یوازې رخصتۍ"
        AppLanguage.ARABIC -> "العطلات فقط"
        AppLanguage.ENGLISH -> "Holidays Only"
    }

    val allLabel = when (language) {
        AppLanguage.PERSIAN -> "همه"
        AppLanguage.PASHTO -> "ټول"
        AppLanguage.ARABIC -> "الكل"
        AppLanguage.ENGLISH -> "All"
    }

    val filteredEvents = CalendarData.EVENTS_LIST.filter { event ->
        val matchesQuery = searchQuery.isBlank() ||
                event.titleFa.contains(searchQuery, ignoreCase = true) ||
                event.titlePs.contains(searchQuery, ignoreCase = true) ||
                event.titleAr.contains(searchQuery, ignoreCase = true) ||
                event.titleEn.contains(searchQuery, ignoreCase = true)

        val matchesType = selectedFilterType == null || event.calendarType == selectedFilterType
        val matchesScope = selectedScopeFilter == null || event.scope == selectedScopeFilter
        
        // Respect the selected holidayRegion unless user specifically selected a different scope filter
        val matchesRegion = if (selectedScopeFilter != null) true else event.isVisibleIn(holidayRegion)
        val isEventHoliday = event.isHolidayFor(holidayRegion)
        val matchesHoliday = !holidaysOnlyFilter || isEventHoliday

        matchesQuery && matchesType && matchesScope && matchesRegion && matchesHoliday
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = screenTitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            // Current Region Chip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
            ) {
                Text(
                    text = holidayRegion.getTitle(language),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search Field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(searchPlaceholder, fontSize = 13.sp) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("occasions_search_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Country / Scope Filter Chips Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedScopeFilter == null,
                onClick = { selectedScopeFilter = null },
                label = { Text(allLabel, fontSize = 11.sp) },
                modifier = Modifier.testTag("filter_scope_all")
            )

            EventScope.values().forEach { scope ->
                FilterChip(
                    selected = selectedScopeFilter == scope,
                    onClick = { selectedScopeFilter = if (selectedScopeFilter == scope) null else scope },
                    label = { Text(scope.getTitle(language), fontSize = 11.sp) },
                    modifier = Modifier.testTag("filter_scope_${scope.id}")
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Calendar Type & Holidays Only Chips Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = holidaysOnlyFilter,
                onClick = { holidaysOnlyFilter = !holidaysOnlyFilter },
                label = { Text(holidaysOnlyLabel, fontSize = 11.sp, fontWeight = if (holidaysOnlyFilter) FontWeight.Bold else FontWeight.Normal) },
                modifier = Modifier.testTag("filter_holidays_only")
            )

            CalendarType.values().forEach { cal ->
                FilterChip(
                    selected = selectedFilterType == cal,
                    onClick = { selectedFilterType = if (selectedFilterType == cal) null else cal },
                    label = { Text(cal.getTitle(language), fontSize = 11.sp) },
                    modifier = Modifier.testTag("filter_${cal.name}")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // List of Events
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("occasions_list")
        ) {
            items(filteredEvents) { event ->
                OccasionCard(
                    event = event,
                    language = language,
                    digitStyle = digitStyle,
                    holidayRegion = holidayRegion
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun OccasionCard(
    event: CalendarEvent,
    language: AppLanguage,
    digitStyle: DigitStyle,
    holidayRegion: HolidayRegion
) {
    val monthName = CalendarData.getMonthName(event.calendarType, event.month, language)
    val dayStr = event.day.toLocalizedDigits(digitStyle)
    val dateDisplay = "$dayStr $monthName"
    val isEventHoliday = event.isHolidayFor(holidayRegion)

    val icon = when (event.calendarType) {
        CalendarType.SOLAR -> Icons.Default.Brightness5
        CalendarType.LUNAR -> Icons.Default.NightsStay
        CalendarType.GREGORIAN -> Icons.Default.Public
    }

    val isDarkTheme = LocalIsDarkTheme.current
    val iconTint = when (event.calendarType) {
        CalendarType.SOLAR -> MaterialTheme.colorScheme.primary
        CalendarType.LUNAR -> if (isDarkTheme) Color(0xFF80DEEA) else Color(0xFF0277BD)
        CalendarType.GREGORIAN -> if (isDarkTheme) Color(0xFFA5D6A7) else Color(0xFF2E7D32)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isEventHoliday) MaterialTheme.colorScheme.error.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = event.calendarType.name,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = event.getTitle(language),
                        fontSize = 13.sp,
                        fontWeight = if (isEventHoliday) FontWeight.Bold else FontWeight.Medium,
                        color = if (isEventHoliday) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${event.calendarType.getTitle(language)} • $dateDisplay",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        // Scope pill
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = event.scope.getTitle(language),
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            if (isEventHoliday) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.error
                ) {
                    Text(
                        text = if (language == AppLanguage.PERSIAN) "رخصتی" else if (language == AppLanguage.PASHTO) "رخصتي" else if (language == AppLanguage.ARABIC) "عطلة" else "Holiday",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}
