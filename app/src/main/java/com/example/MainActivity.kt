package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.data.calendar.AppAppearanceMode
import com.example.ui.MainApp
import com.example.ui.theme.MultiCalendarTheme
import com.example.ui.viewmodel.CalendarViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val calendarViewModel: CalendarViewModel by viewModels()
    private var isInitialResume = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Enable edge-to-edge layout across camera cutout / notch
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }

        setContent {
            val themePattern by calendarViewModel.appThemePattern.collectAsState()
            val appearanceMode by calendarViewModel.appearanceMode.collectAsState()
            val isFullScreen by calendarViewModel.isFullScreenEnabled.collectAsState()
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (appearanceMode) {
                AppAppearanceMode.DARK -> true
                AppAppearanceMode.LIGHT -> false
                AppAppearanceMode.SYSTEM -> systemDark
            }

            // Automatically apply / update fullscreen immersive mode
            LaunchedEffect(isFullScreen) {
                applyFullScreenMode(isFullScreen)
            }

            // Request Notification Permission on Android 13+
            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                if (isGranted) {
                    calendarViewModel.refreshDrawerNotification()
                }
            }

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(
                            this@MainActivity,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            MultiCalendarTheme(
                darkTheme = isDarkTheme,
                themePattern = themePattern
            ) {
                MainApp(viewModel = calendarViewModel)
            }
        }

        // Defer Start.io SDK init until after first UI frame draws so app opens instantaneously
        window.decorView.post {
            if (!isFinishing && !isDestroyed) {
                com.example.data.service.StartAppAdsHelper.ensureInitialized(this)
            }
        }

        // Only initialize AdMob in background if AdMob is actually active (Start.io OFF)
        CoroutineScope(Dispatchers.IO).launch {
            val startIoActive = com.example.data.service.StartAppAdsHelper.isBannerEnabled(applicationContext)
            if (!startIoActive && com.example.data.service.AdMobHelper.isEnabled(applicationContext)) {
                com.example.data.service.AdMobHelper.initialize(applicationContext)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (isInitialResume) {
            isInitialResume = false
        } else {
            calendarViewModel.refreshDrawerNotification()
            calendarViewModel.fetchCloudBroadcastNow()
        }
        applyFullScreenMode(calendarViewModel.isFullScreenEnabled.value)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applyFullScreenMode(calendarViewModel.isFullScreenEnabled.value)
        }
    }

    /**
     * Immersive Full-Screen Mode:
     * Hides the system status bar (where clock, battery percentage, and system icons reside)
     * so that the calendar occupies the entire screen.
     */
    private fun applyFullScreenMode(enabled: Boolean) {
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        if (enabled) {
            windowInsetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            windowInsetsController.hide(WindowInsetsCompat.Type.statusBars())
        } else {
            windowInsetsController.show(WindowInsetsCompat.Type.statusBars())
        }
    }
}

