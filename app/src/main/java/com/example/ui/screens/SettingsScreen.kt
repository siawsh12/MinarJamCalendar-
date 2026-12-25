package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import android.widget.Toast
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.OpenInBrowser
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
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material.icons.filled.ColorLens
import com.example.data.calendar.AppAppearanceMode
import com.example.data.calendar.AppThemePattern
import com.example.data.calendar.HolidayRegion
import com.example.data.calendar.SolarNamingVariant
import com.example.ui.theme.LocalIsDarkTheme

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
    val appearanceMode by viewModel.appearanceMode.collectAsState()
    val isDarkTheme = LocalIsDarkTheme.current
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

    val appearanceSettingLabel = when (language) {
        AppLanguage.PERSIAN -> "حالت زمینه برنامه (روشن / تیره)"
        AppLanguage.PASHTO -> "د شالید بڼه (روښانه / تیاره)"
        AppLanguage.ARABIC -> "مظهر التطبيق (فاتح / داكن)"
        AppLanguage.ENGLISH -> "Appearance Mode (Light / Dark)"
    }

    val appearanceHint = when (language) {
        AppLanguage.PERSIAN -> "حالت روشن (پس‌زمینه سفید و روشن) یا تیره (شب) را انتخاب کنید:"
        AppLanguage.PASHTO -> "روښانه (د ورځې) یا تیاره (د شپې) حالت وټاکئ:"
        AppLanguage.ARABIC -> "اختر الوضع الفاتح النهاري أو الوضع الداكن الليلي:"
        AppLanguage.ENGLISH -> "Choose bright Light mode, Dark mode, or follow system:"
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
                tint = MaterialTheme.colorScheme.primary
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

        // 0. Appearance Mode Card (Light / Dark / System)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                .testTag("settings_appearance_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Brightness4,
                        contentDescription = "Appearance Mode",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = appearanceSettingLabel,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = appearanceHint,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(10.dp))

                val modes = AppAppearanceMode.values()
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    modes.forEachIndexed { index, mode ->
                        SegmentedButton(
                            selected = appearanceMode == mode,
                            onClick = { viewModel.setAppearanceMode(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                            modifier = Modifier.testTag("appearance_mode_${mode.code.lowercase()}_btn")
                        ) {
                            Text(
                                text = mode.getTitle(language),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 1. Language Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                .testTag("settings_language_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Lang",
                        tint = MaterialTheme.colorScheme.primary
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
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                .testTag("settings_calendar_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Cal",
                        tint = MaterialTheme.colorScheme.primary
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
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                .testTag("settings_solar_naming_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Brightness5,
                        contentDescription = "Solar Naming",
                        tint = MaterialTheme.colorScheme.primary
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
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                .testTag("settings_holiday_region_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Holidays Region",
                        tint = MaterialTheme.colorScheme.primary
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
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                .testTag("settings_digit_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Numbers,
                        contentDescription = "Digit",
                        tint = MaterialTheme.colorScheme.primary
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
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                .testTag("settings_hijri_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                            tint = MaterialTheme.colorScheme.primary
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
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                .testTag("settings_theme_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ColorLens,
                        contentDescription = "Theme",
                        tint = MaterialTheme.colorScheme.primary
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
                            color = if (appThemePattern == pat) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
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
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                .testTag("fullscreen_settings_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                            tint = MaterialTheme.colorScheme.primary,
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
                            checkedThumbColor = MaterialTheme.colorScheme.primary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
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
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                .testTag("notification_drawer_settings_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                            tint = MaterialTheme.colorScheme.primary,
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
                            checkedThumbColor = MaterialTheme.colorScheme.primary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "نمایش روزانه یک تاریخ و پیام حکمت‌آموز یا حدیث شریف با پس‌زمینه رنگی زیبا در کشوی اعلانات گوشی.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    lineHeight = 16.sp
                )

                if (isDrawerNotificationEnabled) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFD54F).copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    androidx.compose.ui.graphics.Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF0D5C46),
                                            Color(0xFF0E6E6A),
                                            Color(0xFF15436B)
                                        )
                                    )
                                )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                val notifContent = remember(
                                    isDrawerNotificationEnabled,
                                    holidayRegion,
                                    primaryCalendar,
                                    solarNamingVariant,
                                    digitStyle,
                                    language
                                ) {
                                    DailyNotificationHelper.getNotificationContent(contextForNotification)
                                }
                                Text(
                                    text = "پیش‌نمایش اعلان در کشوی اعلانات:",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB2DFDB)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    color = Color(0xFFFFD54F).copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(0.8.dp, Color(0xFFFFD54F).copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = notifContent.first,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFFE082),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = notifContent.second,
                                    fontSize = 11.5.sp,
                                    color = Color.White,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            viewModel.refreshDrawerNotification()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("بروزرسانی اعلان در کشو", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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

        // Public App Download & Web Sharing Card (Connected to Central Minar Jam Server)
        val appDownloadUrl by viewModel.appDownloadUrl.collectAsState()
        val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
        val settingsContext = androidx.compose.ui.platform.LocalContext.current

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    if (isDarkTheme) Color(0xFF00E676).copy(alpha = 0.5f) else Color(0xFF2E7D32).copy(alpha = 0.45f),
                    RoundedCornerShape(20.dp)
                ),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDarkTheme) Color(0xFF0C2420) else Color(0xFFEAF7EF)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            val downloadAccent = if (isDarkTheme) Color(0xFF00E676) else Color(0xFF1B7F46)
            val downloadLinkColor = if (isDarkTheme) Color(0xFF80D8FF) else Color(0xFF01579B)
            val downloadTitleColor = if (isDarkTheme) Color.White else Color(0xFF0D2818)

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
                            imageVector = Icons.Default.CloudDownload,
                            contentDescription = null,
                            tint = downloadAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "لینک دانلود و اشتراک‌گذاری برنامه",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = downloadTitleColor
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = downloadAccent.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "سرور ابری منار جام",
                            color = downloadAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "کاربران می‌توانند با جستجو یا کلیک روی این لینک، فایل اپلیکیشن تقویم منار جام را مستقیماً دانلود و روی گوشی خود نصب کنند:",
                    fontSize = 11.5.sp,
                    color = downloadTitleColor.copy(alpha = 0.8f),
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDarkTheme) Color(0xFF061714) else Color(0xFFFFFFFF),
                    border = if (isDarkTheme) null else androidx.compose.foundation.BorderStroke(0.8.dp, Color(0xFFB7DFC5))
                ) {
                    Text(
                        text = appDownloadUrl,
                        fontSize = 12.sp,
                        color = downloadLinkColor,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(appDownloadUrl))
                            Toast.makeText(settingsContext, "✅ لینک دانلود با موفقیت کپی شد", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A847), contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("کپی لینک", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "📅 تقویم هوشمند منار جام (شمسی، قمری و میلادی همراه با اوقات شرعی دقیق)\n\nجهت دانلود و نصب اپلیکیشن روی لینک زیر بزنید:\n$appDownloadUrl"
                                )
                            }
                            settingsContext.startActivity(Intent.createChooser(shareIntent, "اشتراک‌گذاری لینک دانلود تقویم منار جام"))
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = downloadAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ارسال به دوستان", fontSize = 11.sp, color = downloadAccent)
                    }

                    OutlinedButton(
                        onClick = {
                            try {
                                var target = appDownloadUrl.trim()
                                if (!target.startsWith("http://") && !target.startsWith("https://")) {
                                    target = "https://$target"
                                }
                                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(target))
                                settingsContext.startActivity(browserIntent)
                            } catch (e: Exception) {
                                Toast.makeText(settingsContext, "خطا: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.8f)
                    ) {
                        Icon(Icons.Default.OpenInBrowser, contentDescription = null, tint = downloadLinkColor, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("دانلود", fontSize = 11.sp, color = downloadLinkColor)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Admin Management Access Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(20.dp))
                .testTag("admin_panel_access_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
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
                            tint = MaterialTheme.colorScheme.primary,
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
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_admin_panel_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ورود به پنل مدیریت تقویم",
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
            com.example.ui.components.LocalAdCompactBanner(
                title = adTitleText,
                description = adDescText,
                whatsappNumber = whatsappNumber
            )
            Spacer(modifier = Modifier.height(10.dp))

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
