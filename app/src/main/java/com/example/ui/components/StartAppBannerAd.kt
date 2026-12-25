package com.example.ui.components

import android.app.Activity
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.service.StartAppAdsHelper
import com.startapp.sdk.ads.banner.Banner
import com.startapp.sdk.ads.banner.BannerListener
import com.startapp.sdk.adsbase.StartAppSDK
import com.startapp.sdk.adsbase.model.AdPreferences
import kotlinx.coroutines.delay

private const val TAG = "StartAppBannerAd"

@Composable
fun StartAppBannerAd(
    modifier: Modifier = Modifier,
    onAdLoaded: (() -> Unit)? = null,
    onAdFailed: ((String) -> Unit)? = null
) {
    val isEnabled by StartAppAdsHelper.bannerEnabledFlow.collectAsState()
    val appId by StartAppAdsHelper.appIdFlow.collectAsState()
    val isTestMode by StartAppAdsHelper.testModeFlow.collectAsState()
    val reloadTrigger by StartAppAdsHelper.bannerReloadTrigger.collectAsState()
    val isSdkReady by StartAppAdsHelper.sdkReadyFlow.collectAsState()

    var allowFallbackLoad by remember(appId, reloadTrigger) { mutableStateOf(false) }

    LaunchedEffect(isEnabled) {
        if (!isEnabled) {
            onAdFailed?.invoke("Start.io غیرفعال است")
        }
    }

    // Wait for Start.io async initParams callback, with a 4s fallback so slow networks never stall forever
    LaunchedEffect(appId, reloadTrigger, isSdkReady) {
        if (!isSdkReady && !allowFallbackLoad) {
            delay(4000)
            allowFallbackLoad = true
        }
    }

    if (!isEnabled) {
        return
    }

    val shouldMountBanner = isSdkReady || allowFallbackLoad
    if (!shouldMountBanner) {
        return
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        val adWidthDp = if (maxWidth >= 320.dp) 320 else 300

        key(appId, isTestMode, reloadTrigger, adWidthDp) {
            AndroidView(
                modifier = Modifier
                    .requiredWidth(adWidthDp.dp)
                    .height(56.dp),
                factory = { ctx ->
                    StartAppAdsHelper.ensureInitialized(ctx)
                    val activity = StartAppAdsHelper.findActivity(ctx) ?: (ctx as? Activity)
                    val density = ctx.resources.displayMetrics.density
                    fun dpToPx(dp: Float): Int = (dp * density + 0.5f).toInt()

                    val widthPx = dpToPx(adWidthDp.toFloat())
                    val heightPx = dpToPx(56f)
                    val bannerHeightPx = dpToPx(50f)

                    val container = FrameLayout(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(widthPx, heightPx)
                        // Force LTR so Start.io HTML5/MRAID creatives never clip or offset in RTL locales
                        layoutDirection = View.LAYOUT_DIRECTION_LTR
                        isClickable = true
                        isFocusable = true
                        descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
                    }

                    var hasLoadedOnce = false
                    fun loadBannerIfNeeded() {
                        if (hasLoadedOnce || !container.isAttachedToWindow) return
                        hasLoadedOnce = true
                        try {
                            val targetContext = activity ?: ctx
                            val localTest = StartAppAdsHelper.isTestMode(ctx)
                            StartAppSDK.setTestAdsEnabled(localTest)
                            val adPreferences = AdPreferences().apply {
                                setTestMode(localTest)
                            }

                            var bannerRef: Banner? = null
                            val banner = Banner(targetContext, adPreferences, object : BannerListener {
                                override fun onReceiveAd(bannerView: View?) {
                                    bannerRef?.visibility = View.VISIBLE
                                    bannerRef?.showBanner()
                                    bannerRef?.requestLayout()
                                    container.requestLayout()
                                    StartAppAdsHelper.reportSdkStatus("بنر Start.io دریافت و نمایش داده شد ✅ (App ID: $appId)")
                                    Log.d(TAG, "StartApp Banner loaded successfully with App ID: $appId (${adWidthDp}x50)")
                                    onAdLoaded?.invoke()
                                }

                                override fun onFailedToReceiveAd(bannerView: View?) {
                                    val sdkError = try {
                                        (bannerView as? Banner)?.errorMessage ?: bannerRef?.errorMessage
                                    } catch (_: Exception) {
                                        null
                                    }?.takeIf { it.isNotBlank() } ?: "NO FILL"
                                    val formatted = StartAppAdsHelper.formatReadableSdkError(sdkError)
                                    val reason = "$formatted (App ID: $appId)"
                                    StartAppAdsHelper.reportSdkStatus("بنر: $formatted\nجزئیات: $sdkError")
                                    Log.w(TAG, "StartApp Banner failed: $sdkError")
                                    onAdFailed?.invoke(reason)
                                }

                                override fun onClick(bannerView: View?) {
                                    Log.d(TAG, "StartApp Banner clicked - user engagement recorded")
                                    StartAppAdsHelper.reportSdkStatus("کاربر روی بنر Start.io کلیک کرد ✅")
                                }

                                override fun onImpression(bannerView: View?) {
                                    Log.d(TAG, "StartApp Banner impression registered - counting toward eCPM revenue")
                                }
                            }).apply {
                                visibility = View.VISIBLE
                                layoutDirection = View.LAYOUT_DIRECTION_LTR
                                minimumWidth = widthPx
                                minimumHeight = bannerHeightPx
                                isClickable = true
                                isFocusable = true
                            }
                            bannerRef = banner

                            val bannerParams = FrameLayout.LayoutParams(widthPx, bannerHeightPx).apply {
                                gravity = Gravity.CENTER
                            }

                            // CRITICAL for StartApp SDK 5.1.0:
                            // BannerBase.loadAd(w, h) returns immediately if getParent() != null.
                            // Therefore layoutParams + loadAd(w, 50) MUST be called BEFORE addView().
                            banner.layoutParams = bannerParams
                            banner.loadAd(adWidthDp, 50)

                            container.removeAllViews()
                            container.addView(banner, bannerParams)
                        } catch (e: Exception) {
                            val errorMsg = "خطای راه‌اندازی بنر: ${e.message}"
                            Log.e(TAG, errorMsg, e)
                            onAdFailed?.invoke(errorMsg)
                        }
                    }

                    container.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                        override fun onViewAttachedToWindow(v: View) {
                            container.post { loadBannerIfNeeded() }
                        }

                        override fun onViewDetachedFromWindow(v: View) {
                            // No-op; cleanup handled in onRelease
                        }
                    })
                    container.post { loadBannerIfNeeded() }

                    container
                },
                onRelease = { container ->
                    try {
                        container.removeAllViews()
                    } catch (_: Exception) {
                    }
                }
            )
        }
    }
}
