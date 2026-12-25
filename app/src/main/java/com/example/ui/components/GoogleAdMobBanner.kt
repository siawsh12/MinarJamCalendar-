package com.example.ui.components

import android.app.Activity
import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.service.AdMobHelper
import com.example.data.service.StartAppAdsHelper
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

private const val TAG = "GoogleAdMobBanner"

@Composable
fun GoogleAdMobBanner(
    modifier: Modifier = Modifier,
    customBannerId: String? = null,
    onAdLoaded: (() -> Unit)? = null,
    onAdFailed: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val isEnabled by AdMobHelper.enabledFlow.collectAsState()
    val activeBannerId by AdMobHelper.bannerIdFlow.collectAsState()
    val isTestMode by AdMobHelper.testModeFlow.collectAsState()

    val targetBannerId = if (isTestMode) {
        AdMobHelper.DEFAULT_BANNER_ID
    } else {
        customBannerId?.takeIf { it.isNotBlank() } ?: activeBannerId
    }

    var isLoaded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    if (!isEnabled) {
        onAdFailed?.invoke("AdMob is disabled")
        return
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .background(Color.Transparent)
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            modifier = Modifier.fillMaxWidth(),
            factory = { ctx ->
                val activity = StartAppAdsHelper.findActivity(ctx) ?: (ctx as? Activity)
                val container = FrameLayout(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }

                if (activity != null) {
                    try {
                        val adView = AdView(activity).apply {
                            setAdSize(AdSize.BANNER)
                            setAdUnitId(targetBannerId)
                            adListener = object : AdListener() {
                                override fun onAdLoaded() {
                                    super.onAdLoaded()
                                    isLoaded = true
                                    errorMessage = null
                                    Log.d(TAG, "AdMob Banner loaded successfully: $targetBannerId (testMode=$isTestMode)")
                                    onAdLoaded?.invoke()
                                }

                                override fun onAdFailedToLoad(error: LoadAdError) {
                                    super.onAdFailedToLoad(error)
                                    isLoaded = false
                                    errorMessage = error.message
                                    val reason = "AdMob Banner failed to load (${error.code}): ${error.message}"
                                    Log.w(TAG, reason)
                                    onAdFailed?.invoke(reason)
                                }
                            }
                        }

                        val layoutParams = FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.WRAP_CONTENT,
                            FrameLayout.LayoutParams.WRAP_CONTENT
                        ).apply {
                            gravity = android.view.Gravity.CENTER
                        }

                        container.addView(adView, layoutParams)

                        val adRequest = AdRequest.Builder().build()
                        adView.loadAd(adRequest)
                    } catch (e: Exception) {
                        val errorMsg = "Error constructing AdMob AdView: ${e.message}"
                        Log.e(TAG, errorMsg, e)
                        errorMessage = errorMsg
                        onAdFailed?.invoke(errorMsg)
                    }
                } else {
                    onAdFailed?.invoke("No activity context found for AdMob")
                }
                container
            },
            update = { container ->
                // Refresh if needed
            }
        )
    }
}
