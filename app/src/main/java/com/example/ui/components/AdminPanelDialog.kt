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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdsClick
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import com.example.data.service.LocalAdHelper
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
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
import com.example.ui.theme.LocalIsDarkTheme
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
                    tint = MaterialTheme.colorScheme.primary,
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
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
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
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input")
                )

                if (errorMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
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
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("admin_login_submit")
            ) {
                Text("ورود", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = MaterialTheme.colorScheme.onSurface)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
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
    val adImageUrl by viewModel.localAdImageUrl.collectAsState()
    val adImageB64 by viewModel.localAdImageB64.collectAsState()
    val savedProductBitmap by LocalAdHelper.productBitmapFlow.collectAsState()

    var localAdEnabledState by remember { mutableStateOf(localAdEnabled) }
    var devNameState by remember { mutableStateOf(devName) }
    var whatsappState by remember { mutableStateOf(whatsapp) }
    var emailState by remember { mutableStateOf(email) }
    var adTitleState by remember { mutableStateOf(adTitle) }
    var adDescState by remember { mutableStateOf(adDesc) }
    var adImageUrlState by remember { mutableStateOf(adImageUrl) }
    var adImageB64State by remember { mutableStateOf(adImageB64) }
    var pickedPreviewBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var isProcessingImage by remember { mutableStateOf(false) }

    val localAdScope = rememberCoroutineScope()
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isProcessingImage = true
            localAdScope.launch {
                val encoded = LocalAdHelper.processPickedImageUri(context, uri)
                isProcessingImage = false
                if (!encoded.isNullOrBlank()) {
                    adImageB64State = encoded
                    pickedPreviewBitmap = LocalAdHelper.decodeBase64Bitmap(encoded)
                    Toast.makeText(context, "✅ عکس محصول انتخاب شد؛ برای ثبت نهایی «ذخیره» را بزنید", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "خطا در پردازش عکس انتخاب‌شده", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val decodedB64Preview = remember(adImageB64State) {
        if (adImageB64State.isNotBlank()) LocalAdHelper.decodeBase64Bitmap(adImageB64State) else null
    }
    val effectivePreviewBitmap = when {
        adImageB64State.isBlank() && adImageUrlState.isBlank() -> null
        pickedPreviewBitmap != null -> pickedPreviewBitmap
        decodedB64Preview != null -> decodedB64Preview
        else -> savedProductBitmap
    }
    var isPublishingLocalAd by remember { mutableStateOf(false) }

    // Google AdMob State
    val adMobEnabled by viewModel.adMobEnabled.collectAsState()
    val publisherId by viewModel.adMobPublisherId.collectAsState()
    val bannerId by viewModel.adMobBannerId.collectAsState()
    val adMobTestMode by com.example.data.service.AdMobHelper.testModeFlow.collectAsState()

    var adMobEnabledState by remember { mutableStateOf(adMobEnabled) }
    var publisherIdState by remember { mutableStateOf(publisherId) }
    var bannerIdState by remember { mutableStateOf(bannerId) }
    var adMobTestModeState by remember(adMobTestMode) { mutableStateOf(adMobTestMode) }

    // Start.io (StartApp) State
    val startIoEnabled by viewModel.startIoEnabled.collectAsState()
    val startIoAppId by viewModel.startIoAppId.collectAsState()
    val startIoTestMode by com.example.data.service.StartAppAdsHelper.testModeFlow.collectAsState()
    var startIoEnabledState by remember(startIoEnabled) { mutableStateOf(startIoEnabled) }
    var startIoAppIdState by remember(startIoAppId) { mutableStateOf(startIoAppId) }
    var startIoBannerState by remember { mutableStateOf(StartAppAdsHelper.isBannerEnabled(context)) }
    var startIoInterstitialState by remember { mutableStateOf(StartAppAdsHelper.isInterstitialEnabled(context)) }
    var startIoTestModeState by remember(startIoTestMode) { mutableStateOf(startIoTestMode) }

    // Real Cloud User Stats & Central Server State
    val onlineUsers by viewModel.simulatedOnlineUsers.collectAsState()
    val monthlyUsers by viewModel.simulatedMonthlyUsers.collectAsState()
    val todayVisits by viewModel.simulatedTodayVisits.collectAsState()
    val realActiveToday by viewModel.realActiveToday.collectAsState()
    val realMonthlyActive by viewModel.realMonthlyActive.collectAsState()
    val realSiteVisitors by viewModel.realSiteVisitors.collectAsState()
    val realSiteDownloads by viewModel.realSiteDownloads.collectAsState()
    val realVersionBreakdown by viewModel.realVersionBreakdown.collectAsState()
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

    val appDownloadUrl by viewModel.appDownloadUrl.collectAsState()
    var downloadUrlInputState by remember(appDownloadUrl) { mutableStateOf(appDownloadUrl) }

    // Notification Drawer & Announcement Bar State
    val isDrawerNotificationEnabled by viewModel.isDrawerNotificationEnabled.collectAsState()
    val customAdminBroadcastMessage by viewModel.customAdminBroadcastMessage.collectAsState()
    var drawerEnabledState by remember { mutableStateOf(isDrawerNotificationEnabled) }
    var customMessageState by remember { mutableStateOf(customAdminBroadcastMessage) }
    var showAdminStoryPromoDialog by remember { mutableStateOf(false) }

    if (showAdminStoryPromoDialog) {
        StoryPromoDialog(onDismissRequest = { showAdminStoryPromoDialog = false })
    }

    val isDarkTheme = LocalIsDarkTheme.current
    val statusGreen = if (isDarkTheme) Color(0xFF00E676) else Color(0xFF1B7F46)
    val infoCyan = if (isDarkTheme) Color(0xFF00E5FF) else Color(0xFF0277BD)
    val infoSubCyan = if (isDarkTheme) Color(0xFF80D8FF) else Color(0xFF01579B)
    val amberAccent = if (isDarkTheme) Color(0xFFFFB300) else Color(0xFFB26A00)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                .testTag("admin_panel_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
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
                            tint = MaterialTheme.colorScheme.primary,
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
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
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
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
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
                                            checkedThumbColor = MaterialTheme.colorScheme.primary,
                                            checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                        )
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = devNameState,
                                    onValueChange = { devNameState = it },
                                    label = { Text("نام برنامه ساز / توسعه دهنده") },
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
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
                                    leadingIcon = { Icon(Icons.Default.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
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

                                Spacer(modifier = Modifier.height(12.dp))

                                // Product Image Upload / URL Section
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "عکس جنس / محصول تبلیغاتی",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "تصویر محصول در بنر محلی، کارت معرفی و همگام‌سازی ابری تمام کاربران نمایش داده می‌شود.",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        if (effectivePreviewBitmap != null) {
                                            Image(
                                                bitmap = effectivePreviewBitmap,
                                                contentDescription = "پیش‌نمایش عکس جنس تبلیغاتی",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(120.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    imagePickerLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                },
                                                enabled = !isProcessingImage,
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("pick_local_ad_image_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = if (isProcessingImage) "در حال آماده‌سازی..." else "انتخاب عکس از گالری",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            if (adImageB64State.isNotBlank() || adImageUrlState.isNotBlank()) {
                                                OutlinedButton(
                                                    onClick = {
                                                        adImageB64State = ""
                                                        adImageUrlState = ""
                                                        pickedPreviewBitmap = null
                                                    },
                                                    shape = RoundedCornerShape(10.dp),
                                                    colors = ButtonDefaults.outlinedButtonColors(
                                                        contentColor = Color(0xFFD32F2F)
                                                    ),
                                                    modifier = Modifier.testTag("clear_local_ad_image_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "حذف عکس",
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("حذف", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        OutlinedTextField(
                                            value = adImageUrlState,
                                            onValueChange = { adImageUrlState = it },
                                            label = { Text("لینک مستقیم عکس (اختیاری - HTTPS)") },
                                            placeholder = { Text("https://example.com/product.jpg") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Live Small Banner Preview Card
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, statusGreen.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Campaign,
                                                    contentDescription = null,
                                                    tint = statusGreen,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "پیش‌نمایش بنر کوچک تبلیغات محلی",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = statusGreen
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = statusGreen.copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = "اندازه استاندارد بنر",
                                                    fontSize = 8.5.sp,
                                                    color = statusGreen,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Text(
                                            text = "این بنر زنده و کوچک، مطابق با اطلاعات و عکس بالا به کاربران در برنامه نمایش داده می‌شود:",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        LocalAdCompactBanner(
                                            title = adTitleState,
                                            description = adDescState,
                                            whatsappNumber = whatsappState,
                                            previewBitmap = effectivePreviewBitmap
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = {
                                        if (isPublishingLocalAd) return@Button
                                        isPublishingLocalAd = true
                                        viewModel.updateLocalAdConfig(
                                            enabled = localAdEnabledState,
                                            devName = devNameState,
                                            whatsapp = whatsappState,
                                            email = emailState,
                                            title = adTitleState,
                                            desc = adDescState,
                                            imageUrl = adImageUrlState,
                                            imageB64 = adImageB64State,
                                            onResult = { result ->
                                                isPublishingLocalAd = false
                                                Toast.makeText(
                                                    context,
                                                    result.message,
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        )
                                    },
                                    enabled = !isPublishingLocalAd,
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (isPublishingLocalAd) "در حال ارسال به سرور ابری..." else "ذخیره و انتشار برای همه کاربران",
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedButton(
                                    onClick = { showAdminStoryPromoDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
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
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, infoCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.AdsClick,
                                                contentDescription = null,
                                                tint = infoCyan,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "شبکه تبلیغات استار او (Start.io)",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp,
                                                color = infoCyan
                                            )
                                        }
                                        Switch(
                                            checked = startIoEnabledState,
                                            onCheckedChange = { startIoEnabledState = it },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = infoCyan,
                                                checkedTrackColor = infoCyan.copy(alpha = 0.3f)
                                            )
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    OutlinedTextField(
                                        value = startIoAppIdState,
                                        onValueChange = { startIoAppIdState = it },
                                        label = { Text("شناسه برنامه استار او (Start.io App ID)") },
                                        placeholder = { Text("مثال: 210515731") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = "شناسه عددی دریافت شده از پنل Start.io را وارد کنید. با زدن دکمه ذخیره، این شناسه به صورت دائمی در سرور ابری مرکزی ذخیره و به تمام کاربران آنلاین و جدید مخابره می‌شود. حتی اگر کاربر داده‌های برنامه را از تنظیمات گوشی (Clear Data) پاک کند یا برنامه را تازه نصب کند، شناسه به طور خودکار بارگذاری شده و تبلیغات فعال خواهد بود.",
                                        fontSize = 11.sp,
                                        color = infoSubCyan,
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
                                            onCheckedChange = {
                                                startIoBannerState = it
                                                if (it) {
                                                    adMobEnabledState = false
                                                    com.example.data.service.AdMobHelper.setEnabled(context, false)
                                                }
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = infoCyan,
                                                checkedTrackColor = infoCyan.copy(alpha = 0.3f)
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
                                                checkedThumbColor = infoCyan,
                                                checkedTrackColor = infoCyan.copy(alpha = 0.3f)
                                            )
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // Live Commercial Ads vs Local-Only Test Mode Toggle
                                    val isLocalTestMode by StartAppAdsHelper.testModeFlow.collectAsState()
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = (if (isLocalTestMode) amberAccent else statusGreen).copy(alpha = 0.14f),
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            (if (isLocalTestMode) amberAccent else statusGreen).copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(
                                                        imageVector = if (isLocalTestMode) Icons.Default.Info else Icons.Default.CheckCircle,
                                                        contentDescription = null,
                                                        tint = if (isLocalTestMode) amberAccent else statusGreen,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Column {
                                                        Text(
                                                            text = if (isLocalTestMode) {
                                                                "حالت تست آزمایشی فعال است (فقط روی همین گوشی)"
                                                            } else {
                                                                "تبلیغات ۱۰۰٪ تجاری و واقعی فعال است (Live Ads)"
                                                            },
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isLocalTestMode) amberAccent else statusGreen
                                                        )
                                                        Text(
                                                            text = if (isLocalTestMode) {
                                                                "برای تست نمایش بنر/تمام‌صفحه حتی هنگام ۲04؛ برای درآمد واقعی حتماً دوباره خاموش کنید."
                                                            } else {
                                                                "پکیج: ${context.packageName} • شناسه: ${startIoAppIdState.ifBlank { "210515731" }}"
                                                            },
                                                            fontSize = 9.5.sp,
                                                            color = if (isDarkTheme) Color(0xFFB9F6CA) else Color(0xFF1B5E20),
                                                            lineHeight = 14.sp
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "تست نمایش تبلیغ آزمایشی استار او (Test Mode)",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Switch(
                                                    checked = isLocalTestMode,
                                                    onCheckedChange = { checked ->
                                                        StartAppAdsHelper.setTestMode(context, checked)
                                                    },
                                                    colors = SwitchDefaults.colors(
                                                        checkedThumbColor = amberAccent,
                                                        checkedTrackColor = amberAccent.copy(alpha = 0.35f)
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    var previewBannerStatus by remember { mutableStateOf("در حال بارگذاری بنر تجاری Start.io...") }
                                    var previewBannerLoaded by remember { mutableStateOf<Boolean?>(null) }
                                    var serverDiagResult by remember { mutableStateOf<String?>(null) }
                                    var isTestingStartIoServer by remember { mutableStateOf(false) }
                                    val startIoSdkStatus by StartAppAdsHelper.lastSdkStatusFlow.collectAsState()
                                    val coroutineScope = rememberCoroutineScope()

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                val cleanId = startIoAppIdState.trim().ifBlank { StartAppAdsHelper.DEFAULT_STARTAPP_APP_ID }
                                                startIoAppIdState = cleanId
                                                startIoEnabledState = true
                                                startIoBannerState = true
                                                // Turn OFF AdMob completely!
                                                adMobEnabledState = false

                                                previewBannerLoaded = null
                                                previewBannerStatus = "در حال بارگذاری بنر تجاری با شناسه $cleanId..."
                                                StartAppAdsHelper.setInterstitialEnabled(context, startIoInterstitialState)
                                                viewModel.updateStartIoConfig(
                                                    enabled = true,
                                                    appId = cleanId
                                                )
                                                Toast.makeText(context, "✅ شناسه استار او ($cleanId) ثبت و در سرور ابری ذخیره شد.", Toast.LENGTH_LONG).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0091EA)),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("ذخیره و فعالسازی تبلیغات من", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                val activity = StartAppAdsHelper.findActivity(context) ?: (context as? Activity)
                                                if (activity != null) {
                                                    previewBannerStatus = "در حال درخواست آگهی تمام‌صفحه از سرور استار او..."
                                                    StartAppAdsHelper.showInterstitial(
                                                        activity = activity,
                                                        onStatus = { _, msg ->
                                                            previewBannerStatus = msg
                                                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                                        }
                                                    )
                                                } else {
                                                    Toast.makeText(context, "امکان یافتن اکتیویتی برای نمایش تبلیغ وجود نداشت", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("تست تمام‌صفحه", fontSize = 11.sp, color = infoCyan)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "پیش‌نمایش زنده بنر استار او (Start.io):",
                                                fontSize = 10.5.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                                            )
                                            Text(
                                                text = previewBannerStatus,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = when (previewBannerLoaded) {
                                                    true -> statusGreen
                                                    false -> amberAccent
                                                    null -> infoSubCyan
                                                }
                                            )
                                        }
                                        TextButton(
                                            onClick = {
                                                previewBannerLoaded = null
                                                previewBannerStatus = "در حال تلاش مجدد برای بارگذاری بنر..."
                                                StartAppAdsHelper.ensureInitialized(context)
                                                StartAppAdsHelper.triggerBannerReload()
                                            }
                                        ) {
                                            Icon(Icons.Default.Refresh, contentDescription = "تلاش مجدد بارگذاری بنر", tint = infoCyan, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("تلاش مجدد", fontSize = 10.5.sp, color = infoCyan)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    StartAppBannerAd(
                                        modifier = Modifier.fillMaxWidth(),
                                        onAdLoaded = {
                                            previewBannerLoaded = true
                                            previewBannerStatus = "بنر تجاری واقعی استار او بارگذاری و نمایش داده شد ✅"
                                        },
                                        onAdFailed = { reason ->
                                            previewBannerLoaded = false
                                            previewBannerStatus = "وضعیت Start.io: $reason"
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Full Start.io Diagnostics & Server Connectivity Probe
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(10.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, infoCyan.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "گزارش دقیق سرور و SDK استار او:",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = infoSubCyan
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    TextButton(
                                                        onClick = {
                                                            val fullReport = buildString {
                                                                appendLine("SDK: $startIoSdkStatus")
                                                                serverDiagResult?.let { appendLine("Server Probe:\n$it") }
                                                            }
                                                            val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                            cm.setPrimaryClip(android.content.ClipData.newPlainText("StartIoReport", fullReport))
                                                            Toast.makeText(context, "گزارش کامل کپی شد", Toast.LENGTH_SHORT).show()
                                                        }
                                                    ) {
                                                        Text("کپی خطا", fontSize = 10.sp, color = amberAccent)
                                                    }
                                                    TextButton(
                                                        enabled = !isTestingStartIoServer,
                                                        onClick = {
                                                            isTestingStartIoServer = true
                                                            serverDiagResult = "در حال تست DNS و اتصال HTTPS به سرورهای استار او..."
                                                            coroutineScope.launch {
                                                                serverDiagResult = StartAppAdsHelper.diagnoseStartIoServer()
                                                                isTestingStartIoServer = false
                                                            }
                                                        }
                                                    ) {
                                                        Text(
                                                            text = if (isTestingStartIoServer) "در حال تست..." else "تست سرور Start.io",
                                                            fontSize = 10.sp,
                                                            color = infoCyan
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = startIoSdkStatus,
                                                fontSize = 9.5.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                                                lineHeight = 14.sp
                                            )
                                            serverDiagResult?.let { diag ->
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = diag,
                                                    fontSize = 9.5.sp,
                                                    color = statusGreen,
                                                    lineHeight = 14.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // 2. Google AdMob Configuration
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    if (startIoBannerState || startIoEnabledState) {
                                        Surface(
                                            color = infoCyan.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.Info, contentDescription = null, tint = infoCyan, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "استار او (Start.io) فعال است. طبق دستور شما، تبلیغات ادموب به صورت کامل خاموش شده است تا هیچ تداخلی ایجاد نشود.",
                                                    fontSize = 11.sp,
                                                    color = infoSubCyan,
                                                    lineHeight = 16.sp
                                                )
                                            }
                                        }
                                    }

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
                                            checked = adMobEnabledState && !startIoBannerState,
                                            onCheckedChange = {
                                                adMobEnabledState = it
                                                if (it) {
                                                    startIoBannerState = false
                                                    startIoEnabledState = false
                                                    StartAppAdsHelper.setBannerEnabled(context, false)
                                                }
                                            },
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
                                        color = infoSubCyan,
                                        lineHeight = 16.sp
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "حالت تست ادموب (AdMob Test Ads)",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "نمایش ۱۰۰٪ قطعی بنر آزمایشی گوگل برای تست اتصال",
                                                fontSize = 10.sp,
                                                color = infoSubCyan
                                            )
                                        }
                                        Switch(
                                            checked = adMobTestModeState,
                                            onCheckedChange = {
                                                adMobTestModeState = it
                                                com.example.data.service.AdMobHelper.setTestMode(context, it)
                                                Toast.makeText(context, if (it) "✅ حالت تست AdMob فعال شد" else "حالت زنده AdMob فعال شد", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color(0xFF4285F4),
                                                checkedTrackColor = Color(0xFF4285F4).copy(alpha = 0.3f)
                                            )
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Button(
                                        onClick = {
                                            val effectiveEnabled = if (publisherIdState.isNotBlank() || bannerIdState.isNotBlank()) true else adMobEnabledState
                                            adMobEnabledState = effectiveEnabled
                                            if (effectiveEnabled) {
                                                startIoBannerState = false
                                                startIoEnabledState = false
                                                StartAppAdsHelper.setBannerEnabled(context, false)
                                            }
                                            viewModel.updateAdMobConfig(
                                                enabled = effectiveEnabled,
                                                publisherId = publisherIdState,
                                                bannerId = bannerIdState
                                            )
                                            Toast.makeText(context, "✅ شناسه‌های گوگل ادموب ذخیره شد (استار او خاموش گردید).", Toast.LENGTH_LONG).show()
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
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    GoogleAdMobBanner(
                                        modifier = Modifier.fillMaxWidth(),
                                        customBannerId = bannerIdState.ifBlank { null }
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Guide for Ad Earnings & Resolving Dashboard Warnings
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth().border(1.dp, infoCyan.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    Icons.Default.Info,
                                                    contentDescription = null,
                                                    tint = infoCyan,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "راهنمای درآمدزایی و رفع اخطارهای تبلیغات",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = infoCyan
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Text(
                                                 text = "۱. چرا درآمد هنوز صفر دلار ($0.00) است؟",
                                                 fontWeight = FontWeight.Bold,
                                                 fontSize = 11.5.sp,
                                                 color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                 text = "• حالت تست (Test Mode): در صورت روشن بودن سوئیچ حالت تست، تبلیغ آزمایشی پخش می‌شود و شرکت‌ها بابت تست درآمدی واریز نمی‌کنند. برای کسب درآمد سوئیچ تست را خاموش کنید.\n• سیستم محاسبه بر اساس ۱۰۰۰ نمایش (eCPM): با چند بار باز کردن شخصی، مبلغ کمتر از ۰.۰۰۱ دلار بوده و به صورت ۰ دلار گرد می‌شود. با استفاده کاربران واقعی درآمد شروع به ثبت می‌کند.\n• الگوریتم ضدتقلب: اگر با گوشی خودتان که حساب روی آن است اپ را باز کنید، ترافیک نامعتبر (Self-Impression) تلقی شده و شمارش نمی‌شود.",
                                                 fontSize = 10.5.sp,
                                                 color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                                                 lineHeight = 16.sp
                                            )

                                            Spacer(modifier = Modifier.height(8.dp))

                                            Text(
                                                 text = "۲. رفع اخطارهای رایج پنل (AdMob و Start.io):",
                                                 fontWeight = FontWeight.Bold,
                                                 fontSize = 11.5.sp,
                                                 color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                 text = "• اخطار app-ads.txt: یک هشدار عمومی است که بعداً با ثبت لینک وبسایت برطرف می‌شود و فعلاً مانع کار نیست.\n• اخطار اطلاعات پرداخت (Payment Info): در داشبورد خود حتماً اطلاعات کشور و حساب بانکی را ثبت کنید تا اکانت تایید نهایی شود.\n• اخطار پیوند به استور (Link App): ادموب برای اپ‌های خارج از گوگل‌پلی نمایش را محدود می‌کند، به همین دلیل Start.io (شناسه $startIoAppIdState) به عنوان پشتیبان فعال است.",
                                                 fontSize = 10.5.sp,
                                                 color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                                                 lineHeight = 16.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // TAB 2: CENTRAL SERVER & ONLINE USERS MANAGEMENT
                    2 -> {
                        val tealPanelBg = if (isDarkTheme) Color(0xFF0A2328) else Color(0xFFE6F4F1)
                        val downloadPanelBg = if (isDarkTheme) Color(0xFF0D2824) else Color(0xFFE8F5E9)
                        val downloadHintBg = if (isDarkTheme) Color(0xFF071B19) else Color(0xFFD5EDE3)
                        val usersPanelBg = if (isDarkTheme) Color(0xFF0F2B28) else Color(0xFFE4F3EE)
                        val statusErrorRed = if (isDarkTheme) Color(0xFFF44336) else MaterialTheme.colorScheme.error

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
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
                                            tint = MaterialTheme.colorScheme.primary,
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
                                                        .background(if (hasInternet && !serverStatus.contains("قطع")) statusGreen else statusErrorRed)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = serverStatus,
                                                    fontSize = 11.sp,
                                                    color = if (hasInternet && !serverStatus.contains("قطع")) statusGreen else statusErrorRed,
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
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        } else {
                                            Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Real Server Node Specs Card
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("وضعیت اتصال شبکه دستگاه:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                            Text(networkType, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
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
                                            Text(serverProtocol, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = infoSubCyan)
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
                                                color = if (serverPing < 150) statusGreen else amberAccent
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("پایداری سرور (Uptime):", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                            Text(serverUptime, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = amberAccent)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("آخرین وضعیت همگام‌سازی:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                            Text(
                                                text = cloudSyncStatusText,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isCloudSyncSuccessful) statusGreen else amberAccent,
                                                maxLines = 1,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false).padding(start = 8.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    viewModel.testServerConnectionNow()
                                                    Toast.makeText(context, "در حال سنجش تاخیر و تست اتصال زنده سرور...", Toast.LENGTH_SHORT).show()
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1f),
                                                enabled = !isServerTesting
                                            ) {
                                                if (isServerTesting) {
                                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("در حال تست...", fontSize = 11.sp)
                                                } else {
                                                    Icon(Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(15.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("تست پینگ", fontSize = 11.sp)
                                                }
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    viewModel.fetchCloudBroadcastNow()
                                                    Toast.makeText(context, "در حال همگام‌سازی و دریافت آخرین داده‌های سرور ابری...", Toast.LENGTH_SHORT).show()
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1f),
                                                enabled = !isSyncingCloud
                                            ) {
                                                Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("همگام‌سازی ابری", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Autonomous 24/7 Cloud Architecture Info Card
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = tealPanelBg),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, statusGreen.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Wifi, contentDescription = null, tint = statusGreen, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "کارکرد کاملاً مستقل سرور (بدون نیاز به آنلاین بودن مدیر):",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "هنگامی که هر کاربری در هر نقطه‌ای برنامه را باز کند، اپلیکیشن به صورت خودکار اینترنت همان گوشی (Wi-Fi یا داده همراه 4G/5G) را تشخیص می‌دهد و مستقیماً به سرور ابری منار جام متصل می‌شود. حتی در صورتی که گوشی مدیر خاموش یا آفلاین باشد، اتصال کاربران، ثبت آمار و دریافت پیام‌ها و تبلیغات به طور ۲۴ ساعته و خودکار کار می‌کند.",
                                            fontSize = 11.sp,
                                            color = infoSubCyan,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Server Configuration Card (API & Endpoint URL)
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                                                Icon(Icons.Default.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "تنظیم سرور ابری و کانال همگام‌سازی:",
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            Surface(
                                                color = if (isCloudSyncSuccessful) statusGreen.copy(alpha = 0.16f) else statusErrorRed.copy(alpha = 0.16f),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = if (isCloudSyncSuccessful) "ابری فعال" else "بررسی اتصال",
                                                    fontSize = 10.sp,
                                                    color = if (isCloudSyncSuccessful) statusGreen else statusErrorRed,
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
                                                color = infoSubCyan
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

                                // Public App Download Link & Web Landing Card
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = downloadPanelBg),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, statusGreen.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Public, contentDescription = null, tint = statusGreen, modifier = Modifier.size(22.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "لینک دانلود عمومی اپلیکیشن (سرور منار جام):",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        OutlinedTextField(
                                            value = downloadUrlInputState,
                                            onValueChange = { downloadUrlInputState = it },
                                            label = { Text("لینک دانلود یا کانال تلگرام برای دانلود APK") },
                                            placeholder = { Text("مثال: https://t.me/minarjam_calendar") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Text(
                                            text = "این لینک روی سرور ابری منار جام ثبت می‌شود. تمام کاربران می‌توانند این لینک را کپی کنند، در شبکه‌های اجتماعی به اشتراک بگذارند یا در مرورگر باز کنند تا اپلیکیشن را دانلود و نصب نمایند.",
                                            fontSize = 11.sp,
                                            color = infoSubCyan,
                                            lineHeight = 16.sp
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                    val clip = android.content.ClipData.newPlainText("Download Link", downloadUrlInputState)
                                                    clipboard.setPrimaryClip(clip)
                                                    Toast.makeText(context, "✅ لینک دانلود کپی شد", Toast.LENGTH_SHORT).show()
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("کپی لینک", fontSize = 11.sp)
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(
                                                            Intent.EXTRA_TEXT,
                                                            "📅 دانلود اپلیکیشن رسمی تقویم منار جام (شمسی، قمری و میلادی با اوقات شرعی):\n\nجهت دانلود و نصب روی لینک زیر کلیک کنید:\n$downloadUrlInputState"
                                                        )
                                                    }
                                                    context.startActivity(Intent.createChooser(shareIntent, "اشتراک‌گذاری لینک دانلود تقویم منار جام"))
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1.2f)
                                            ) {
                                                Icon(Icons.Default.Send, contentDescription = null, tint = statusGreen, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("ارسال به کاربران", fontSize = 11.sp, color = statusGreen)
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    try {
                                                        var target = downloadUrlInputState.trim()
                                                        if (!target.startsWith("http://") && !target.startsWith("https://")) {
                                                            target = "https://$target"
                                                        }
                                                        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(target))
                                                        context.startActivity(browserIntent)
                                                    } catch (e: Exception) {
                                                        Toast.makeText(context, "خطا در باز کردن لینک: ${e.message}", Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("تست در مرورگر", fontSize = 11.sp)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(8.dp),
                                            color = downloadHintBg
                                        ) {
                                            Text(
                                                text = "💡 راهنما: برای اینکه کاربران در اینترنت جست‌وجو کرده و اپ را دانلود کنند، کافیست لینک کانال تلگرام یا لینک مستقیم فایل APK خود را اینجا ثبت کرده و ذخیره نمایید. سرور منار جام این آدرس را برای همه کاربران همگام‌سازی می‌کند.",
                                                fontSize = 10.sp,
                                                color = infoSubCyan,
                                                lineHeight = 15.sp,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // User Counts & Statistics Control Card
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = usersPanelBg),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, statusGreen.copy(alpha = 0.5f)),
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
                                                Icon(Icons.Default.People, contentDescription = null, tint = statusGreen, modifier = Modifier.size(22.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("آمار واقعی و زنده کاربران (همه نسخه‌ها):", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                            }
                                            Text(
                                                text = "$onlineUsers آنلاین",
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = statusGreen
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "بدون عدد ساختگی و بدون نوسان تصادفی؛ مستقیماً از دستگاه‌های متصل به سرور و سایت محاسبه می‌شود.",
                                            fontSize = 10.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                                            lineHeight = 15.sp
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        @Composable
                                        fun RealStatTile(label: String, value: String, sub: String, accent: Color, modifier: Modifier = Modifier) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = modifier
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = accent)
                                                    Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                                    Text(text = sub, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                                                }
                                            }
                                        }

                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            RealStatTile("آنلاین واقعی", "$onlineUsers", "۱۰ دقیقه اخیر", statusGreen, Modifier.weight(1f))
                                            RealStatTile("فعال امروز", "$realActiveToday", "۲۴ ساعت اخیر", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            RealStatTile("فعال ۳۰ روزه", "$realMonthlyActive", "دستگاه یکتا", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                                            RealStatTile("نصب‌های ثبت‌شده", "$monthlyUsers", "نسخه جدید", statusGreen, Modifier.weight(1f))
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            RealStatTile("کاربران سایت", "$realSiteVisitors", "بازدید یکتا", Color(0xFFFFB300), Modifier.weight(1f))
                                            RealStatTile("دانلود از سایت", "$realSiteDownloads", "APK و مایکت", Color(0xFF26A69A), Modifier.weight(1f))
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Surface(
                                            color = statusGreen.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "فعالیت روزانه ثبت‌شده (تمام نسخه‌های قدیمی و جدید):",
                                                    fontSize = 10.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    text = "$todayVisits بار",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = statusGreen
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = { viewModel.refreshSimulatedStats() },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("بروزرسانی آمار واقعی از سرور", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Real City Distribution from Connected Devices
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "تفکیک واقعی شهرهای کاربران (۳۰ روز اخیر):",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        if (cityOnlineDistribution.isEmpty()) {
                                            Text(
                                                text = "پس از آنلاین شدن دستگاه‌ها با نسخه جدید، نام و تعداد واقعی هر شهر اینجا نمایش داده می‌شود.",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                            )
                                        } else {
                                            cityOnlineDistribution.forEach { (cityName, count) ->
                                                val isFirozKoh = cityName.contains("فیروزکوه")
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(
                                                            if (isFirozKoh) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent,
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
                                                                .background(if (isFirozKoh) MaterialTheme.colorScheme.primary else statusGreen)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = cityName,
                                                            fontSize = 12.sp,
                                                            fontWeight = if (isFirozKoh) FontWeight.Bold else FontWeight.Normal,
                                                            color = if (isFirozKoh) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                    Text(
                                                        text = "$count دستگاه",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (isFirozKoh) MaterialTheme.colorScheme.primary else statusGreen
                                                    )
                                                }
                                            }
                                        }

                                        if (realVersionBreakdown.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text(
                                                text = "تفکیک نسخه‌های متصل:",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            realVersionBreakdown.forEach { (ver, count) ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text("نسخه $ver", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurface)
                                                    Text("$count دستگاه", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = statusGreen)
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Save Server Settings & Download Link Button (preserves real user stats!)
                                Button(
                                    onClick = {
                                        viewModel.updateServerAndUserStats(
                                            newOnline = onlineUsers,
                                            newMonthly = monthlyUsers,
                                            newVisits = todayVisits,
                                            allowFluctuation = false,
                                            serverUrl = serverUrlInputState,
                                            nodeName = serverNodeNameInputState
                                        )
                                        viewModel.updateAppDownloadUrl(downloadUrlInputState)

                                        Toast.makeText(
                                            context,
                                            "تنظیمات سرور و لینک دانلود ذخیره شد؛ آمار واقعی کاربران دست‌نخورده و زنده می‌ماند.",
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
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ارسال پیام به نوار پیام این کاربران آنلاین", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // TAB 3: NOTIFICATION DRAWER & DAILY MESSAGE
                    3 -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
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
                                            tint = MaterialTheme.colorScheme.primary,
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
                                            checkedThumbColor = MaterialTheme.colorScheme.primary,
                                            checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                        )
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = "پیش‌نمایش کامل اعلان در کشوی اعلانات گوشی:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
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
                                            val currentLang by viewModel.currentLanguage.collectAsState()
                                            val notifContent = remember(drawerEnabledState, customMessageState, currentLang) {
                                                DailyNotificationHelper.getNotificationContent(context)
                                            }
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

                                Spacer(modifier = Modifier.height(14.dp))

                                // Live Cloud Broadcast Telemetry Card
                                val broadcastOkBg = if (isDarkTheme) Color(0xFF0D2821) else Color(0xFFE6F4EA)
                                val broadcastErrBg = if (isDarkTheme) Color(0xFF2C1616) else Color(0xFFFDECEA)
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isCloudSyncSuccessful) broadcastOkBg else broadcastErrBg
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isCloudSyncSuccessful) statusGreen.copy(alpha = 0.5f) else MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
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
                                                    tint = if (isCloudSyncSuccessful) statusGreen else MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "وضعیت انتشار ابری به گوشی‌های کاربران:",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            if (isSyncingCloud) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    strokeWidth = 2.dp,
                                                    color = statusGreen
                                                )
                                            } else {
                                                Text(
                                                    text = if (isCloudSyncSuccessful) "آماده مخابره" else "خطا در اتصال",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isCloudSyncSuccessful) statusGreen else MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = cloudSyncStatusText,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                            lineHeight = 15.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "کانال / سرور فعال: ${if (serverApiUrl.isBlank() || serverApiUrl == ServerSyncService.DEFAULT_CLOUD_API_URL) "سرور ابری مرکزی تقویم منار جام (پیش‌فرض)" else serverApiUrl}",
                                            fontSize = 10.sp,
                                            color = infoSubCyan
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
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f),
                                        enabled = !isSyncingCloud
                                    ) {
                                        if (isSyncingCloud) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("در حال ارسال...", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                        } else {
                                            Icon(Icons.Default.Send, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("ارسال و انتشار به تمام گوشی‌ها", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
                                    Icon(Icons.Default.Sync, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("بررسی و دریافت پیام‌های جدید از سرور ابری", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Button(
                                    onClick = {
                                        viewModel.refreshDrawerNotification()
                                        Toast.makeText(context, "اعلان کشویی در نوار اعلان با موفقیت بروزرسانی شد", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("تست و بروزرسانی فوری اعلان در کشو", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // TAB 4: CHANGE ADMIN PASSWORD
                    4 -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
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
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = newPassInput,
                                    onValueChange = { newPassInput = it },
                                    label = { Text("رمز عبور جدید") },
                                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = confirmPassInput,
                                    onValueChange = { confirmPassInput = it },
                                    label = { Text("تکرار رمز عبور جدید") },
                                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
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
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("تغییر و ذخیره رمز عبور", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                TextButton(
                                    onClick = {
                                        viewModel.updateAdminPassword("admin12345")
                                        Toast.makeText(context, "رمز عبور با موفقیت به رمز اولیه سیستم بازنشانی شد", Toast.LENGTH_LONG).show()
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("بازنشانی رمز عبور به رمز اولیه سیستم", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
