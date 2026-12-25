package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.example.data.calendar.AppLanguage
import com.example.data.service.StartAppAdsHelper
import com.example.ui.components.HeaderBar
import com.example.ui.components.LiveAnnouncementBar
import com.example.ui.components.ThemeBackgroundDecorator
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.ConverterScreen
import com.example.ui.screens.OccasionsScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.viewmodel.CalendarViewModel

@Composable
fun MainApp(viewModel: CalendarViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val primaryCalendar by viewModel.primaryCalendar.collectAsState()
    val digitStyle by viewModel.digitStyle.collectAsState()
    val themePattern by viewModel.appThemePattern.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val isDeviceOnline by viewModel.isDeviceOnline.collectAsState()
    val isDarkTheme = LocalIsDarkTheme.current

    val context = LocalContext.current
    val activity = remember(context) { StartAppAdsHelper.findActivity(context) }

    var selectedTabIndex by remember { mutableIntStateOf(0) }

    fun selectTab(newIndex: Int) {
        if (newIndex != selectedTabIndex) {
            selectedTabIndex = newIndex
            if (newIndex in 1..3) {
                StartAppAdsHelper.maybeShowInterstitialOnNavigation(activity)
            }
        }
    }

    val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val tabCalendarLabel = when (language) {
        AppLanguage.PERSIAN -> "تقویم"
        AppLanguage.PASHTO -> "تقویم"
        AppLanguage.ARABIC -> "التقويم"
        AppLanguage.ENGLISH -> "Calendar"
    }

    val tabPrayerTimesLabel = when (language) {
        AppLanguage.PERSIAN -> "اوقات شرعی"
        AppLanguage.PASHTO -> "شرعي وختونه"
        AppLanguage.ARABIC -> "أوقات الصلاة"
        AppLanguage.ENGLISH -> "Prayer Times"
    }

    val tabConverterLabel = when (language) {
        AppLanguage.PERSIAN -> "مبدل تاریخ"
        AppLanguage.PASHTO -> "د نیټې بدلونکی"
        AppLanguage.ARABIC -> "محول التاريخ"
        AppLanguage.ENGLISH -> "Converter"
    }

    val tabOccasionsLabel = when (language) {
        AppLanguage.PERSIAN -> "مناسبت‌ها"
        AppLanguage.PASHTO -> "مناسبتونه"
        AppLanguage.ARABIC -> "المناسبات"
        AppLanguage.ENGLISH -> "Occasions"
    }

    val tabSettingsLabel = when (language) {
        AppLanguage.PERSIAN -> "تنظیمات"
        AppLanguage.PASHTO -> "تنظیمات"
        AppLanguage.ARABIC -> "الإعدادات"
        AppLanguage.ENGLISH -> "Settings"
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Scaffold(
            topBar = {
                Column {
                    HeaderBar(
                        currentLanguage = language,
                        primaryCalendar = primaryCalendar,
                        digitStyle = digitStyle,
                        isDarkTheme = isDarkTheme,
                        isDeviceOnline = isDeviceOnline,
                        onLanguageChange = { viewModel.setLanguage(it) },
                        onCalendarTypeChange = { viewModel.setPrimaryCalendar(it) },
                        onDigitStyleToggle = {
                            viewModel.setDigitStyle(
                                if (digitStyle == com.example.data.calendar.DigitStyle.EASTERN)
                                    com.example.data.calendar.DigitStyle.WESTERN
                                else com.example.data.calendar.DigitStyle.EASTERN
                            )
                        },
                        onThemeModeToggle = { viewModel.toggleLightDark(isDarkTheme) }
                    )
                    // Live Announcement & Message Ticker Bar ("نوار پیام")
                    LiveAnnouncementBar(viewModel = viewModel)
                }
            },
            bottomBar = {
                Column {
                    com.example.ui.components.SmartAdBanner(language = language)
                    NavigationBar(modifier = Modifier.testTag("bottom_nav_bar")) {
                    NavigationBarItem(
                        selected = selectedTabIndex == 0,
                        onClick = { selectTab(0) },
                        icon = { Icon(Icons.Default.CalendarMonth, contentDescription = tabCalendarLabel) },
                        label = { Text(tabCalendarLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_item_calendar")
                    )

                    NavigationBarItem(
                        selected = selectedTabIndex == 1,
                        onClick = { selectTab(1) },
                        icon = { Icon(Icons.Default.Mosque, contentDescription = tabPrayerTimesLabel) },
                        label = { Text(tabPrayerTimesLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_item_prayer")
                    )

                    NavigationBarItem(
                        selected = selectedTabIndex == 2,
                        onClick = { selectTab(2) },
                        icon = { Icon(Icons.Default.SwapVert, contentDescription = tabConverterLabel) },
                        label = { Text(tabConverterLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_item_converter")
                    )

                    NavigationBarItem(
                        selected = selectedTabIndex == 3,
                        onClick = { selectTab(3) },
                        icon = { Icon(Icons.Default.EventNote, contentDescription = tabOccasionsLabel) },
                        label = { Text(tabOccasionsLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_item_occasions")
                    )

                    NavigationBarItem(
                        selected = selectedTabIndex == 4,
                        onClick = { selectTab(4) },
                        icon = { Icon(Icons.Default.Settings, contentDescription = tabSettingsLabel) },
                        label = { Text(tabSettingsLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_item_settings")
                    )
                }
            }
        }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                ThemeBackgroundDecorator(
                    themePattern = themePattern,
                    solarMonth = selectedDate.jalaliDate.month
                )
                when (selectedTabIndex) {
                    0 -> CalendarScreen(viewModel = viewModel)
                    1 -> PrayerTimesScreen(viewModel = viewModel)
                    2 -> ConverterScreen(viewModel = viewModel)
                    3 -> OccasionsScreen(viewModel = viewModel)
                    4 -> SettingsScreen(viewModel = viewModel)
                }
            }
        }
    }
}
