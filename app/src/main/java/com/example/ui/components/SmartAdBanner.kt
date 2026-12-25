package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.service.AdMobHelper
import com.example.data.service.ServerSyncService
import com.example.data.service.StartAppAdsHelper
import com.example.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay

enum class ActiveAdProvider {
    STARTAPP,
    ADMOB,
    LOCAL_SPONSOR
}

/**
 * Intelligent Smart Ad Banner Engine:
 * 1. Deferred initialization (350ms) for smooth startup.
 * 2. Respects rule: When Start.io is ON, AdMob stays strictly OFF.
 * 3. Automatic recovery: If Start.io fails transiently (network/no-fill),
 *    shows LocalAdCompactBanner as temporary fallback and retries Start.io automatically
 *    or as soon as internet reconnects.
 */
@Composable
fun SmartAdBanner(
    modifier: Modifier = Modifier,
    language: com.example.data.calendar.AppLanguage = com.example.data.calendar.AppLanguage.PERSIAN
) {
    val context = LocalContext.current
    val startAppEnabled by StartAppAdsHelper.bannerEnabledFlow.collectAsState()
    val startAppId by StartAppAdsHelper.appIdFlow.collectAsState()
    val reloadTrigger by StartAppAdsHelper.bannerReloadTrigger.collectAsState()
    val isSdkReady by StartAppAdsHelper.sdkReadyFlow.collectAsState()
    val adMobEnabled by AdMobHelper.enabledFlow.collectAsState()
    val localAdEnabled by com.example.data.service.LocalAdHelper.enabledFlow.collectAsState()

    // Strict rule: When Start.io is ON, AdMob MUST be OFF!
    val effectiveAdMob = adMobEnabled && !startAppEnabled

    var isReadyToLoad by remember { mutableStateOf(false) }
    var startAppFailed by remember(startAppEnabled, startAppId) { mutableStateOf(false) }
    var adMobFailed by remember(effectiveAdMob) { mutableStateOf(false) }
    var retryCount by remember(startAppEnabled, startAppId) { mutableStateOf(0) }

    // External reload triggers (e.g. internet regained, App ID synced, SDK init ready, or Admin retry)
    LaunchedEffect(reloadTrigger, isSdkReady) {
        if (reloadTrigger > 0 || isSdkReady) {
            startAppFailed = false
        }
    }

    // Automatic retry loop with faster recovery backoff (8s, 15s, 30s, then 60s while online)
    LaunchedEffect(startAppEnabled, startAppFailed, retryCount, startAppId) {
        if (startAppEnabled && startAppFailed) {
            val waitMs = when (retryCount) {
                0 -> 8_000L
                1 -> 15_000L
                2 -> 30_000L
                else -> 60_000L
            }
            delay(waitMs)
            if (ServerSyncService.isNetworkConnected(context)) {
                retryCount += 1
                startAppFailed = false
            }
        }
    }

    val currentProvider = when {
        startAppEnabled && !startAppFailed -> ActiveAdProvider.STARTAPP
        effectiveAdMob && !adMobFailed -> ActiveAdProvider.ADMOB
        else -> ActiveAdProvider.LOCAL_SPONSOR
    }

    // Defer heavy WebView ad container creation until initial calendar UI finishes settling
    LaunchedEffect(Unit) {
        delay(850)
        isReadyToLoad = true
    }

    if (!isReadyToLoad) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        contentAlignment = Alignment.Center
    ) {
        when (currentProvider) {
            ActiveAdProvider.STARTAPP -> {
                StartAppBannerAd(
                    modifier = Modifier.fillMaxWidth(),
                    onAdLoaded = {
                        startAppFailed = false
                        retryCount = 0
                    },
                    onAdFailed = {
                        startAppFailed = true
                    }
                )
            }

            ActiveAdProvider.ADMOB -> {
                if (effectiveAdMob) {
                    GoogleAdMobBanner(
                        modifier = Modifier.fillMaxWidth(),
                        onAdLoaded = {
                            adMobFailed = false
                        },
                        onAdFailed = {
                            adMobFailed = true
                        }
                    )
                } else if (localAdEnabled) {
                    LocalAdCompactBanner(
                        startAppId = startAppId,
                        language = language
                    )
                }
            }

            ActiveAdProvider.LOCAL_SPONSOR -> {
                if (localAdEnabled || startAppEnabled) {
                    LocalAdCompactBanner(
                        startAppId = startAppId,
                        language = language
                    )
                }
            }
        }
    }
}

/**
 * بنر کوچک تبلیغات محلی (Compact Local Sponsor Banner)
 * طراحی مدرن مطابق با استاندارد بنرهای تبلیغاتی موبایل (ارتفاع استاندارد ۵۰-۵۴ دی‌پی)
 * با نشان «تبلیغ»، عنوان بنر، توضیحات، دکمه اقدام سریع واتساپ/تماس
 */
@Composable
fun LocalAdCompactBanner(
    modifier: Modifier = Modifier,
    title: String? = null,
    description: String? = null,
    whatsappNumber: String? = null,
    startAppId: String? = null,
    language: com.example.data.calendar.AppLanguage = com.example.data.calendar.AppLanguage.PERSIAN,
    previewBitmap: ImageBitmap? = null,
    onContactClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val flowTitle by com.example.data.service.LocalAdHelper.titleFlow.collectAsState()
    val flowDesc by com.example.data.service.LocalAdHelper.descFlow.collectAsState()
    val flowWhatsapp by com.example.data.service.LocalAdHelper.whatsappFlow.collectAsState()
    val flowProductBitmap by com.example.data.service.LocalAdHelper.productBitmapFlow.collectAsState()

    val effectiveProductBitmap = previewBitmap ?: flowProductBitmap
    var showProductZoomDialog by remember { mutableStateOf(false) }

    val displayTitle = title?.takeIf { it.isNotBlank() } ?: flowTitle
    val displayDesc = description?.takeIf { it.isNotBlank() } ?: flowDesc
    val displayWhatsapp = whatsappNumber?.takeIf { it.isNotBlank() } ?: flowWhatsapp

    val handleContact = onContactClick ?: {
        val msg = when (language) {
            com.example.data.calendar.AppLanguage.PERSIAN -> "سلام، جهت سفارش تبلیغات در تقویم منار جام پیام می‌دهم: $displayTitle"
            com.example.data.calendar.AppLanguage.PASHTO -> "سلام، د منار جام تقویم کې د اعلانونو لپاره اړیکه نیسم: $displayTitle"
            com.example.data.calendar.AppLanguage.ARABIC -> "السلام عليكم، أتواصل بخصوص الإعلان في تقويم منارة جام: $displayTitle"
            com.example.data.calendar.AppLanguage.ENGLISH -> "Hello, contacting regarding ad in Minar-e-Jam Calendar: $displayTitle"
        }
        com.example.data.service.AdContactHelper.openWhatsAppOrDialer(
            context = context,
            rawPhone = displayWhatsapp,
            message = msg,
            language = language
        )
    }

    val isDarkTheme = LocalIsDarkTheme.current
    val bannerContainerColor = if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFF0F7FF)
    val bannerTitleColor = if (isDarkTheme) Color.White else Color(0xFF0F172A)
    val bannerDescColor = if (isDarkTheme) Color(0xFF90CAF9) else Color(0xFF0277BD)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .clickable { handleContact() },
        shape = RoundedCornerShape(10.dp),
        color = bannerContainerColor,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Brush.horizontalGradient(
                listOf(
                    Color(0xFF00C853).copy(alpha = 0.55f),
                    Color(0xFF0288D1).copy(alpha = 0.55f)
                )
            )
        ),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Icon + Ad badge + Content Column
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Ad Badge (زرد طلایی مانند تبلیغات رسمی)
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Color(0xFFFFB300)
                ) {
                    Text(
                        text = when (language) {
                            com.example.data.calendar.AppLanguage.PERSIAN -> "تبلیغ"
                            com.example.data.calendar.AppLanguage.PASHTO -> "اعلان"
                            com.example.data.calendar.AppLanguage.ARABIC -> "إعلان"
                            com.example.data.calendar.AppLanguage.ENGLISH -> "Ad"
                        },
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Product Image Thumbnail or Default Ad Icon
                if (effectiveProductBitmap != null) {
                    Image(
                        bitmap = effectiveProductBitmap,
                        contentDescription = displayTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFFFFB300).copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                            .clickable { showProductZoomDialog = true }
                            .testTag("local_ad_product_thumbnail")
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    listOf(Color(0xFF00E676), Color(0xFF00B0FF))
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Campaign,
                            contentDescription = "آگهی محلی",
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Title + Description
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = bannerTitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = displayDesc,
                        fontSize = 9.sp,
                        color = bannerDescColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Action Pill Button (WhatsApp / Call)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF25D366),
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { handleContact() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = "تماس",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = when (language) {
                            com.example.data.calendar.AppLanguage.PERSIAN -> "تماس / آگهی"
                            com.example.data.calendar.AppLanguage.PASHTO -> "اړیکه / اعلان"
                            com.example.data.calendar.AppLanguage.ARABIC -> "تواصل / إعلان"
                            com.example.data.calendar.AppLanguage.ENGLISH -> "Contact / Ad"
                        },
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showProductZoomDialog && effectiveProductBitmap != null) {
        Dialog(onDismissRequest = { showProductZoomDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFFFB300)
                        ) {
                            Text(
                                text = when (language) {
                                    com.example.data.calendar.AppLanguage.PERSIAN -> "تبلیغ محصول"
                                    com.example.data.calendar.AppLanguage.PASHTO -> "د محصول اعلان"
                                    com.example.data.calendar.AppLanguage.ARABIC -> "إعلان منتج"
                                    com.example.data.calendar.AppLanguage.ENGLISH -> "Sponsored Item"
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        IconButton(
                            onClick = { showProductZoomDialog = false },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "بستن"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Image(
                        bitmap = effectiveProductBitmap,
                        contentDescription = displayTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 160.dp, max = 260.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = displayTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (displayDesc.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = displayDesc,
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            showProductZoomDialog = false
                            handleContact()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "تماس",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (language) {
                                com.example.data.calendar.AppLanguage.PERSIAN -> "سفارش / تماس در واتساپ"
                                com.example.data.calendar.AppLanguage.PASHTO -> "په واټساپ کې اړیکه / فرمایش"
                                com.example.data.calendar.AppLanguage.ARABIC -> "تواصل / طلب عبر واتساب"
                                com.example.data.calendar.AppLanguage.ENGLISH -> "Order / Contact on WhatsApp"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Backward compatibility wrapper for existing callers
 */
@Composable
fun LocalSponsorAdCard(
    startAppId: String,
    adMobId: String = "",
    onContactClick: () -> Unit = {}
) {
    LocalAdCompactBanner(
        startAppId = startAppId,
        onContactClick = onContactClick
    )
}
