package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.calendar.CalendarConverter
import com.example.ui.components.AddEventDialog
import com.example.ui.components.CalendarGrid
import com.example.ui.components.DayDetailCard
import com.example.ui.components.TodayHeroCard
import com.example.ui.viewmodel.CalendarViewModel

@Composable
fun CalendarScreen(viewModel: CalendarViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val primaryCalendar by viewModel.primaryCalendar.collectAsState()
    val solarNamingVariant by viewModel.solarNamingVariant.collectAsState()
    val digitStyle by viewModel.digitStyle.collectAsState()
    val todayDate by viewModel.todayTripleDate.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val viewYear by viewModel.viewYear.collectAsState()
    val viewMonth by viewModel.viewMonth.collectAsState()
    val selectedDateNotes by viewModel.selectedDateNotes.collectAsState()
    val allUserNotes by viewModel.allUserNotes.collectAsState()
    val appThemePattern by viewModel.appThemePattern.collectAsState()
    val nextPrayerInfo by viewModel.nextPrayerInfo.collectAsState()
    val holidayRegion by viewModel.holidayRegion.collectAsState()
    val hijriOffset by viewModel.hijriOffset.collectAsState()

    var showAddNoteDialog by remember { mutableStateOf(false) }

    // Performance optimization: Cache month grid calculation so it does not recompute on every recomposition
    val monthDays = remember(primaryCalendar, viewYear, viewMonth, hijriOffset) {
        viewModel.generateMonthGridDays()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Today Hero Banner
        TodayHeroCard(
            todayDate = todayDate,
            selectedDate = selectedDate,
            language = language,
            digitStyle = digitStyle,
            solarNamingVariant = solarNamingVariant,
            holidayRegion = holidayRegion,
            nextPrayerInfo = nextPrayerInfo,
            onJumpToToday = { viewModel.jumpToToday() }
        )

        // Main Month Grid
        CalendarGrid(
            primaryCalendar = primaryCalendar,
            viewYear = viewYear,
            viewMonth = viewMonth,
            monthDays = monthDays,
            selectedDate = selectedDate,
            todayDate = todayDate,
            userNotes = allUserNotes,
            language = language,
            digitStyle = digitStyle,
            solarNamingVariant = solarNamingVariant,
            themePattern = appThemePattern,
            holidayRegion = holidayRegion,
            onNavigateMonth = { delta -> viewModel.navigateMonth(delta) },
            onSelectDate = { date -> viewModel.selectDate(date) }
        )

        // Day Details & Notes
        DayDetailCard(
            selectedDate = selectedDate,
            userNotes = selectedDateNotes,
            language = language,
            digitStyle = digitStyle,
            solarNamingVariant = solarNamingVariant,
            holidayRegion = holidayRegion,
            onAddNoteClick = { showAddNoteDialog = true },
            onDeleteNoteClick = { id -> viewModel.deleteNote(id) }
        )

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showAddNoteDialog) {
        AddEventDialog(
            language = language,
            onDismiss = { showAddNoteDialog = false },
            onConfirm = { title, desc, isHoliday ->
                viewModel.addNote(title, desc, "NOTE", isHoliday)
            }
        )
    }
}
