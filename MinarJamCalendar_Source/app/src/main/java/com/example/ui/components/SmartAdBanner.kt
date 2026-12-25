package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.data.service.AdMobHelper
import com.example.data.service.StartAppAdsHelper
import kotlinx.coroutines.delay

/**
 * High-performance, lightweight Smart Banner Ad container:
 * 1. Defers ad view initialization slightly (500ms) so the main Calendar UI draws instantly at 60fps.
 * 2. Renders only ONE active provider (Start.io by default, or Google AdMob if Start.io is off),
 *    preventing double WebView allocations and memory/CPU lag on app startup.
 */
@Composable
fun SmartAdBanner(
    modifier: Modifier = Modifier
) {
    val startAppEnabled by StartAppAdsHelper.bannerEnabledFlow.collectAsState()
    val adMobEnabled by AdMobHelper.enabledFlow.collectAsState()

    var isReadyToLoad by remember { mutableStateOf(false) }

    // Defer ad load until after first frame is drawn so calendar opens instantly!
    LaunchedEffect(Unit) {
        delay(500)
        isReadyToLoad = true
    }

    if (!isReadyToLoad) return

    Box(modifier = modifier.fillMaxWidth()) {
        if (startAppEnabled) {
            StartAppBannerAd(modifier = Modifier.fillMaxWidth())
        } else if (adMobEnabled) {
            GoogleAdMobBanner(modifier = Modifier.fillMaxWidth())
        }
    }
}
