package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import com.example.data.service.DailyNotificationHelper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.calendar.AppLanguage
import com.example.data.calendar.CalendarType
import com.example.data.calendar.DigitStyle
import com.example.data.calendar.toLocalizedDigits
import com.example.ui.viewmodel.CalendarViewModel

import androidx.compose.foundation.border
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material.icons.filled.ColorLens
import com.example.data.calendar.AppThemePattern
import com.example.data.calendar.HolidayRegion
import com.example.data.calendar.SolarNamingVariant
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DarkPrimary
import com.example.ui.theme.DarkSurface

import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.ui.components.AdminAuthDialog
import com.example.ui.components.AdminPanelDialog
import com.example.ui.components.StoryPromoCard
import com.example.ui.components.StoryPromoDialog

@Composable
fun SettingsScreen(viewModel: CalendarViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val primaryCalendar by viewModel.primaryCalendar.collectAsState()
    val solarNamingVariant by viewModel.solarNamingVariant.collectAsState()
    val digitStyle by viewModel.digitStyle.collectAsState()
    val hijriOffset by viewModel.hijriOffset.collectAsState()
    val appThemePattern by viewModel.appThemePattern.collectAsState()
    val holidayRegion by viewModel.holidayRegion.collectAsState()
    val isDrawerNotificationEnabled by viewModel.isDrawerNotificationEnabled.collectAsState()
    val isFullScreenEnabled by viewModel.isFullScreenEnabled.collectAsState()

    // Ads State
    val localAdEnabled by viewModel.localAdEnabled.collectAsState()
    val devName by viewModel.developerName.collectAsState()
    val whatsappNumber by viewModel.whatsappNumber.collectAsState()
    val emailAddress by viewModel.contactEmail.collectAsState()
    val adTitleText by viewModel.localAdTitle.collectAsState()
    val adDescText by viewModel.localAdDescription.collectAsState()

    val startIoEnabled by viewModel.startIoEnabled.collectAsState()
    val startIoAppId by viewModel.startIoAppId.collectAsState()

    val adMobEnabled by viewModel.adMobEnabled.collectAsState()
    val adMobBannerId by viewModel.adMobBannerId.collectAsState()

    // Admin Dialog State
    var showAuthDialog by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }
    var showStoryPromoDialog by remember { mutableStateOf(false) }

    if (showAuthDialog) {
        AdminAuthDialog(
            viewModel = viewModel,
            onDismiss = { showAuthDialog = false },
            onAuthenticated = {
                showAuthDialog = false
                showAdminPanel = true
            }
        )
    }

    if (showAdminPanel) {
        AdminPanelDialog(
            viewModel = viewModel,
            onDismiss = { showAdminPanel = false }
        )
    }

    if (showStoryPromoDialog) {
        StoryPromoDialog(
            onDismissRequest = { showStoryPromoDialog = false }
        )
    }

    val titleText = when (language) {
        AppLanguage.PERSIAN -> "تنظیمات برنامه"
        AppLanguage.PASHTO -> "د اپلیکیشن تنظیمات"
        AppLanguage.ARABIC -> "إعدادات التطبيق"
        AppLanguage.ENGLISH -> "App Settings"
    }

    val languageSettingLabel = when (language) {
        AppLanguage.PERSIAN -> "زبان برنامه (Language)"
        AppLanguage.PASHTO -> "د پروګرام ژبه"
        AppLanguage.ARABIC -> "لغة التطبيق"
        AppLanguage.ENGLISH -> "App Language"
    }

    val calendarSettingLabel = when (language) {
        AppLanguage.PERSIAN -> "تقویم پیش‌فرض اصلی"
        AppLanguage.PASHTO -> "اصلي ډیفالټ تقویم"
        AppLanguage.ARABIC -> "التقويم الرئيسي الافتراضي"
        AppLanguage.ENGLISH -> "Default Main Calendar"
    }

    val solarNamingLabel = when (language) {
        AppLanguage.PERSIAN -> "گویش و نام ماه‌های شمسی (افغانستان / ایران)"
        AppLanguage.PASHTO -> "د لمریزو میاشتو نومونه (افغانستان / ایران)"
        AppLanguage.ARABIC -> "تسمية أشهُر التقويم الشمسي (أفغانستان / إيران)"
        AppLanguage.ENGLISH -> "Solar Hijri Month Names (Afghan / Iranian)"
    }

    val digitSettingLabel = when (language) {
        AppLanguage.PERSIAN -> "شیوه نمایش ارقام و اعداد"
        AppLanguage.PASHTO -> "د ارقامو او عددونو بڼه"
        AppLanguage.ARABIC -> "نمط عرض الأرقام"
        AppLanguage.ENGLISH -> "Number Digit Style"
    }

    val hijriOffsetLabel = when (language) {
        AppLanguage.PERSIAN -> "تنظیم اختلاف روز ماه قمری (روئیت هلال)"
        AppLanguage.PASHTO -> "د قمري میاشتې د بېل والي تنظیم"
        AppLanguage.ARABIC -> "تعديل تقويم أهلة الشهور القمریة"
        AppLanguage.ENGLISH -> "Lunar Hijri Day Offset"
    }

    val themeSettingLabel = when (language) {
        AppLanguage.PERSIAN -> "طرح گل، تذهیب و رنگ پس‌زمینه"
        AppLanguage.PASHTO -> "د شالید د ګلانو او تذهیب بڼه"
        AppLanguage.ARABIC -> "زخرفة وتصميم خلفية التطبيق"
        AppLanguage.ENGLISH -> "Background Theme & Illumination"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                tint = DarkPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = titleText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 1. Language Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkOutline, RoundedCornerShape(20.dp))
                .testTag("settings_language_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Lang",
                        tint = DarkPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = languageSettingLabel,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                AppLanguage.values().forEach { lang ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.setLanguage(lang) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = language == lang,
                            onClick = { viewModel.setLanguage(lang) },
                            modifier = Modifier.testTag("radio_lang_${lang.code}")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${lang.nativeName} (${lang.displayName})",
                            fontSize = 14.sp,
                            fontWeight = if (language == lang) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 2. Primary Calendar System Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkOutline, RoundedCornerShape(20.dp))
                .testTag("settings_calendar_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Cal",
                        tint = DarkPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = calendarSettingLabel,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                CalendarType.values().forEach { cal ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.setPrimaryCalendar(cal) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = primaryCalendar == cal,
                            onClick = { viewModel.setPrimaryCalendar(cal) },
                            modifier = Modifier.testTag("radio_cal_${cal.name}")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = cal.getTitle(language),
                            fontSize = 14.sp,
                            fontWeight = if (primaryCalendar == cal) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. Solar Hijri Month Naming Variant Card (Afghan vs Iranian Dialects)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkOutline, RoundedCornerShape(20.dp))
                .testTag("settings_solar_naming_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Brightness5,
                        contentDescription = "Solar Naming",
                        tint = DarkPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = solarNamingLabel,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                SolarNamingVariant.values().forEach { variant ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.setSolarNamingVariant(variant) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = solarNamingVariant == variant,
                            onClick = { viewModel.setSolarNamingVariant(variant) },
                            modifier = Modifier.testTag("radio_naming_${variant.name}")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = variant.getTitle(language),
                                fontSize = 14.sp,
                                fontWeight = if (solarNamingVariant == variant) FontWeight.Bold else FontWeight.Normal
                            )
                            Text(
                                text = when(variant) {
                                    SolarNamingVariant.AFGHAN -> "حمل، ثور، جوزا، سرطان..."
                                    SolarNamingVariant.IRANIAN -> "فروردین، اردیبهشت، خرداد..."
                                    SolarNamingVariant.PASHTO -> "وری، غویی، نژدی، چنگاښ..."
                                    SolarNamingVariant.COMBINED -> "حمل / فروردین (ترکیبی)"
                                },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3.5. Official Holiday Region Card (افغانستان بدون تعطیلات ایران)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkOutline, RoundedCornerShape(20.dp))
                .testTag("settings_holiday_region_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Holidays Region",
                        tint = DarkPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (language == AppLanguage.PERSIAN) "منطقه مناسبت‌ها و رخصتی‌های رسمی" else if (language == AppLanguage.PASHTO) "د رخصتیو او مناسبتونو سیمه" else "Official Holidays & Region",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                HolidayRegion.values().forEach { region ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.setHolidayRegion(region) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = holidayRegion == region,
                            onClick = { viewModel.setHolidayRegion(region) },
                            modifier = Modifier.testTag("radio_region_${region.id}")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = region.getTitle(language),
                                fontSize = 14.sp,
                                fontWeight = if (holidayRegion == region) FontWeight.Bold else FontWeight.Normal
                            )
                            Text(
                                text = when (region) {
                                    HolidayRegion.AFGHANISTAN -> if (language == AppLanguage.PERSIAN) "فقط رخصتی‌های ملی و اسلامی افغانستان (بدون روزهای تعطیل ایران)" else "Only Afghanistan Official Public Holidays (No Iran holidays)"
                                    HolidayRegion.IRAN -> if (language == AppLanguage.PERSIAN) "تعطیلات و مناسبت‌های تقویم رسمی ایران" else "Official Iran Holidays"
                                    HolidayRegion.ALL -> if (language == AppLanguage.PERSIAN) "نمایش تمام مناسبت‌های افغانستان، ایران و بین‌المللی" else "All Occasions"
                                },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 4. Digit Style Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkOutline, RoundedCornerShape(20.dp))
                .testTag("settings_digit_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Numbers,
                        contentDescription = "Digit",
                        tint = DarkPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = digitSettingLabel,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = digitStyle == DigitStyle.EASTERN,
                        onClick = { viewModel.setDigitStyle(DigitStyle.EASTERN) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("digit_eastern_btn")
                    ) {
                        Text("مشرقی (۱۲۳)", fontWeight = FontWeight.Bold)
                    }

                    SegmentedButton(
                        selected = digitStyle == DigitStyle.WESTERN,
                        onClick = { viewModel.setDigitStyle(DigitStyle.WESTERN) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("digit_western_btn")
                    ) {
                        Text("Western (123)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 5. Hijri Offset Adjustment
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkOutline, RoundedCornerShape(20.dp))
                .testTag("settings_hijri_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.NightsStay,
                            contentDescription = "Hijri Offset",
                            tint = DarkPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = hijriOffsetLabel,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${if (hijriOffset > 0) "+$hijriOffset" else "$hijriOffset"} ${if (language == AppLanguage.PERSIAN) "روز" else "Days"}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Slider(
                    value = hijriOffset.toFloat(),
                    onValueChange = { viewModel.setHijriOffset(it.toInt()) },
                    valueRange = -2f..2f,
                    steps = 3,
                    modifier = Modifier.testTag("hijri_offset_slider")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 6. Background Theme Pattern Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkOutline, RoundedCornerShape(20.dp))
                .testTag("settings_theme_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ColorLens,
                        contentDescription = "Theme",
                        tint = DarkPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = themeSettingLabel,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                AppThemePattern.values().forEach { pat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.setAppThemePattern(pat) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = appThemePattern == pat,
                            onClick = { viewModel.setAppThemePattern(pat) },
                            modifier = Modifier.testTag("radio_theme_${pat.code}")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = pat.getTitle(language),
                            fontSize = 13.sp,
                            fontWeight = if (appThemePattern == pat) FontWeight.Bold else FontWeight.Normal,
                            color = if (appThemePattern == pat) DarkPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Fullscreen Mode Card (Hide system status bar: clock, battery)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkOutline, RoundedCornerShape(20.dp))
                .testTag("fullscreen_settings_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Fullscreen,
                            contentDescription = "Fullscreen",
                            tint = DarkPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "حالت تمام‌صفحه تقویم",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Switch(
                        checked = isFullScreenEnabled,
                        onCheckedChange = { viewModel.setFullScreenEnabled(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkPrimary,
                            checkedTrackColor = DarkPrimary.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.testTag("fullscreen_switch")
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "با فعال بودن این گزینه، تقویم به صورت تمام‌صفحه باز شده و نوار وضعیت بالای گوشی شامل ساعت، درصد باتری و اعلان‌ها کاملاً مخفی می‌شود.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Daily Notification Drawer Card
        val contextForNotification = androidx.compose.ui.platform.LocalContext.current
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkOutline, RoundedCornerShape(20.dp))
                .testTag("notification_drawer_settings_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = "Notifications",
                            tint = DarkPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "پیام روزانه در کشوی اعلانات",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Switch(
                        checked = isDrawerNotificationEnabled,
                        onCheckedChange = { viewModel.setDrawerNotificationEnabled(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkPrimary,
                            checkedTrackColor = DarkPrimary.copy(alpha = 0.3f)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "نمایش روزانه تاریخ شمسی، قمری و یک پیام حکمت‌آموز یا حدیث شریف در کشوی اعلانات نوار وضعیت گوشی به صورت مداوم.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    lineHeight = 16.sp
                )

                if (isDrawerNotificationEnabled) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkBackground),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            val notifContent = remember(isDrawerNotificationEnabled, holidayRegion) {
                                DailyNotificationHelper.getNotificationContent(contextForNotification)
                            }
                            Text(
                                text = "پیش‌نمایش کامل اعلان در کشوی اعلانات:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = notifContent.second,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            viewModel.refreshDrawerNotification()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkPrimary.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = DarkPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("بروزرسانی اعلان در کشو", color = DarkPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Social Media Story Advertising Poster Card
        StoryPromoCard(
            onOpenDialog = { showStoryPromoDialog = true }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Admin Management Access Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkPrimary, RoundedCornerShape(20.dp))
                .testTag("admin_panel_access_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkPrimary.copy(alpha = 0.1f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin",
                            tint = DarkPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "مدیریت برنامه و تبلیغات (ادمن)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "تنظیم و مدیریت بنرهای تبلیغات محلی، اطلاعات تماس و شناسه تبلیغات گوگل (AdMob)، همراه با تغییر رمز عبور مدیریت.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { showAuthDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_admin_panel_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = androidx.compose.ui.graphics.Color(0xFF381E72)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ورود به پنل مدیریت تقویم",
                        color = androidx.compose.ui.graphics.Color(0xFF381E72),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 6. About Developer & Local / Google Advertising Card
        val context = androidx.compose.ui.platform.LocalContext.current

        if (localAdEnabled) {
            DeveloperAndAdContactCard(
                language = language,
                devName = devName,
                whatsappNumber = whatsappNumber,
                emailAddress = emailAddress,
                adTitleText = adTitleText,
                adDescText = adDescText,
                onWhatsAppClick = {
                    val cleanPhone = whatsappNumber.replace("+", "").replace(" ", "")
                    val url = "https://api.whatsapp.com/send?phone=$cleanPhone"
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(intent)
                },
                onEmailClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:$emailAddress")
                        putExtra(Intent.EXTRA_SUBJECT, "سفارش تبلیغات در اپلیکیشن تقویم منار جام")
                    }
                    context.startActivity(intent)
                },
                onAdminClick = { showAuthDialog = true }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (startIoEnabled) {
            StartIoAdBannerCard(
                language = language,
                appId = startIoAppId
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (adMobEnabled) {
            GoogleAdMobPlaceholderCard(
                language = language,
                bannerUnitId = adMobBannerId
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
