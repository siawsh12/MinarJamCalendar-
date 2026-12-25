package com.example.ui.components

import android.app.Activity
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.service.StartAppAdsHelper
import com.startapp.sdk.ads.banner.Banner
import com.startapp.sdk.ads.banner.BannerListener

private const val TAG = "StartAppBannerAd"

@Composable
fun StartAppBannerAd(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isEnabled by StartAppAdsHelper.bannerEnabledFlow.collectAsState()
    val appId by StartAppAdsHelper.appIdFlow.collectAsState()

    var isLoaded by remember { mutableStateOf(false) }

    if (!isEnabled) return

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

                try {
                    val targetContext = activity ?: ctx
                    val banner = Banner(targetContext).apply {
                        setBannerListener(object : BannerListener {
                            override fun onReceiveAd(bannerView: View?) {
                                isLoaded = true
                                Log.d(TAG, "StartApp Banner loaded successfully with App ID: $appId")
                            }

                            override fun onFailedToReceiveAd(bannerView: View?) {
                                isLoaded = false
                                Log.w(TAG, "StartApp Banner failed to receive ad with App ID: $appId (No Fill / Network)")
                            }

                            override fun onClick(bannerView: View?) {
                                Log.d(TAG, "StartApp Banner clicked")
                            }

                            override fun onImpression(bannerView: View?) {
                                Log.d(TAG, "StartApp Banner impression registered")
                            }
                        })
                    }

                    val bannerParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply {
                        gravity = android.view.Gravity.CENTER
                    }

                    container.addView(banner, bannerParams)
                    banner.loadAd()
                } catch (e: Exception) {
                    Log.e(TAG, "Error initializing StartApp Banner: ${e.message}", e)
                }
                container
            }
        )
    }
}
