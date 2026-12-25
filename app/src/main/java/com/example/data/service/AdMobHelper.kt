package com.example.data.service

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.R
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Helper to manage Google AdMob SDK initialization, banner ads, and cloud synchronization.
 *
 * Guarantees:
 * 1. Works in tandem with Start.io so both or either ad network can be displayed.
 * 2. Defaults are compiled into strings.xml so clearing app data never loses basic functionality.
 * 3. Reactive StateFlows update Compose views immediately when changed from Admin Panel or Cloud.
 */
object AdMobHelper {
    private const val TAG = "AdMobHelper"
    private const val PREFS_NAME = "admob_ads_prefs"
    private const val KEY_PUBLISHER_ID = "admob_publisher_id"
    private const val KEY_BANNER_ID = "admob_banner_id"
    private const val KEY_ENABLED = "admob_enabled"
    private const val KEY_TEST_MODE = "admob_test_mode"

    const val DEFAULT_PUBLISHER_ID = "ca-app-pub-3940256099942544~3347511713"
    const val DEFAULT_BANNER_ID = "ca-app-pub-3940256099942544/6300978111"

    private var isInitialized = false

    private val _enabledFlow = MutableStateFlow(true)
    val enabledFlow = _enabledFlow.asStateFlow()

    private val _bannerIdFlow = MutableStateFlow(DEFAULT_BANNER_ID)
    val bannerIdFlow = _bannerIdFlow.asStateFlow()

    private val _publisherIdFlow = MutableStateFlow(DEFAULT_PUBLISHER_ID)
    val publisherIdFlow = _publisherIdFlow.asStateFlow()

    private val _testModeFlow = MutableStateFlow(true)
    val testModeFlow = _testModeFlow.asStateFlow()

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getPublisherId(context: Context): String {
        val saved = getPrefs(context).getString(KEY_PUBLISHER_ID, null)?.trim()
        if (!saved.isNullOrBlank()) {
            _publisherIdFlow.value = saved
            return saved
        }
        val resourceDefault = try {
            context.getString(R.string.default_admob_publisher_id).trim()
        } catch (_: Exception) {
            DEFAULT_PUBLISHER_ID
        }
        val fallback = if (resourceDefault.isNotBlank()) resourceDefault else DEFAULT_PUBLISHER_ID
        _publisherIdFlow.value = fallback
        return fallback
    }

    fun setPublisherId(context: Context, publisherId: String) {
        val clean = publisherId.trim()
        if (clean.isBlank()) return
        getPrefs(context).edit().putString(KEY_PUBLISHER_ID, clean).apply()
        _publisherIdFlow.value = clean
    }

    fun getBannerUnitId(context: Context): String {
        val saved = getPrefs(context).getString(KEY_BANNER_ID, null)?.trim()
        if (!saved.isNullOrBlank()) {
            _bannerIdFlow.value = saved
            return saved
        }
        val resourceDefault = try {
            context.getString(R.string.default_admob_banner_id).trim()
        } catch (_: Exception) {
            DEFAULT_BANNER_ID
        }
        val fallback = if (resourceDefault.isNotBlank()) resourceDefault else DEFAULT_BANNER_ID
        _bannerIdFlow.value = fallback
        return fallback
    }

    fun setBannerUnitId(context: Context, bannerId: String) {
        val clean = bannerId.trim()
        if (clean.isBlank()) return
        getPrefs(context).edit().putString(KEY_BANNER_ID, clean).apply()
        _bannerIdFlow.value = clean
    }

    fun isEnabled(context: Context): Boolean {
        // Default to true so registered ads actually display!
        val en = getPrefs(context).getBoolean(KEY_ENABLED, true)
        _enabledFlow.value = en
        return en
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply()
        _enabledFlow.value = enabled
    }

    fun isTestMode(context: Context): Boolean {
        if (getPrefs(context).contains(KEY_TEST_MODE)) {
            val tm = getPrefs(context).getBoolean(KEY_TEST_MODE, false)
            _testModeFlow.value = tm
            return tm
        }
        val currentBanner = getBannerUnitId(context)
        val isCustom = currentBanner != DEFAULT_BANNER_ID && currentBanner.isNotBlank()
        // If a real custom banner is configured, default to live revenue mode (testMode=false)
        val defaultMode = !isCustom
        _testModeFlow.value = defaultMode
        return defaultMode
    }

    fun setTestMode(context: Context, testMode: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_TEST_MODE, testMode).apply()
        _testModeFlow.value = testMode
    }

    fun initialize(context: Context) {
        if (isInitialized) return
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                val testDeviceConfig = RequestConfiguration.Builder().build()
                MobileAds.setRequestConfiguration(testDeviceConfig)

                MobileAds.initialize(context.applicationContext) { status ->
                    Log.d(TAG, "Google Mobile Ads (AdMob) initialized: $status")
                }
                isInitialized = true
                _enabledFlow.value = isEnabled(context)
                _bannerIdFlow.value = getBannerUnitId(context)
                _publisherIdFlow.value = getPublisherId(context)
            } catch (e: Exception) {
                Log.e(TAG, "Error initializing Google Mobile Ads: ${e.message}", e)
            }
        }
    }
}
