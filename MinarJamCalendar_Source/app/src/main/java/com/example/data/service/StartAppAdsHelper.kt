package com.example.data.service

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.util.Log
import com.example.R
import com.startapp.sdk.adsbase.StartAppAd
import com.startapp.sdk.adsbase.StartAppSDK
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Helper to manage Start.io (StartApp) SDK initialization, banner ads, and interstitial ads.
 *
 * Guarantees:
 * 1. Even if the user clears app data from phone storage (Clear Data / Clear Storage),
 *    the App ID is never lost because it is embedded compiled-in via R.string.default_startapp_app_id.
 * 2. Every user who installs the APK immediately receives the embedded Start.io App ID (209727586).
 * 3. When an admin updates the App ID in the Admin Panel and broadcasts it, it is saved to
 *    the central cloud server. On every app start, the app syncs with the cloud server and
 *    automatically updates to the latest admin-configured Start.io App ID.
 */
object StartAppAdsHelper {
    private const val TAG = "StartAppAdsHelper"
    private const val PREFS_NAME = "startapp_ads_prefs"
    private const val KEY_APP_ID = "startapp_app_id"
    private const val KEY_BANNER_ENABLED = "startapp_banner_enabled"
    private const val KEY_INTERSTITIAL_ENABLED = "startapp_interstitial_enabled"
    private const val KEY_TEST_MODE = "startapp_test_mode"

    // Default hardcoded fallback in code (matching strings.xml)
    const val DEFAULT_STARTAPP_APP_ID = "209727586"

    private var isInitialized = false

    private val _appIdFlow = MutableStateFlow(DEFAULT_STARTAPP_APP_ID)
    val appIdFlow = _appIdFlow.asStateFlow()

    private val _bannerEnabledFlow = MutableStateFlow(true)
    val bannerEnabledFlow = _bannerEnabledFlow.asStateFlow()

    private val _interstitialEnabledFlow = MutableStateFlow(true)
    val interstitialEnabledFlow = _interstitialEnabledFlow.asStateFlow()

    private val _testModeFlow = MutableStateFlow(false)
    val testModeFlow = _testModeFlow.asStateFlow()

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Finds the Activity from any Context (including ContextWrapper, TintContextWrapper, etc.)
     */
    fun findActivity(context: Context): Activity? {
        var current = context
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return null
    }

    /**
     * Retrieves the active Start.io App ID.
     * Order of precedence:
     * 1. SharedPreferences (if previously saved/synced)
     * 2. R.string.default_startapp_app_id (compiled into the APK binary — never erased by Clear Storage)
     * 3. DEFAULT_STARTAPP_APP_ID constant
     */
    fun getAppId(context: Context): String {
        val saved = getPrefs(context).getString(KEY_APP_ID, null)?.trim()
        if (!saved.isNullOrBlank()) {
            _appIdFlow.value = saved
            return saved
        }
        val resourceDefault = try {
            context.getString(R.string.default_startapp_app_id).trim()
        } catch (_: Exception) {
            DEFAULT_STARTAPP_APP_ID
        }
        val fallback = if (resourceDefault.isNotBlank()) resourceDefault else DEFAULT_STARTAPP_APP_ID
        _appIdFlow.value = fallback
        return fallback
    }

    fun setAppId(context: Context, appId: String) {
        val clean = appId.trim()
        if (clean.isBlank()) return
        getPrefs(context).edit().putString(KEY_APP_ID, clean).apply()
        _appIdFlow.value = clean

        // Re-initialize with new ID
        try {
            StartAppSDK.init(context.applicationContext, clean, false)
            isInitialized = true
            Log.d(TAG, "Re-initialized StartApp SDK with App ID: $clean")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to re-initialize StartApp SDK with new App ID: ${e.message}")
        }
    }

    fun isBannerEnabled(context: Context): Boolean {
        val en = getPrefs(context).getBoolean(KEY_BANNER_ENABLED, true)
        _bannerEnabledFlow.value = en
        return en
    }

    fun setBannerEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_BANNER_ENABLED, enabled).apply()
        _bannerEnabledFlow.value = enabled
    }

    fun isInterstitialEnabled(context: Context): Boolean {
        val en = getPrefs(context).getBoolean(KEY_INTERSTITIAL_ENABLED, true)
        _interstitialEnabledFlow.value = en
        return en
    }

    fun setInterstitialEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_INTERSTITIAL_ENABLED, enabled).apply()
        _interstitialEnabledFlow.value = enabled
    }

    fun isTestMode(context: Context): Boolean {
        val tm = getPrefs(context).getBoolean(KEY_TEST_MODE, false)
        _testModeFlow.value = tm
        return tm
    }

    fun setTestMode(context: Context, testMode: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_TEST_MODE, testMode).apply()
        _testModeFlow.value = testMode
    }

    /**
     * Initializes the StartApp SDK with the local App ID, and triggers an immediate
     * background synchronization with the central cloud server.
     */
    fun initialize(context: Context) {
        val appId = getAppId(context)
        _bannerEnabledFlow.value = isBannerEnabled(context)
        _interstitialEnabledFlow.value = isInterstitialEnabled(context)
        _testModeFlow.value = isTestMode(context)

        if (!isInitialized) {
            try {
                // Disable return ads (splash screen on returning) for superior user experience
                StartAppSDK.enableReturnAds(false)
                StartAppSDK.init(context.applicationContext, appId, false)
                isInitialized = true
                Log.d(TAG, "StartApp SDK initialized with App ID: $appId")
            } catch (e: Exception) {
                Log.e(TAG, "Error initializing StartApp SDK: ${e.message}", e)
            }
        }

        // Always check the central cloud server to ensure the device has the newest ID
        syncWithCloud(context)
    }

    /**
     * Queries the cloud server to fetch the latest Start.io App ID saved by admin.
     * This ensures that any new user, or any user whose storage was cleared, immediately
     * receives the updated App ID.
     */
    fun syncWithCloud(context: Context, onSynced: ((String) -> Unit)? = null) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val payload = ServerSyncService.fetchCloudServerData(null)
                val cloudAppId = payload?.startAppAppId?.trim()
                if (!cloudAppId.isNullOrBlank()) {
                    val current = getAppId(context)
                    if (cloudAppId != current) {
                        Log.i(TAG, "Cloud sync found updated Start.io App ID: $cloudAppId (was $current)")
                        setAppId(context, cloudAppId)
                        withContext(Dispatchers.Main) {
                            onSynced?.invoke(cloudAppId)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Cloud sync skipped: ${e.message}")
            }
        }
    }

    /**
     * Shows an Interstitial Ad safely.
     */
    fun showInterstitial(activity: Activity, onCompleted: (() -> Unit)? = null): Boolean {
        if (!isInterstitialEnabled(activity)) {
            Log.d(TAG, "Interstitial ads disabled in settings")
            onCompleted?.invoke()
            return false
        }
        return try {
            StartAppAd.showAd(activity)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to show StartApp Interstitial: ${e.message}")
            onCompleted?.invoke()
            false
        }
    }
}
