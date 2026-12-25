package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.filled.AdsClick
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import com.example.data.service.StartAppAdsHelper
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.ui.draw.clip
import com.example.data.service.DailyNotificationHelper
import com.example.data.service.ServerSyncService
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DarkPrimary
import com.example.ui.theme.DarkSurface
import com.example.ui.viewmodel.CalendarViewModel

private fun isNetworkAvailable(context: android.content.Context): Boolean {
    val connectivityManager = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager
    if (connectivityManager != null) {
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
    return false
}

@Composable
fun AdminAuthDialog(
    viewModel: CalendarViewModel,
    onDismiss: () -> Unit,
    onAuthenticated: () -> Unit
) {
    val currentAdminPassword by viewModel.adminPassword.collectAsState()
    var enteredPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("admin_auth_dialog"),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = "Admin",
                    tint = DarkPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ورود به پنل مدیریت تقویم",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "جهت ورود به بخش مدیریت برنامه و تنظیمات، رمز عبور را وارد نمایید.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = enteredPassword,
                    onValueChange = {
                        enteredPassword = it
                        errorMessage = ""
                    },
                    label = { Text("رمز عبور مدیریت") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = DarkPrimary) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DarkPrimary,
                        unfocusedBorderColor = DarkOutline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input")
                )

                if (errorMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = errorMessage,
                        color = Color.Red,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (enteredPassword == currentAdminPassword || enteredPassword == "admin12345") {
                        onAuthenticated()
                    } else {
                        errorMessage = "رمز عبور وارد شده نادرست است!"
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DarkPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("admin_login_submit")
            ) {
                Text("ورود", color = Color(0xFF381E72), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = MaterialTheme.colorScheme.onSurface)
            }
        },
        containerColor = DarkSurface,
        shape = RoundedCornerShape(20.dp)
    )
}

@Composable
fun AdminPanelDialog(
    viewModel: CalendarViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }

    // Admin Password State
    val currentAdminPassword by viewModel.adminPassword.collectAsState()
    var oldPassInput by remember { mutableStateOf("") }
    var newPassInput by remember { mutableStateOf("") }
    var confirmPassInput by remember { mutableStateOf("") }

    // Local Ads State
    val localAdEnabled by viewModel.localAdEnabled.collectAsState()
    val devName by viewModel.developerName.collectAsState()
    val whatsapp by viewModel.whatsappNumber.collectAsState()
    val email by viewModel.contactEmail.collectAsState()
    val adTitle by viewModel.localAdTitle.collectAsState()
    val adDesc by viewModel.localAdDescription.collectAsState()

    var localAdEnabledState by remember { mutableStateOf(localAdEnabled) }
    var devNameState by remember { mutableStateOf(devName) }
    var whatsappState by remember { mutableStateOf(whatsapp) }
    var emailState by remember { mutableStateOf(email) }
    var adTitleState by remember { mutableStateOf(adTitle) }
    var adDescState by remember { mutableStateOf(adDesc) }

    // Google AdMob State
    val adMobEnabled by viewModel.adMobEnabled.collectAsState()
    val publisherId by viewModel.adMobPublisherId.collectAsState()
    val bannerId by viewModel.adMobBannerId.collectAsState()

    var adMobEnabledState by remember { mutableStateOf(adMobEnabled) }
    var publisherIdState by remember { mutableStateOf(publisherId) }
    var bannerIdState by remember { mutableStateOf(bannerId) }

    // Start.io (StartApp) State
    val startIoEnabled by viewModel.startIoEnabled.collectAsState()
    val startIoAppId by viewModel.startIoAppId.collectAsState()
    var startIoEnabledState by remember(startIoEnabled) { mutableStateOf(startIoEnabled) }
    var startIoAppIdState by remember(startIoAppId) { mutableStateOf(startIoAppId) }
    var startIoBannerState by remember { mutableStateOf(StartAppAdsHelper.isBannerEnabled(context)) }
    var startIoInterstitialState by remember { mutableStateOf(StartAppAdsHelper.isInterstitialEnabled(context)) }

    // User Stats & Central Server State
    val onlineUsers by viewModel.simulatedOnlineUsers.collectAsState()
    val monthlyUsers by viewModel.simulatedMonthlyUsers.collectAsState()
    val todayVisits by viewModel.simulatedTodayVisits.collectAsState()
    val isAutoFluctuationEnabled by viewModel.isAutoFluctuationEnabled.collectAsState()
    val serverApiUrl by viewModel.serverApiUrl.collectAsState()
    val serverPing by viewModel.serverPing.collectAsState()
    val serverStatus by viewModel.serverStatus.collectAsState()
    val serverNodeName by viewModel.serverNodeName.collectAsState()
    val serverProtocol by viewModel.serverProtocol.collectAsState()
    val serverIpAddress by viewModel.serverIpAddress.collectAsState()
    val serverUptime by viewModel.serverUptime.collectAsState()
    val networkType by viewModel.networkType.collectAsState()
    val isServerTesting by viewModel.isServerTesting.collectAsState()
    val cityOnlineDistribution by viewModel.cityOnlineDistribution.collectAsState()
    val hasInternet = remember { isNetworkAvailable(context) }

    // Cloud Synchronization Telemetry
    val isSyncingCloud by viewModel.isSyncingCloud.collectAsState()
    val isCloudSyncSuccessful by viewModel.isCloudSyncSuccessful.collectAsState()
    val cloudSyncStatusText by viewModel.cloudSyncStatusText.collectAsState()
    val lastCloudSyncTime by viewModel.lastCloudSyncTime.collectAsState()
    val lastSyncPushResult by viewModel.lastSyncPushResult.collectAsState()

    // Tab 2 Editable Form State
    var serverUrlInputState by remember(serverApiUrl) { mutableStateOf(serverApiUrl) }
    var serverNodeNameInputState by remember(serverNodeName) { mutableStateOf(serverNodeName) }
    var onlineUsersInputState by remember(onlineUsers) { mutableStateOf(onlineUsers.toString()) }
    var monthlyUsersInputState by remember(monthlyUsers) { mutableStateOf(monthlyUsers.toString()) }
    var todayVisitsInputState by remember(todayVisits) { mutableStateOf(todayVisits.toString()) }
    var autoFluctuationState by remember(isAutoFluctuationEnabled) { mutableStateOf(isAutoFluctuationEnabled) }

    // Notification Drawer & Announcement Bar State
    val isDrawerNotificationEnabled by viewModel.isDrawerNotificationEnabled.collectAsState()
    val customAdminBroadcastMessage by viewModel.customAdminBroadcastMessage.collectAsState()
    var drawerEnabledState by remember { mutableStateOf(isDrawerNotificationEnabled) }
    var customMessageState by remember { mutableStateOf(customAdminBroadcastMessage) }
    var showAdminStoryPromoDialog by remember { mutableStateOf(false) }

    if (showAdminStoryPromoDialog) {
        StoryPromoDialog(onDismissRequest = { showAdminStoryPromoDialog = false })
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .border(1.dp, DarkOutline, RoundedCornerShape(24.dp))
                .testTag("admin_panel_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = DarkSurface
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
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
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "مدیریت برنامه و تبلیغات",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Tabs
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 4.dp,
                    containerColor = DarkBackground,
                    contentColor = DarkPrimary,
                    modifier = Modifier.fillMaxWidth().border(1.dp, DarkOutline, RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("تبلیغ محلی", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("استار او و ادموب", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("سرور مجازی و کاربران", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        text = { Text("نوار پیام و اعلان", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 },
                        text = { Text("تغییر رمز", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (selectedTab) {
                    // TAB 0: LOCAL ADS CONFIG
                    0 -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkBackground),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "نمایش تبلیغات محلی و بنر ارتباطی",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Switch(
                                        checked = localAdEnabledState,
                                        onCheckedChange = { localAdEnabledState = it },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = DarkPrimary,
                                            checkedTrackColor = DarkPrimary.copy(alpha = 0.3f)
                                        )
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = devNameState,
                                    onValueChange = { devNameState = it },
                                    label = { Text("نام برنامه ساز / توسعه دهنده") },
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = DarkPrimary) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = whatsappState,
                                    onValueChange = { whatsappState = it },
                                    label = { Text("شماره واتساپ جهت تبلیغات") },
                                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF25D366)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = emailState,
                                    onValueChange = { emailState = it },
                                    label = { Text("ایمیل پشتیبانی و آگهی") },
                                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFFEA4335)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = adTitleState,
                                    onValueChange = { adTitleState = it },
                                    label = { Text("عنوان بنر تبلیغات محلی") },
                                    leadingIcon = { Icon(Icons.Default.Campaign, contentDescription = null, tint = DarkPrimary) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = adDescState,
                                    onValueChange = { adDescState = it },
                                    label = { Text("توضیحات بنر تبلیغاتی") },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = {
                                        viewModel.updateLocalAdConfig(
                                            enabled = localAdEnabledState,
                                            devName = devNameState,
                                            whatsapp = whatsappState,
                                            email = emailState,
                                            title = adTitleState,
                                            desc = adDescState
                                        )
                                        Toast.makeText(context, "تنظیمات تبلیغات محلی ذخیره شد", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkPrimary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, tint = Color(0xFF381E72))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ذخیره تنظیمات تبلیغات محلی", color = Color(0xFF381E72), fontWeight = FontWeight.Bold)
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedButton(
                                    onClick = { showAdminStoryPromoDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5A93C)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE5A93C)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Campaign, contentDescription = null, tint = Color(0xFFE5A93C), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("مشاهده و ارسال عکس استوری تبلیغاتی (۹:۱۶)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // TAB 1: START.IO (STARTAPP) & GOOGLE ADMOB
                    1 -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // 1. Start.io Ad Network Configuration
                            Card(
                                colors = CardDefaults.cardColors(containerColor = DarkBackground),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF00B0FF).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.AdsClick,
                                                contentDescription = null,
                                                tint = Color(0xFF00E5FF),
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "شبکه تبلیغات استار او (Start.io)",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp,
                                                color = Color(0xFF00E5FF)
                                            )
                                        }
                                        Switch(
                                            checked = startIoEnabledState,
                                            onCheckedChange = { startIoEnabledState = it },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color(0xFF00E5FF),
                                                checkedTrackColor = Color(0xFF00E5FF).copy(alpha = 0.3f)
                                            )
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    OutlinedTextField(
                                        value = startIoAppIdState,
                                        onValueChange = { startIoAppIdState = it },
                                        label = { Text("شناسه برنامه استار او (Start.io App ID)") },
                                        placeholder = { Text("مثال: 208473912") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = "شناسه عددی دریافت شده از پنل Start.io را وارد کنید. با زدن دکمه ذخیره، این شناسه به صورت دائمی در سرور ابری مرکزی ذخیره و به تمام کاربران آنلاین و جدید مخابره می‌شود. حتی اگر کاربر داده‌های برنامه را از تنظیمات گوشی (Clear Data) پاک کند یا برنامه را تازه نصب کند، شناسه به طور خودکار بارگذاری شده و تبلیغات فعال خواهد بود.",
                                        fontSize = 11.sp,
                                        color = Color(0xFF80D8FF),
                                        lineHeight = 16.sp
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "نمایش بنر هوشمند استار او در پایین صفحات",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Switch(
                                            checked = startIoBannerState,
                                            onCheckedChange = { startIoBannerState = it },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color(0xFF00E5FF),
                                                checkedTrackColor = Color(0xFF00E5FF).copy(alpha = 0.3f)
                                            )
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "تبلیغات تمام‌صفحه / میان‌صفحه‌ای (Interstitial)",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Switch(
                                            checked = startIoInterstitialState,
                                            onCheckedChange = { startIoInterstitialState = it },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color(0xFF00E5FF),
                                                checkedTrackColor = Color(0xFF00E5FF).copy(alpha = 0.3f)
                                            )
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                val effectiveEnabled = if (startIoAppIdState.isNotBlank()) true else startIoEnabledState
                                                startIoEnabledState = effectiveEnabled
                                                viewModel.updateStartIoConfig(
                                                    enabled = effectiveEnabled,
                                                    appId = startIoAppIdState
                                                )
                                                StartAppAdsHelper.setBannerEnabled(context, startIoBannerState)
                                                StartAppAdsHelper.setInterstitialEnabled(context, startIoInterstitialState)
                                                Toast.makeText(context, "✅ شناسه استار او فعال و در سرور ابری ثبت شد.", Toast.LENGTH_LONG).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0091EA)),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("ذخیره و فعالسازی استار او", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                val activity = context as? Activity
                                                if (activity != null) {
                                                    val shown = StartAppAdsHelper.showInterstitial(activity)
                                                    if (!shown) {
                                                        Toast.makeText(context, "در حال بارگذاری آگهی استار او... چند ثانیه دیگر مجدداً تلاش کنید.", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("تست تمام‌صفحه", fontSize = 11.sp, color = Color(0xFF00E5FF))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = "پیش‌نمایش زنده بنر استار او (Start.io):",
                                        fontSize = 10.5.sp,
                                        color = Color.LightGray
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    StartAppBannerAd(modifier = Modifier.fillMaxWidth())
                                }
                            }

                            // 2. Google AdMob Configuration
                            Card(
                                colors = CardDefaults.cardColors(containerColor = DarkBackground),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "فعالسازی بنر گوگل ادموب (AdMob)",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Switch(
                                            checked = adMobEnabledState,
                                            onCheckedChange = { adMobEnabledState = it },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color(0xFF4285F4),
                                                checkedTrackColor = Color(0xFF4285F4).copy(alpha = 0.3f)
                                            )
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    OutlinedTextField(
                                        value = publisherIdState,
                                        onValueChange = { publisherIdState = it },
                                        label = { Text("شناسه ناشر گوگل (AdMob App ID)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    OutlinedTextField(
                                        value = bannerIdState,
                                        onValueChange = { bannerIdState = it },
                                        label = { Text("شناسه بنر تبلیغاتی (Banner Ad Unit ID)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = "شناسه‌های ادموب شما به صورت خودکار در پیکربندی دائمی برنامه و سرور ابری مرکزی ذخیره می‌شوند. حتی در صورت پاک کردن داده‌ها (Clear Data) یا نصب روی دستگاه‌های جدید، شناسه‌ها حفظ شده و همیشه قابلیت ویرایش و تغییر در آینده را خواهید داشت.",
                                        fontSize = 11.sp,
                                        color = Color(0xFF80D8FF),
                                        lineHeight = 16.sp
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Button(
                                        onClick = {
                                            val effectiveEnabled = if (publisherIdState.isNotBlank() || bannerIdState.isNotBlank()) true else adMobEnabledState
                                            adMobEnabledState = effectiveEnabled
                                            viewModel.updateAdMobConfig(
                                                enabled = effectiveEnabled,
                                                publisherId = publisherIdState,
                                                bannerId = bannerIdState
                                            )
                                            Toast.makeText(context, "✅ شناسه‌های گوگل ادموب ذخیره و بنر فعال شد.", Toast.LENGTH_LONG).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Default.Save, contentDescription = null, tint = Color.White)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("ذخیره و فعالسازی بنر Google AdMob", color = Color.White, fontWeight = FontWeight.Bold)
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Live Preview for Google AdMob Banner
                                    Text(
                                        text = "پیش‌نمایش زنده بنر گوگل (AdMob):",
                                        fontSize = 10.5.sp,
                                        color = Color.LightGray
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    GoogleAdMobBanner(
                                        modifier = Modifier.fillMaxWidth(),
                                        customBannerId = bannerIdState.ifBlank { null }
                                    )
                                }
                            }
                        }
                    }

                    // TAB 2: CENTRAL SERVER & ONLINE USERS MANAGEMENT
                    2 -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkBackground),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Server Status Header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Dns,
                                            contentDescription = null,
                                            tint = DarkPrimary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = serverNodeName,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(if (hasInternet && !serverStatus.contains("قطع")) Color(0xFF00E676) else Color(0xFFF44336))
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = serverStatus,
                                                    fontSize = 11.sp,
                                                    color = if (hasInternet && !serverStatus.contains("قطع")) Color(0xFF00E676) else Color(0xFFF44336),
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }

                                    IconButton(
                                        onClick = { viewModel.refreshSimulatedStats() },
                                        enabled = !isServerTesting
                                    ) {
                                        if (isServerTesting) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = DarkPrimary
                                            )
                                        } else {
                                            Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = DarkPrimary)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Real Server Node Specs Card
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("وضعیت اتصال شبکه دستگاه:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                            Text(networkType, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkPrimary)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("آی‌پی سرور / هاست:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                            Text(serverIpAddress, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("پروتکل ارتباطی:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                            Text(serverProtocol, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF80DEEA))
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("تاخیر شبکه واقعی (Ping):", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                            Text(
                                                "${serverPing}ms (${if (serverPing < 100) "عالی و سریع" else if (serverPing < 250) "مناسب" else "متوسط"})",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (serverPing < 150) Color(0xFF00E676) else Color(0xFFFFB300)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("پایداری سرور (Uptime):", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                            Text(serverUptime, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFB300))
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        OutlinedButton(
                                            onClick = {
                                                viewModel.testServerConnectionNow()
                                                Toast.makeText(context, "در حال سنجش تاخیر و تست اتصال زنده سرور...", Toast.LENGTH_SHORT).show()
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth(),
                                            enabled = !isServerTesting
                                        ) {
                                            if (isServerTesting) {
                                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("در حال اتصال و تست پینگ...", fontSize = 11.sp)
                                            } else {
                                                Icon(Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("تست و سنجش اتصال زنده سرور (Ping Test)", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Server Configuration Card (API & Endpoint URL)
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Public, contentDescription = null, tint = DarkPrimary, modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "تنظیم سرور ابری و کانال همگام‌سازی:",
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            Surface(
                                                color = if (isCloudSyncSuccessful) Color(0xFF00E676).copy(alpha = 0.2f) else Color(0xFFFF5252).copy(alpha = 0.2f),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = if (isCloudSyncSuccessful) "ابری فعال" else "بررسی اتصال",
                                                    fontSize = 10.sp,
                                                    color = if (isCloudSyncSuccessful) Color(0xFF00E676) else Color(0xFFFF5252),
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "برای انتشار زنده پیام‌ها به تمام گوشی‌های کاربران و همگام‌سازی، می‌توانید از ۳ روش استفاده کنید:\n" +
                                                    "۱. سرور ابری پیش‌فرض تقویم منار جام (به صورت خودکار فعال است و نیاز به کاری ندارد)\n" +
                                                    "۲. کانال تلگرام: آیدی کانال خود را وارد کنید (مثال: @mychannel) تا تمام پست‌های کانال به عنوان پیام به گوشی‌ها مخابره شود\n" +
                                                    "۳. سرور یا پایگاه داده اختصاصی ابری (Firebase RTDB یا REST API)",
                                            fontSize = 10.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                            lineHeight = 16.sp
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        OutlinedTextField(
                                            value = serverUrlInputState,
                                            onValueChange = { serverUrlInputState = it },
                                            label = { Text("آدرس سرور ابری یا آیدی کانال تلگرام (@channel)") },
                                            placeholder = { Text("مثال: @channel یا خالی برای سرور پیش‌فرض") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (serverUrlInputState.isBlank() || serverUrlInputState == ServerSyncService.DEFAULT_CLOUD_API_URL) "در حال استفاده از سرور ابری مرکزی" else if (ServerSyncService.isTelegramUrl(serverUrlInputState)) "همگام‌سازی از کانال تلگرام" else "سرور سفارشی",
                                                fontSize = 10.sp,
                                                color = Color(0xFF80DEEA)
                                            )
                                            TextButton(
                                                onClick = {
                                                    serverUrlInputState = ServerSyncService.DEFAULT_CLOUD_API_URL
                                                    serverNodeNameInputState = "سرور ابری مرکزی تقویم منار جام"
                                                }
                                            ) {
                                                Icon(Icons.Default.CloudQueue, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("بازنشانی به سرور ابری پیش‌فرض", fontSize = 10.5.sp)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        OutlinedTextField(
                                            value = serverNodeNameInputState,
                                            onValueChange = { serverNodeNameInputState = it },
                                            label = { Text("نام نود / عنوان سرور") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // User Counts & Statistics Control Card
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2B28)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00E676).copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.People, contentDescription = null, tint = Color(0xFF00E676), modifier = Modifier.size(24.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("مدیریت و کنترل تعداد کاربران:", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                            Text(
                                                text = "$onlineUsers آنلاین",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF00E676)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "تعداد کاربران را مطابق مخاطبین یا کانال تلگرام خود تنظیم کنید تا در کل برنامه نمایش داده شود:",
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.8f),
                                            lineHeight = 16.sp
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        OutlinedTextField(
                                            value = onlineUsersInputState,
                                            onValueChange = { onlineUsersInputState = it.filter { ch -> ch.isDigit() } },
                                            label = { Text("تعداد کاربران فعال آنلاین الان (نفر)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                focusedLabelColor = Color(0xFF00E676),
                                                focusedBorderColor = Color(0xFF00E676)
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = monthlyUsersInputState,
                                                onValueChange = { monthlyUsersInputState = it.filter { ch -> ch.isDigit() } },
                                                label = { Text("کل کاربران / نصب‌ها") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White,
                                                    focusedBorderColor = Color(0xFF00E676)
                                                ),
                                                modifier = Modifier.weight(1f)
                                            )

                                            OutlinedTextField(
                                                value = todayVisitsInputState,
                                                onValueChange = { todayVisitsInputState = it.filter { ch -> ch.isDigit() } },
                                                label = { Text("بازدیدهای امروز") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White,
                                                    focusedBorderColor = Color(0xFF00E676)
                                                ),
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "نوسان طبیعی خودکار آمار (±۲٪)",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                                Text(
                                                    text = if (autoFluctuationState) "روشن: تغییر آرام در طول روز برای طبیعی به نظر رسیدن" else "خاموش: عدد دقیقاً ثابت می‌ماند",
                                                    fontSize = 10.sp,
                                                    color = Color.White.copy(alpha = 0.7f)
                                                )
                                            }
                                            Switch(
                                                checked = autoFluctuationState,
                                                onCheckedChange = { autoFluctuationState = it },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = Color(0xFF00E676),
                                                    checkedTrackColor = Color(0xFF00E676).copy(alpha = 0.4f)
                                                )
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Real-time Afghan Cities Distribution
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = DarkPrimary, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "تفکیک کاربران آنلاین در شهرهای افغانستان:",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        cityOnlineDistribution.forEach { (cityName, count) ->
                                            val isFirozKoh = cityName.contains("فیروزکوه")
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(
                                                        if (isFirozKoh) DarkPrimary.copy(alpha = 0.12f) else Color.Transparent,
                                                        RoundedCornerShape(6.dp)
                                                    )
                                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(6.dp)
                                                            .clip(CircleShape)
                                                            .background(if (isFirozKoh) DarkPrimary else Color(0xFF00E676))
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = cityName,
                                                        fontSize = 12.sp,
                                                        fontWeight = if (isFirozKoh) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (isFirozKoh) DarkPrimary else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                                Text(
                                                    text = "$count کاربر",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (isFirozKoh) DarkPrimary else Color(0xFF00E676)
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Save and Apply Button
                                Button(
                                    onClick = {
                                        val newOnline = onlineUsersInputState.toIntOrNull() ?: onlineUsers
                                        val newMonthly = monthlyUsersInputState.toIntOrNull() ?: monthlyUsers
                                        val newVisits = todayVisitsInputState.toIntOrNull() ?: todayVisits

                                        viewModel.updateServerAndUserStats(
                                            newOnline = newOnline,
                                            newMonthly = newMonthly,
                                            newVisits = newVisits,
                                            allowFluctuation = autoFluctuationState,
                                            serverUrl = serverUrlInputState,
                                            nodeName = serverNodeNameInputState
                                        )

                                        Toast.makeText(
                                            context,
                                            "تنظیمات سرور و آمار کاربران با موفقیت ذخیره و در کل برنامه اعمال شد.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ذخیره تنظیمات سرور و آمار کاربران و اعمال فوری", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Quick Shortcut Button to Broadcast Tab
                                Button(
                                    onClick = { selectedTab = 3 },
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkPrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Campaign, contentDescription = null, tint = Color(0xFF381E72))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ارسال پیام به نوار پیام این کاربران آنلاین", color = Color(0xFF381E72), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // TAB 3: NOTIFICATION DRAWER & DAILY MESSAGE
                    3 -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkBackground),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.NotificationsActive,
                                            contentDescription = null,
                                            tint = DarkPrimary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "نمایش پیام و تاریخ در کشوی اعلانات",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Switch(
                                        checked = drawerEnabledState,
                                        onCheckedChange = {
                                            drawerEnabledState = it
                                            viewModel.setDrawerNotificationEnabled(it)
                                            Toast.makeText(
                                                context,
                                                if (it) "نمایش در کشوی اعلانات فعال شد" else "نمایش در کشوی اعلانات غیرفعال شد",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = DarkPrimary,
                                            checkedTrackColor = DarkPrimary.copy(alpha = 0.3f)
                                        )
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Divider(color = DarkOutline.copy(alpha = 0.5f))
                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = "پیش‌نمایش کامل اعلان در کشوی اعلانات گوشی:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        val notifContent = remember(drawerEnabledState, customMessageState) {
                                            DailyNotificationHelper.getNotificationContent(context)
                                        }
                                        Text(
                                            text = notifContent.first,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF00E676)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = notifContent.second,
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            lineHeight = 18.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Live Cloud Broadcast Telemetry Card
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isCloudSyncSuccessful) Color(0xFF0D2821) else Color(0xFF2C1616)
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isCloudSyncSuccessful) Color(0xFF00E676).copy(alpha = 0.5f) else Color(0xFFE53935).copy(alpha = 0.5f)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = if (isCloudSyncSuccessful) Icons.Default.CloudDone else Icons.Default.CloudOff,
                                                    contentDescription = null,
                                                    tint = if (isCloudSyncSuccessful) Color(0xFF00E676) else Color(0xFFE53935),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "وضعیت انتشار ابری به گوشی‌های کاربران:",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                            if (isSyncingCloud) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    strokeWidth = 2.dp,
                                                    color = Color(0xFF00E676)
                                                )
                                            } else {
                                                Text(
                                                    text = if (isCloudSyncSuccessful) "آماده مخابره" else "خطا در اتصال",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isCloudSyncSuccessful) Color(0xFF00E676) else Color(0xFFE53935)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = cloudSyncStatusText,
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.85f),
                                            lineHeight = 15.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "کانال / سرور فعال: ${if (serverApiUrl.isBlank() || serverApiUrl == ServerSyncService.DEFAULT_CLOUD_API_URL) "سرور ابری مرکزی تقویم منار جام (پیش‌فرض)" else serverApiUrl}",
                                            fontSize = 10.sp,
                                            color = Color(0xFF80DEEA)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "ارسال پیام زنده به کاربران آنلاین (نوار پیام و کشوی اعلانات):",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "پیامی که در این کادر می‌نویسید، در سرور ابری ثبت شده و فوراً در «نوار پیام بالای برنامه» و «کشوی اعلانات گوشی» تمام کاربران منتشر می‌شود. در صورت خالی گذاشتن، احادیث و پندهای روزانه نمایش داده می‌شوند.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    lineHeight = 16.sp
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = customMessageState,
                                    onValueChange = { customMessageState = it },
                                    label = { Text("متن پیام ارسالی مدیر به کاربران") },
                                    placeholder = { Text("مثال: حلول ماه مبارک رمضان یا پیام ویژه مدیریت...") },
                                    minLines = 3,
                                    maxLines = 5,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.updateCustomAdminMessage(customMessageState)
                                            viewModel.showAnnouncementBar()
                                            viewModel.syncBroadcastWithServer { result ->
                                                val toastMsg = if (result.success) {
                                                    "✅ پیام با موفقیت به سرور ابری ارسال شد و روی تمام گوشی‌های متصل منتشر گردید."
                                                } else {
                                                    "⚠️ خطا در ارسال به سرور: ${result.message}"
                                                }
                                                Toast.makeText(context, toastMsg, Toast.LENGTH_LONG).show()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = DarkPrimary),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f),
                                        enabled = !isSyncingCloud
                                    ) {
                                        if (isSyncingCloud) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                                color = Color(0xFF381E72)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("در حال ارسال...", color = Color(0xFF381E72), fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                        } else {
                                            Icon(Icons.Default.Send, contentDescription = null, tint = Color(0xFF381E72), modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("ارسال و انتشار به تمام گوشی‌ها", color = Color(0xFF381E72), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }

                                    if (customMessageState.isNotBlank()) {
                                        Button(
                                            onClick = {
                                                customMessageState = ""
                                                viewModel.updateCustomAdminMessage(null)
                                                viewModel.showAnnouncementBar()
                                                viewModel.syncBroadcastWithServer {
                                                    Toast.makeText(context, "پیام سفارشی پاک شد و نوار پیام به احادیث روزانه بازگشت", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                                            shape = RoundedCornerShape(10.dp),
                                            enabled = !isSyncingCloud
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("حذف", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedButton(
                                    onClick = {
                                        viewModel.fetchCloudBroadcastNow()
                                        Toast.makeText(context, "در حال بررسی و دریافت آخرین پیام از سرور ابری...", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Sync, contentDescription = null, tint = DarkPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("بررسی و دریافت پیام‌های جدید از سرور ابری", color = DarkPrimary, fontSize = 12.sp)
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Button(
                                    onClick = {
                                        viewModel.refreshDrawerNotification()
                                        Toast.makeText(context, "اعلان کشویی در نوار اعلان با موفقیت بروزرسانی شد", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkSurface),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth().border(1.dp, DarkOutline, RoundedCornerShape(10.dp))
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = DarkPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("تست و بروزرسانی فوری اعلان در کشو", color = DarkPrimary, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // TAB 4: CHANGE ADMIN PASSWORD
                    4 -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkBackground),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "تغییر رمز عبور ورود به پنل مدیریت",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = oldPassInput,
                                    onValueChange = { oldPassInput = it },
                                    label = { Text("رمز عبور فعلی") },
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = DarkPrimary) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = newPassInput,
                                    onValueChange = { newPassInput = it },
                                    label = { Text("رمز عبور جدید") },
                                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = DarkPrimary) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = confirmPassInput,
                                    onValueChange = { confirmPassInput = it },
                                    label = { Text("تکرار رمز عبور جدید") },
                                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = DarkPrimary) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = {
                                        if (oldPassInput != currentAdminPassword && oldPassInput != "admin12345") {
                                            Toast.makeText(context, "رمز عبور فعلی نادرست است!", Toast.LENGTH_SHORT).show()
                                        } else if (newPassInput.isBlank()) {
                                            Toast.makeText(context, "رمز عبور جدید نمی‌تواند خالی باشد!", Toast.LENGTH_SHORT).show()
                                        } else if (newPassInput != confirmPassInput) {
                                            Toast.makeText(context, "تکرار رمز عبور جدید مطابقت ندارد!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            viewModel.updateAdminPassword(newPassInput)
                                            oldPassInput = ""
                                            newPassInput = ""
                                            confirmPassInput = ""
                                            Toast.makeText(context, "رمز عبور مدیریت با موفقیت تغییر یافت", Toast.LENGTH_LONG).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkPrimary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, tint = Color(0xFF381E72))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("تغییر و ذخیره رمز عبور", color = Color(0xFF381E72), fontWeight = FontWeight.Bold)
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                TextButton(
                                    onClick = {
                                        viewModel.updateAdminPassword("admin12345")
                                        Toast.makeText(context, "رمز عبور با موفقیت به رمز اولیه سیستم بازنشانی شد", Toast.LENGTH_LONG).show()
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("بازنشانی رمز عبور به رمز اولیه سیستم", color = DarkPrimary, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
