package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.calendar.AppLanguage
import com.example.data.calendar.PrayerTimes
import com.example.data.calendar.PrayerTimesHelper
import com.example.data.calendar.toLocalizedDigits
import com.example.data.service.CalculationMethod
import com.example.data.service.JuristicMethod
import com.example.data.service.NextPrayerInfo
import com.example.data.service.UserLocation
import com.example.ui.components.AdminAuthDialog
import com.example.ui.components.AdminPanelDialog
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.viewmodel.CalendarViewModel
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayerTimesScreen(viewModel: CalendarViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val digitStyle by viewModel.digitStyle.collectAsState()
    val solarNamingVariant by viewModel.solarNamingVariant.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()

    // Location & Prayer Service States
    val userLocation by viewModel.userLocation.collectAsState()
    val prayerTimes by viewModel.prayerTimes.collectAsState()
    val nextPrayerInfo by viewModel.nextPrayerInfo.collectAsState()
    val isDetectingLocation by viewModel.isDetectingLocation.collectAsState()
    val isOnlineSyncing by viewModel.isOnlineSyncing.collectAsState()
    val locationStatusMessage by viewModel.locationStatusMessage.collectAsState()
    val calculationMethod by viewModel.calculationMethod.collectAsState()
    val juristicMethod by viewModel.juristicMethod.collectAsState()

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

    // Dialog & UI Toggle States
    var showAuthDialog by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }
    var showSettingsExpand by remember { mutableStateOf(false) }

    val context = LocalContext.current

    // Location Permission Launcher
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        // Always attempt detection: uses GPS/Network if granted, or falls back to IP geolocation if denied
        viewModel.detectUserLocation(context)
    }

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

    val screenTitle = when (language) {
        AppLanguage.PERSIAN -> "اوقات شرعی و اذان بر اساس موقعیت"
        AppLanguage.PASHTO -> "د موقعیت پر بنسټ شرعي وختونه او اذان"
        AppLanguage.ARABIC -> "أوقات الصلاة والأذان حسب موقعك"
        AppLanguage.ENGLISH -> "Prayer Times by Location"
    }

    val selectCityLabel = when (language) {
        AppLanguage.PERSIAN -> "شهرهای افغانستان (انتخاب سریع):"
        AppLanguage.PASHTO -> "د افغانستان ښارونه (چټک انتخاب):"
        AppLanguage.ARABIC -> "مدن أفغانستان (اختيار سريع):"
        AppLanguage.ENGLISH -> "Afghan Cities (Quick Select):"
    }

    val isDarkTheme = LocalIsDarkTheme.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("prayer_times_screen")
    ) {
        // Top Header Title & Admin Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Mosque,
                    contentDescription = "Mosque",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = screenTitle,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${selectedDate.getFullWeekdayName(language)} - ${selectedDate.getFormattedSolar(language, digitStyle, solarNamingVariant)}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }

            // Admin Management Button
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showAuthDialog = true }
                    .testTag("admin_button_top")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = when (language) {
                            AppLanguage.PERSIAN -> "مدیریت"
                            AppLanguage.PASHTO -> "اداره"
                            AppLanguage.ARABIC -> "الإدارة"
                            AppLanguage.ENGLISH -> "Admin"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Status Message Notification Banner
        locationStatusMessage?.let { msg ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Info",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = msg,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                    IconButton(
                        onClick = { viewModel.clearLocationStatusMessage() },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss",
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Live Next Prayer Countdown Hero Card
        NextPrayerHeroCard(
            nextPrayerInfo = nextPrayerInfo,
            digitStyle = digitStyle,
            language = language
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Location Detection & Controls Card
        UserLocationCard(
            userLocation = userLocation,
            isDetectingLocation = isDetectingLocation,
            isOnlineSyncing = isOnlineSyncing,
            showSettingsExpand = showSettingsExpand,
            language = language,
            onDetectLocation = {
                val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                if (hasFine || hasCoarse) {
                    viewModel.detectUserLocation(context)
                } else {
                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },
            onSyncOnline = { viewModel.fetchOnlinePrayerTimes() },
            onToggleSettings = { showSettingsExpand = !showSettingsExpand }
        )

        // Expandable Calculation Methods & Jurisprudence Options
        AnimatedVisibility(visible = showSettingsExpand) {
            CalculationSettingsCard(
                calculationMethod = calculationMethod,
                juristicMethod = juristicMethod,
                language = language,
                onMethodSelected = { viewModel.setCalculationMethod(it) },
                onJuristicSelected = { viewModel.setJuristicMethod(it) }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // City Selector Chips
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationCity,
                        contentDescription = "City",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = selectCityLabel,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrayerTimesHelper.AFGHAN_CITIES.forEach { city ->
                        val isSelected = !userLocation.isAutoDetected &&
                                (city.nameEn == selectedCity.nameEn || (city.lat == userLocation.latitude && city.lng == userLocation.longitude))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.setSelectedCity(city) }
                                .testTag("city_chip_${city.nameEn.replace(" ", "_").replace("(", "").replace(")", "").replace("-", "_").lowercase()}")
                        ) {
                            Text(
                                text = city.getName(language),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Prayer Times List Cards
        val nextName = nextPrayerInfo.nextPrayerName

        PrayerTimeRow(
            icon = Icons.Default.NightsStay,
            iconTint = if (isDarkTheme) Color(0xFF80DEEA) else Color(0xFF0277BD),
            titleFa = "اذان صبح (الفجر)",
            titlePs = "د سهار اذان",
            titleAr = "صلاة الفجر",
            titleEn = "Fajr",
            time = prayerTimes.fajr.toLocalizedDigits(digitStyle),
            lang = language,
            isHighlighted = nextName.contains("صبح") || nextName.contains("الفجر") || nextName.contains("سهار") || nextName.equals("Fajr", ignoreCase = true)
        )

        Spacer(modifier = Modifier.height(8.dp))

        PrayerTimeRow(
            icon = Icons.Default.WbSunny,
            iconTint = if (isDarkTheme) Color(0xFFFFD54F) else Color(0xFFD98200),
            titleFa = "طلوع آفتاب",
            titlePs = "د لمر ختو وخت",
            titleAr = "الشروق",
            titleEn = "Sunrise",
            time = prayerTimes.sunrise.toLocalizedDigits(digitStyle),
            lang = language,
            isHighlighted = nextName.contains("طلوع") || nextName.contains("الشروق") || nextName.contains("لمر") || nextName.equals("Sunrise", ignoreCase = true)
        )

        Spacer(modifier = Modifier.height(8.dp))

        PrayerTimeRow(
            icon = Icons.Default.Brightness5,
            iconTint = MaterialTheme.colorScheme.primary,
            titleFa = "اذان ظهر (الظهر)",
            titlePs = "د غرمې اذان",
            titleAr = "صلاة الظهر",
            titleEn = "Dhuhr",
            time = prayerTimes.dhuhr.toLocalizedDigits(digitStyle),
            lang = language,
            isHighlighted = nextName.contains("ظهر") || nextName.contains("الظهر") || nextName.contains("غرمې") || nextName.equals("Dhuhr", ignoreCase = true)
        )

        Spacer(modifier = Modifier.height(8.dp))

        val asrTitleFa = if (juristicMethod == JuristicMethod.HANAFI) "اذان عصر (فقه حنفی)" else "اذان عصر (شافعی/جعفری)"
        PrayerTimeRow(
            icon = Icons.Default.Brightness6,
            iconTint = if (isDarkTheme) Color(0xFFFF8A65) else Color(0xFFD84315),
            titleFa = asrTitleFa,
            titlePs = "د مازیګر اذان",
            titleAr = "صلاة العصر",
            titleEn = "Asr",
            time = prayerTimes.asr.toLocalizedDigits(digitStyle),
            lang = language,
            isHighlighted = nextName.contains("عصر") || nextName.contains("العصر") || nextName.contains("مازیګر") || nextName.equals("Asr", ignoreCase = true)
        )

        Spacer(modifier = Modifier.height(8.dp))

        PrayerTimeRow(
            icon = Icons.Default.Schedule,
            iconTint = MaterialTheme.colorScheme.error,
            titleFa = "اذان مغرب (المغرب)",
            titlePs = "د ماښام اذان",
            titleAr = "صلاة المغرب",
            titleEn = "Maghrib",
            time = prayerTimes.maghrib.toLocalizedDigits(digitStyle),
            lang = language,
            isHighlighted = nextName.contains("مغرب") || nextName.contains("المغرب") || nextName.contains("ماښام") || nextName.equals("Maghrib", ignoreCase = true)
        )

        Spacer(modifier = Modifier.height(8.dp))

        PrayerTimeRow(
            icon = Icons.Default.AccessTime,
            iconTint = if (isDarkTheme) Color(0xFFB39DDB) else Color(0xFF5E35B1),
            titleFa = "اذان عشاء (العشاء)",
            titlePs = "د خفتن اذان",
            titleAr = "صلاة العشاء",
            titleEn = "Isha",
            time = prayerTimes.isha.toLocalizedDigits(digitStyle),
            lang = language,
            isHighlighted = nextName.contains("عشاء") || nextName.contains("العشاء") || nextName.contains("خفتن") || nextName.equals("Isha", ignoreCase = true)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Qibla Compass Card (real sensor-driven compass + bearing/distance to Kaaba)
        com.example.ui.components.QiblaCompassCard(
            latitude = userLocation.latitude,
            longitude = userLocation.longitude,
            cityName = userLocation.getDisplayName(language),
            language = language,
            digitStyle = digitStyle
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Start.io (StartApp) Ad Banner Space
        if (startIoEnabled) {
            Spacer(modifier = Modifier.height(16.dp))
            StartIoAdBannerCard(
                language = language,
                appId = startIoAppId
            )
        }

        // Google AdMob Placeholder Space
        if (adMobEnabled) {
            Spacer(modifier = Modifier.height(16.dp))
            GoogleAdMobPlaceholderCard(
                language = language,
                bannerUnitId = adMobBannerId
            )
        }

        // Developer & Local Ad Contact Card
        if (localAdEnabled) {
            Spacer(modifier = Modifier.height(16.dp))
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
                    val msg = when (language) {
                        AppLanguage.PERSIAN -> "سلام، جهت سفارش تبلیغات در تقویم منار جام پیام می‌دهم."
                        AppLanguage.PASHTO -> "سلام، د منار جام تقویم کې د اعلانونو لپاره اړیکه نیسم."
                        AppLanguage.ARABIC -> "السلام عليكم، أتواصل بخصوص الإعلانات في تقويم منارة جام."
                        AppLanguage.ENGLISH -> "Hello, contacting regarding advertising in Minar-e-Jam Calendar."
                    }
                    com.example.data.service.AdContactHelper.openWhatsAppOrDialer(
                        context = context,
                        rawPhone = whatsappNumber,
                        message = msg,
                        language = language
                    )
                },
                onEmailClick = {
                    val subject = when (language) {
                        AppLanguage.PERSIAN -> "سفارش تبلیغات در اپلیکیشن تقویم منار جام"
                        AppLanguage.PASHTO -> "د منار جام تقویم اپلیکیشن کې د اعلانونو غوښتنه"
                        AppLanguage.ARABIC -> "طلب إعلان في تطبيق تقويم منارة جام"
                        AppLanguage.ENGLISH -> "Advertising inquiry - Minar-e-Jam Calendar"
                    }
                    com.example.data.service.AdContactHelper.openEmailClient(
                        context = context,
                        emailAddress = emailAddress,
                        subject = subject,
                        language = language
                    )
                },
                onAdminClick = { showAuthDialog = true }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

/**
 * Next Prayer Live Countdown & Progress Hero Card
 */
@Composable
fun NextPrayerHeroCard(
    nextPrayerInfo: NextPrayerInfo,
    digitStyle: com.example.data.calendar.DigitStyle,
    language: AppLanguage
) {
    val countdownPrefix = when (language) {
        AppLanguage.PERSIAN -> "زمان باقیمانده تا اذان بعدی"
        AppLanguage.PASHTO -> "تر بل اذان پورې پاتې وخت"
        AppLanguage.ARABIC -> "الوقت المتبقي حتى الأذان القادم"
        AppLanguage.ENGLISH -> "Time remaining to next prayer"
    }

    val atLabel = when (language) {
        AppLanguage.PERSIAN -> "در ساعت"
        AppLanguage.PASHTO -> "په وخت"
        AppLanguage.ARABIC -> "في الساعة"
        AppLanguage.ENGLISH -> "at"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            .testTag("next_prayer_hero_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.HourglassTop,
                                contentDescription = "Countdown",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = countdownPrefix,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "${nextPrayerInfo.nextPrayerName} ($atLabel ${nextPrayerInfo.nextPrayerTime.toLocalizedDigits(digitStyle)})",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Live Countdown Digital Clock Pill
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = nextPrayerInfo.remainingFormatted.toLocalizedDigits(digitStyle),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Progress Bar
                LinearProgressIndicator(
                    progress = { nextPrayerInfo.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = nextPrayerInfo.currentPrayerName,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = nextPrayerInfo.nextPrayerName,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

/**
 * User Location Info Card & Action Buttons
 */
@Composable
fun UserLocationCard(
    userLocation: UserLocation,
    isDetectingLocation: Boolean,
    isOnlineSyncing: Boolean,
    showSettingsExpand: Boolean,
    language: AppLanguage,
    onDetectLocation: () -> Unit,
    onSyncOnline: () -> Unit,
    onToggleSettings: () -> Unit
) {
    val locationTitle = when (language) {
        AppLanguage.PERSIAN -> "موقعیت مکانی شما:"
        AppLanguage.PASHTO -> "ستاسو جغرافیایي موقعیت:"
        AppLanguage.ARABIC -> "موقعك الجغرافي:"
        AppLanguage.ENGLISH -> "Your Location:"
    }

    val autoGpsLabel = when (language) {
        AppLanguage.PERSIAN -> "GPS خودکار"
        AppLanguage.PASHTO -> "اتومات GPS"
        AppLanguage.ARABIC -> "GPS تلقائي"
        AppLanguage.ENGLISH -> "Auto GPS"
    }

    val manualCityLabel = when (language) {
        AppLanguage.PERSIAN -> "انتخاب دستی"
        AppLanguage.PASHTO -> "لاسي انتخاب"
        AppLanguage.ARABIC -> "يدوي"
        AppLanguage.ENGLISH -> "Manual"
    }

    val isDarkTheme = LocalIsDarkTheme.current
    val autoGreen = if (isDarkTheme) Color(0xFF4CAF50) else Color(0xFF1B7F46)
    val autoBadgeText = if (isDarkTheme) Color(0xFF81C784) else Color(0xFF145A32)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
            .testTag("user_location_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Location Name Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Location",
                        tint = if (userLocation.isAutoDetected) autoGreen else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = locationTitle,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        Text(
                            text = userLocation.getDisplayName(language),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // GPS / Manual Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (userLocation.isAutoDetected) autoGreen.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (userLocation.isAutoDetected) autoGreen else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = if (userLocation.isAutoDetected) autoGpsLabel else manualCityLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (userLocation.isAutoDetected) autoBadgeText else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Coordinates details
            val coordPrefix = when (language) {
                AppLanguage.PERSIAN -> "مختصات"
                AppLanguage.PASHTO -> "همغږي"
                AppLanguage.ARABIC -> "الإحداثيات"
                AppLanguage.ENGLISH -> "Coords"
            }
            val tzPrefix = when (language) {
                AppLanguage.PERSIAN -> "منطقه زمانی"
                AppLanguage.PASHTO -> "وخت زون"
                AppLanguage.ARABIC -> "المنطقة الزمنية"
                AppLanguage.ENGLISH -> "Timezone"
            }
            Text(
                text = String.format(Locale.US, "$coordPrefix: %.3f°N, %.3f°E | $tzPrefix: UTC%+.1f", userLocation.latitude, userLocation.longitude, userLocation.timeZoneOffsetHours),
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            val gpsDetectingText = when (language) {
                AppLanguage.PERSIAN -> "در حال جستجو..."
                AppLanguage.PASHTO -> "لټون روان دی..."
                AppLanguage.ARABIC -> "جاري التحديد..."
                AppLanguage.ENGLISH -> "Detecting..."
            }
            val gpsBtnText = when (language) {
                AppLanguage.PERSIAN -> "موقعیت من (GPS)"
                AppLanguage.PASHTO -> "زما موقعیت (GPS)"
                AppLanguage.ARABIC -> "موقعي (GPS)"
                AppLanguage.ENGLISH -> "My Location"
            }
            val syncingText = when (language) {
                AppLanguage.PERSIAN -> "همگام‌سازی..."
                AppLanguage.PASHTO -> "همغږي کول..."
                AppLanguage.ARABIC -> "جاري المزامنة..."
                AppLanguage.ENGLISH -> "Syncing..."
            }
            val onlineServerText = when (language) {
                AppLanguage.PERSIAN -> "سرور آنلاین"
                AppLanguage.PASHTO -> "آنلاین سرور"
                AppLanguage.ARABIC -> "تحديث أونلاين"
                AppLanguage.ENGLISH -> "Online Sync"
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // GPS Detect Button
                Button(
                    onClick = onDetectLocation,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (userLocation.isAutoDetected) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                        contentColor = if (userLocation.isAutoDetected) Color.White else MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("detect_gps_button"),
                    enabled = !isDetectingLocation
                ) {
                    if (isDetectingLocation) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = if (userLocation.isAutoDetected) Color.White else MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "GPS",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isDetectingLocation) gpsDetectingText else gpsBtnText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Public API Sync Button
                OutlinedButton(
                    onClick = onSyncOnline,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sync_api_button"),
                    enabled = !isOnlineSyncing
                ) {
                    if (isOnlineSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.CloudDownload,
                            contentDescription = "Online Sync",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isOnlineSyncing) syncingText else onlineServerText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Settings Toggle Button
                IconButton(
                    onClick = onToggleSettings,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (showSettingsExpand) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, if (showSettingsExpand) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        .testTag("toggle_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Settings",
                        tint = if (showSettingsExpand) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Expandable Calculation Method & Jurisprudence Card
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalculationSettingsCard(
    calculationMethod: CalculationMethod,
    juristicMethod: JuristicMethod,
    language: AppLanguage,
    onMethodSelected: (CalculationMethod) -> Unit,
    onJuristicSelected: (JuristicMethod) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = when (language) {
                    AppLanguage.PERSIAN -> "تنظیمات روش محاسبه و فقه:"
                    AppLanguage.PASHTO -> "د محاسبې او فقهې ترتیبات:"
                    AppLanguage.ARABIC -> "إعدادات طريقة الحساب والمذهب:"
                    AppLanguage.ENGLISH -> "Calculation Method & Jurisprudence:"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Jurisprudence (Hanafi vs Shafi/Jafari)
            Text(
                text = when (language) {
                    AppLanguage.PERSIAN -> "فقه محاسبه نماز عصر:"
                    AppLanguage.PASHTO -> "د مازیګر لمانځه فقهه:"
                    AppLanguage.ARABIC -> "مذهب حساب صلاة العصر:"
                    AppLanguage.ENGLISH -> "Asr Juristic Method:"
                },
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                JuristicMethod.values().forEach { juristic ->
                    val isSelected = juristic == juristicMethod
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onJuristicSelected(juristic) }
                    ) {
                        Text(
                            text = juristic.getTitle(language),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Method Selector
            Text(
                text = when (language) {
                    AppLanguage.PERSIAN -> "مرجع زاویه طلوع و غروب (روش محاسبه):"
                    AppLanguage.PASHTO -> "د محاسبې معیار:"
                    AppLanguage.ARABIC -> "طريقة الحساب الفلكي:"
                    AppLanguage.ENGLISH -> "Calculation Convention:"
                },
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CalculationMethod.values().forEach { method ->
                    val isSelected = method == calculationMethod
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onMethodSelected(method) }
                    ) {
                        Text(
                            text = method.getTitle(language),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PrayerTimeRow(
    icon: ImageVector,
    iconTint: Color,
    titleFa: String,
    titlePs: String,
    titleAr: String,
    titleEn: String,
    time: String,
    lang: AppLanguage,
    isHighlighted: Boolean = false
) {
    val title = when (lang) {
        AppLanguage.PERSIAN -> titleFa
        AppLanguage.PASHTO -> titlePs
        AppLanguage.ARABIC -> titleAr
        AppLanguage.ENGLISH -> titleEn
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (isHighlighted) iconTint else MaterialTheme.colorScheme.outline,
                RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlighted) iconTint.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isHighlighted) 4.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(iconTint.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isHighlighted) {
                        Text(
                            text = when (lang) {
                                AppLanguage.PERSIAN -> "اذان بعدی"
                                AppLanguage.PASHTO -> "راتلونکی اذان"
                                AppLanguage.ARABIC -> "الأذان القادم"
                                AppLanguage.ENGLISH -> "Next Prayer"
                            },
                            fontSize = 10.sp,
                            color = iconTint,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = iconTint.copy(alpha = 0.2f),
                border = androidx.compose.foundation.BorderStroke(1.dp, iconTint.copy(alpha = 0.5f))
            ) {
                Text(
                    text = time,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = iconTint,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun StartIoAdBannerCard(
    language: AppLanguage,
    appId: String = "210515731"
) {
    val adTitle = when (language) {
        AppLanguage.PERSIAN -> "جایگاه بنر تبلیغاتی استارت‌او (Start.io)"
        AppLanguage.PASHTO -> "د استارت‌او اعلاناتو ځای (Start.io Ads)"
        AppLanguage.ARABIC -> "مساحة إعلانات ستارت أو (Start.io Ads)"
        AppLanguage.ENGLISH -> "Start.io Smart Ad Banner"
    }
    val adSubtitle = when (language) {
        AppLanguage.PERSIAN -> "تبلیغات هوشمند و درآمدزایی شبکه جهانی Start.io"
        AppLanguage.PASHTO -> "د Start.io نړیوالې شبکې اعلانات"
        AppLanguage.ARABIC -> "شبكة إعلانات Start.io العالمية"
        AppLanguage.ENGLISH -> "Monetized with Start.io Global Ad Network"
    }

    val isDarkTheme = LocalIsDarkTheme.current
    val startIoCardBg = if (isDarkTheme) Color(0xFF10222F) else Color(0xFFE8F4FC)
    val startIoAccent = if (isDarkTheme) Color(0xFF00E5FF) else Color(0xFF0277BD)
    val startIoIdColor = if (isDarkTheme) Color(0xFF80D8FF) else Color(0xFF01579B)
    val startIoSubColor = if (isDarkTheme) Color.White.copy(alpha = 0.72f) else Color(0xFF37474F)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF00B0FF).copy(alpha = if (isDarkTheme) 0.6f else 0.45f), RoundedCornerShape(16.dp))
            .testTag("startio_ad_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = startIoCardBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isDarkTheme) Color(0xFF00B0FF) else Color(0xFF0288D1)
                ) {
                    Text(
                        text = "آگهی / Start.io",
                        color = if (isDarkTheme) Color.Black else Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                    )
                }
                Text(
                    text = "App ID: $appId",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = startIoIdColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = adTitle,
                color = startIoAccent,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = adSubtitle,
                color = startIoSubColor,
                fontSize = 10.5.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            val reloadTrigger by com.example.data.service.StartAppAdsHelper.bannerReloadTrigger.collectAsState()
            val isSdkReady by com.example.data.service.StartAppAdsHelper.sdkReadyFlow.collectAsState()
            var bannerFailed by remember(appId, reloadTrigger, isSdkReady) { mutableStateOf(false) }
            androidx.compose.runtime.LaunchedEffect(bannerFailed) {
                if (bannerFailed) {
                    kotlinx.coroutines.delay(15_000L)
                    bannerFailed = false
                }
            }
            if (!bannerFailed) {
                com.example.ui.components.StartAppBannerAd(
                    modifier = Modifier.fillMaxWidth(),
                    onAdLoaded = { bannerFailed = false },
                    onAdFailed = { bannerFailed = true }
                )
            } else {
                com.example.ui.components.LocalAdCompactBanner(
                    startAppId = appId,
                    language = language
                )
            }
        }
    }
}

@Composable
fun GoogleAdMobPlaceholderCard(
    language: AppLanguage,
    bannerUnitId: String = "ca-app-pub-3940256099942544/6300978111"
) {
    val adTitle = when (language) {
        AppLanguage.PERSIAN -> "جایگاه تبلیغات گوگل (Google AdMob)"
        AppLanguage.PASHTO -> "د ګوګل اعلاناتو ځای (AdMob)"
        AppLanguage.ARABIC -> "مساحة إعلانات جوجل (AdMob)"
        AppLanguage.ENGLISH -> "Google AdMob Banner Space"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF4285F4).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .testTag("google_admob_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFFBBC05),
                ) {
                    Text(
                        text = "آگهی / AdMob",
                        color = Color.Black,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = if (bannerUnitId.length > 20) "ID: ${bannerUnitId.take(18)}..." else bannerUnitId,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = adTitle,
                color = Color(0xFF1A73E8),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Real Live Google AdMob Banner Ad Container
            com.example.ui.components.GoogleAdMobBanner(
                modifier = Modifier.fillMaxWidth(),
                customBannerId = bannerUnitId
            )
        }
    }
}

@Composable
fun DeveloperAndAdContactCard(
    language: AppLanguage,
    devName: String = "عبدالناصر زمانی",
    whatsappNumber: String = "0764168473",
    emailAddress: String = "siawshzamani@gmail.com",
    adTitleText: String = "ارتباط با ما برای درج تبلیغات محلی",
    adDescText: String = "برای درج آگهی و تبلیغات کسب‌وکار خود در تقویم منار جام با ما تماس بگیرید.",
    onWhatsAppClick: () -> Unit,
    onEmailClick: () -> Unit,
    onAdminClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
            .testTag("developer_ad_contact_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "درباره برنامه ساز: $devName",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                if (onAdminClick != null) {
                    IconButton(
                        onClick = onAdminClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "طراح و توسعه‌دهنده نرم‌افزار تقویم منار جام.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )

            val productBitmap by com.example.data.service.LocalAdHelper.productBitmapFlow.collectAsState()

            if (productBitmap != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                            RoundedCornerShape(14.dp)
                        )
                ) {
                    androidx.compose.foundation.Image(
                        bitmap = productBitmap!!,
                        contentDescription = adTitleText,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("local_ad_product_showcase_image")
                    )
                    Surface(
                        color = Color(0xFFFFB300),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.PERSIAN -> "معرفی محصول / آگهی"
                                AppLanguage.PASHTO -> "د محصول اعلان"
                                AppLanguage.ARABIC -> "إعلان منتج"
                                AppLanguage.ENGLISH -> "Featured Item"
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = adTitleText,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (adDescText.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = adDescText,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Contact Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // WhatsApp Button
                Button(
                    onClick = onWhatsAppClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("whatsapp_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = "WhatsApp",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when (language) {
                            AppLanguage.PERSIAN -> "واتساپ $whatsappNumber"
                            AppLanguage.PASHTO -> "واټساپ $whatsappNumber"
                            AppLanguage.ARABIC -> "واتساب $whatsappNumber"
                            AppLanguage.ENGLISH -> "WhatsApp $whatsappNumber"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Email Button
                Button(
                    onClick = onEmailClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA4335)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("email_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Email",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when (language) {
                            AppLanguage.PERSIAN -> "ایمیل"
                            AppLanguage.PASHTO -> "برېښنالیک"
                            AppLanguage.ARABIC -> "البريد"
                            AppLanguage.ENGLISH -> "Email"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
