package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.calendar.AppLanguage
import com.example.data.calendar.toLocalizedDigits
import com.example.data.service.DailyNotificationHelper
import com.example.ui.theme.DarkOnlineGreen
import com.example.ui.theme.LightOnlineGreen
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.viewmodel.CalendarViewModel

@Composable
fun LiveAnnouncementBar(
    viewModel: CalendarViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customAdminMessage by viewModel.customAdminBroadcastMessage.collectAsState()
    val isDismissed by viewModel.isAnnouncementBarDismissed.collectAsState()
    val onlineUsers by viewModel.simulatedOnlineUsers.collectAsState()
    val serverNodeName by viewModel.serverNodeName.collectAsState()
    val digitStyle by viewModel.digitStyle.collectAsState()
    val language by viewModel.currentLanguage.collectAsState()
    val isDarkTheme = LocalIsDarkTheme.current
    val onlineDotColor = if (isDarkTheme) DarkOnlineGreen else LightOnlineGreen

    var showDialog by remember { mutableStateOf(false) }

    val hasAdminBroadcast = customAdminMessage.isNotBlank()
    val displayMessage = remember(hasAdminBroadcast, customAdminMessage, language) {
        if (hasAdminBroadcast) {
            customAdminMessage
        } else {
            DailyNotificationHelper.getTodayMessage(context, language)
        }
    }

    val badgeLabel = if (hasAdminBroadcast) {
        when (language) {
            AppLanguage.PERSIAN -> "پیام مدیر"
            AppLanguage.PASHTO -> "د مدیر پیغام"
            AppLanguage.ARABIC -> "رسالة الإدارة"
            AppLanguage.ENGLISH -> "Admin"
        }
    } else {
        when (language) {
            AppLanguage.PERSIAN -> "پیام روز"
            AppLanguage.PASHTO -> "د ورځې پیغام"
            AppLanguage.ARABIC -> "رسالة اليوم"
            AppLanguage.ENGLISH -> "Daily"
        }
    }

    val onlineSuffix = when (language) {
        AppLanguage.PERSIAN -> "آنلاین"
        AppLanguage.PASHTO -> "آنلاین"
        AppLanguage.ARABIC -> "متصل"
        AppLanguage.ENGLISH -> "online"
    }

    val dialogTitleText = if (hasAdminBroadcast) {
        when (language) {
            AppLanguage.PERSIAN -> "پیام مدیریت به کاربران آنلاین"
            AppLanguage.PASHTO -> "آنلاین کاروونکو ته د مدیریت پیغام"
            AppLanguage.ARABIC -> "رسالة الإدارة للمستخدمين المتصلين"
            AppLanguage.ENGLISH -> "Admin Broadcast to Online Users"
        }
    } else {
        when (language) {
            AppLanguage.PERSIAN -> "پیام و سخن حکمت‌آموز روز"
            AppLanguage.PASHTO -> "د ورځې حکمت او پیغام"
            AppLanguage.ARABIC -> "حكمة ورسالة اليوم"
            AppLanguage.ENGLISH -> "Daily Wisdom & Message"
        }
    }

    val liveWord = when (language) {
        AppLanguage.PERSIAN -> "زنده"
        AppLanguage.PASHTO -> "ژوندی"
        AppLanguage.ARABIC -> "مباشر"
        AppLanguage.ENGLISH -> "Live"
    }

    val onlineUsersSuffix = when (language) {
        AppLanguage.PERSIAN -> "کاربر آنلاین"
        AppLanguage.PASHTO -> "آنلاین کاروونکي"
        AppLanguage.ARABIC -> "مستخدم متصل"
        AppLanguage.ENGLISH -> "users online"
    }

    val copyBtnLabel = when (language) {
        AppLanguage.PERSIAN -> "کپی متن"
        AppLanguage.PASHTO -> "متن کاپي کړئ"
        AppLanguage.ARABIC -> "نسخ النص"
        AppLanguage.ENGLISH -> "Copy Text"
    }

    val copiedToastText = when (language) {
        AppLanguage.PERSIAN -> "متن پیام کپی شد"
        AppLanguage.PASHTO -> "د پیغام متن کاپي شو"
        AppLanguage.ARABIC -> "تم نسخ نص الرسالة"
        AppLanguage.ENGLISH -> "Message copied to clipboard"
    }

    val closeBtnLabel = when (language) {
        AppLanguage.PERSIAN -> "بستن"
        AppLanguage.PASHTO -> "تړل"
        AppLanguage.ARABIC -> "إغلاق"
        AppLanguage.ENGLISH -> "Close"
    }

    AnimatedVisibility(
        visible = !isDismissed,
        enter = slideInVertically() + fadeIn(),
        exit = slideOutVertically() + fadeOut()
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp)
                .testTag("live_announcement_bar"),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (hasAdminBroadcast) Color(0xFFFFB300).copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { showDialog = true }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Leading Section: Badge + Live Online Users indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    // Badge: Admin Broadcast or Daily Wisdom
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (hasAdminBroadcast) Color(0xFFFFB300) else MaterialTheme.colorScheme.primary.copy(alpha = if (isDarkTheme) 0.2f else 0.12f),
                        modifier = Modifier.testTag("announcement_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (hasAdminBroadcast) Icons.Default.Campaign else Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = if (hasAdminBroadcast) Color(0xFF1F1600) else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = badgeLabel,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hasAdminBroadcast) Color(0xFF1F1600) else MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Live Online Pulsing Dot & Count
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(onlineDotColor)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (onlineUsers > 0) "${onlineUsers.toLocalizedDigits(digitStyle)} $onlineSuffix" else liveWord,
                            fontSize = 9.5.sp,
                            color = onlineDotColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Message Content (Marquee / Single Line Ellipsis)
                    Text(
                        text = displayMessage,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (hasAdminBroadcast) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }

                // Trailing Controls: Details Icon + Dismiss Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = { showDialog = true },
                        modifier = Modifier
                            .size(24.dp)
                            .testTag("announcement_info_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = dialogTitleText,
                            tint = if (hasAdminBroadcast) Color(0xFFD98200) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    IconButton(
                        onClick = { viewModel.dismissAnnouncementBar() },
                        modifier = Modifier
                            .size(24.dp)
                            .testTag("announcement_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = closeBtnLabel,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }

    // Detail Pop-up Dialog to view full message
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (hasAdminBroadcast) Icons.Default.Campaign else Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = if (hasAdminBroadcast) Color(0xFFD98200) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = dialogTitleText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$serverNodeName | $liveWord",
                            fontSize = 11.sp,
                            color = onlineDotColor,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = if (onlineUsers > 0) "${onlineUsers.toLocalizedDigits(digitStyle)} $onlineUsersSuffix" else "—",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = displayMessage,
                            fontSize = 13.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText(badgeLabel, displayMessage)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, copiedToastText, Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(copyBtnLabel, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(closeBtnLabel, color = MaterialTheme.colorScheme.onSurface)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp)
        )
    }
}
