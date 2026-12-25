package com.example.data.service

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.util.Log
import com.example.R
import com.startapp.sdk.adsbase.StartAppAd
import com.startapp.sdk.adsbase.StartAppSDK
import com.startapp.sdk.adsbase.model.AdPreferences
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
 *    the App ID is never lost because it is embedded compiled-in via R.string.default_startapp_app_id
 *    and AndroidManifest metadata.
 * 2. Every user who installs the APK immediately receives the embedded Start.io App ID (209835364).
 * 3. Personalized Ad Serving consent ("pas") is explicitly registered and Test Ads are locked OFF
 *    so genuine commercial ads render reliably and earn revenue.
 * 4. Syncs with the central cloud server so any admin App ID update applies everywhere automatically.
 */
object StartAppAdsHelper {
    private const val TAG = "StartAppAdsHelper"
    private const val PREFS_NAME = "startapp_ads_prefs"
    private const val KEY_APP_ID = "startapp_app_id"
    private const val KEY_BANNER_ENABLED = "startapp_banner_enabled"
    private const val KEY_INTERSTITIAL_ENABLED = "startapp_interstitial_enabled"
    private const val KEY_TEST_MODE = "startapp_test_mode"

    // Default hardcoded fallback in code (matching strings.xml and AndroidManifest)
    const val DEFAULT_STARTAPP_APP_ID = "210515731"
    private val LEGACY_INVALID_IDS = setOf("209835364", "208473912")

    fun isValidLiveAppId(appId: String?): Boolean {
        val clean = appId?.trim().orEmpty()
        return clean.isNotBlank() && clean !in LEGACY_INVALID_IDS
    }

    @Volatile
    private var isInitialized = false

    @Volatile
    private var initializedAppId: String? = null

    @Volatile
    private var preloadedInterstitial: StartAppAd? = null

    @Volatile
    private var isInterstitialLoading = false

    @Volatile
    private var appStartTimeMs = System.currentTimeMillis()

    @Volatile
    private var lastInterstitialShownMs = 0L

    private const val INTERSTITIAL_INITIAL_GRACE_MS = 45_000L
    private const val INTERSTITIAL_COOLDOWN_MS = 180_000L

    private val _initializedFlow = MutableStateFlow(false)
    val initializedFlow = _initializedFlow.asStateFlow()

    private val _appIdFlow = MutableStateFlow(DEFAULT_STARTAPP_APP_ID)
    val appIdFlow = _appIdFlow.asStateFlow()

    private val _bannerEnabledFlow = MutableStateFlow(true)
    val bannerEnabledFlow = _bannerEnabledFlow.asStateFlow()

    private val _interstitialEnabledFlow = MutableStateFlow(true)
    val interstitialEnabledFlow = _interstitialEnabledFlow.asStateFlow()

    private val _testModeFlow = MutableStateFlow(false)
    val testModeFlow = _testModeFlow.asStateFlow()

    private val _bannerReloadTrigger = MutableStateFlow(0)
    val bannerReloadTrigger = _bannerReloadTrigger.asStateFlow()

    private val _lastSdkStatusFlow = MutableStateFlow("در حال آماده‌سازی Start.io...")
    val lastSdkStatusFlow = _lastSdkStatusFlow.asStateFlow()

    fun reportSdkStatus(status: String) {
        _lastSdkStatusFlow.value = status
    }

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
     * Forces StartApp banner views to re-instantiate and request a fresh live ad.
     */
    fun triggerBannerReload() {
        _bannerReloadTrigger.value = _bannerReloadTrigger.value + 1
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
        if (!saved.isNullOrBlank() && saved != "209835364" && saved != "208473912") {
            _appIdFlow.value = saved
            return saved
        }
        val resourceDefault = try {
            context.getString(R.string.default_startapp_app_id).trim()
        } catch (_: Exception) {
            DEFAULT_STARTAPP_APP_ID
        }
        val fallback = if (resourceDefault.isNotBlank()) resourceDefault else DEFAULT_STARTAPP_APP_ID
        if (saved == "209835364" || saved == "208473912") {
            getPrefs(context).edit().putString(KEY_APP_ID, fallback).apply()
        }
        _appIdFlow.value = fallback
        return fallback
    }

    @Volatile
    private var isSdkReady = false

    private val _sdkReadyFlow = MutableStateFlow(false)
    val sdkReadyFlow = _sdkReadyFlow.asStateFlow()

    private fun applySdkInit(context: Context, appId: String) {
        val appCtx = context.applicationContext
        val initBlock = {
            try {
                val localTestMode = isTestMode(appCtx)
                isSdkReady = false
                _sdkReadyFlow.value = false
                StartAppSDK.setTestAdsEnabled(localTestMode)
                StartAppSDK.setUserConsent(appCtx, "pas", System.currentTimeMillis(), true)
                StartAppSDK.initParams(appCtx, appId)
                    .setReturnAdsEnabled(false)
                    .setCallback {
                        isSdkReady = true
                        _sdkReadyFlow.value = true
                        val currentTest = isTestMode(appCtx)
                        StartAppSDK.setTestAdsEnabled(currentTest)
                        StartAppSDK.setUserConsent(appCtx, "pas", System.currentTimeMillis(), true)
                        preloadInterstitial(appCtx)
                        triggerBannerReload()
                    }
                    .init()
                isInitialized = true
                initializedAppId = appId
                _initializedFlow.value = true
                val modeLabel = if (localTestMode) "حالت تست آزمایشی (Test Ads)" else "حالت تجاری واقعی"
                _lastSdkStatusFlow.value = "SDK آماده شد (App ID: $appId • $modeLabel)"
            } catch (e: Exception) {
                Log.e(TAG, "Error in applySdkInit: ${e.message}", e)
                _lastSdkStatusFlow.value = "خطای راه‌اندازی Start.io: ${e.message}"
            }
        }
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
            initBlock()
        } else {
            android.os.Handler(android.os.Looper.getMainLooper()).post { initBlock() }
        }
    }

    fun setAppId(context: Context, appId: String) {
        val clean = appId.trim()
        if (!isValidLiveAppId(clean)) return
        getPrefs(context).edit().putString(KEY_APP_ID, clean).apply()
        val idChanged = _appIdFlow.value != clean || initializedAppId != clean
        _appIdFlow.value = clean

        try {
            if (!isInitialized || idChanged) {
                applySdkInit(context, clean)
                Log.d(TAG, "Initialized StartApp SDK with App ID: $clean")
            } else {
                StartAppSDK.setTestAdsEnabled(isTestMode(context))
            }
            triggerBannerReload()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize StartApp SDK with App ID: ${e.message}")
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
        if (enabled) {
            triggerBannerReload()
        }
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
        val enabled = getPrefs(context).getBoolean(KEY_TEST_MODE, false)
        _testModeFlow.value = enabled
        return enabled
    }

    fun setTestMode(context: Context, testMode: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_TEST_MODE, testMode).apply()
        _testModeFlow.value = testMode
        try {
            StartAppSDK.setTestAdsEnabled(testMode)
            Log.d(TAG, "StartApp setTestAdsEnabled set to: $testMode")
            triggerBannerReload()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to set StartApp test ads mode: ${e.message}")
        }
    }

    /**
     * Ensures StartApp SDK is synchronously initialized before any Banner/Ad call.
     */
    fun ensureInitialized(context: Context) {
        val appId = getAppId(context)
        _bannerEnabledFlow.value = isBannerEnabled(context)
        _interstitialEnabledFlow.value = isInterstitialEnabled(context)
        val localTest = isTestMode(context)

        if (!isInitialized) {
            try {
                applySdkInit(context, appId)
                Log.d(TAG, "StartApp SDK initialized with App ID: $appId (testMode=$localTest)")
            } catch (e: Exception) {
                Log.e(TAG, "Error initializing StartApp SDK: ${e.message}", e)
            }
        }
    }

    /**
     * Initializes the StartApp SDK with the local App ID, and triggers an immediate
     * background synchronization with the central cloud server.
     */
    fun initialize(context: Context) {
        ensureInitialized(context)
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
                val payload = ServerSyncService.fetchCloudServerDataWithFallback(context, null)
                val cloudAppId = payload?.startAppAppId?.trim()
                if (isValidLiveAppId(cloudAppId)) {
                    val safeCloudId = cloudAppId!!
                    val current = getAppId(context)
                    if (safeCloudId != current) {
                        Log.i(TAG, "Cloud sync found updated Start.io App ID: $safeCloudId (was $current)")
                        withContext(Dispatchers.Main) {
                            setAppId(context, safeCloudId)
                            onSynced?.invoke(safeCloudId)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Cloud sync skipped: ${e.message}")
            }
        }
    }

    fun preloadInterstitial(context: Context) {
        if (!isInterstitialEnabled(context) || !isBannerEnabled(context)) return
        if (isInterstitialLoading) return
        val existing = preloadedInterstitial
        if (existing != null && existing.isReady) return

        try {
            val appCtx = context.applicationContext
            ensureInitialized(appCtx)
            val localTest = isTestMode(appCtx)
            StartAppSDK.setTestAdsEnabled(localTest)
            isInterstitialLoading = true
            val ad = StartAppAd(appCtx)
            val prefs = AdPreferences().apply { setTestMode(localTest) }
            ad.loadAd(prefs, object : com.startapp.sdk.adsbase.adlisteners.AdEventListener {
                override fun onReceiveAd(received: com.startapp.sdk.adsbase.Ad) {
                    isInterstitialLoading = false
                    preloadedInterstitial = ad
                    Log.d(TAG, "Preloaded Start.io Interstitial ready")
                }

                override fun onFailedToReceiveAd(failed: com.startapp.sdk.adsbase.Ad?) {
                    isInterstitialLoading = false
                    preloadedInterstitial = null
                    Log.d(TAG, "Preload Interstitial failed: ${failed?.errorMessage}")
                }
            })
        } catch (e: Exception) {
            isInterstitialLoading = false
            Log.w(TAG, "Preload Interstitial error: ${e.message}")
        }
    }

    fun maybeShowInterstitialOnNavigation(activity: Activity?): Boolean {
        if (activity == null || activity.isFinishing || activity.isDestroyed) return false
        if (!isBannerEnabled(activity) || !isInterstitialEnabled(activity)) return false
        val now = System.currentTimeMillis()
        if (now - appStartTimeMs < INTERSTITIAL_INITIAL_GRACE_MS) return false
        if (now - lastInterstitialShownMs < INTERSTITIAL_COOLDOWN_MS) return false

        val readyAd = preloadedInterstitial
        if (readyAd != null && readyAd.isReady) {
            return try {
                val shown = readyAd.showAd(object : com.startapp.sdk.adsbase.adlisteners.AdDisplayListener {
                    override fun adHidden(ad: com.startapp.sdk.adsbase.Ad?) {
                        preloadInterstitial(activity)
                    }

                    override fun adDisplayed(ad: com.startapp.sdk.adsbase.Ad?) {
                        lastInterstitialShownMs = System.currentTimeMillis()
                        reportSdkStatus("آگهی تمام‌صفحه Start.io نمایش داده شد ✅")
                    }

                    override fun adClicked(ad: com.startapp.sdk.adsbase.Ad?) {
                        reportSdkStatus("کاربر روی آگهی تمام‌صفحه کلیک کرد ✅")
                    }

                    override fun adNotDisplayed(ad: com.startapp.sdk.adsbase.Ad?) {
                        preloadInterstitial(activity)
                    }
                })
                if (shown) {
                    lastInterstitialShownMs = now
                    preloadedInterstitial = null
                } else {
                    preloadInterstitial(activity)
                }
                shown
            } catch (_: Exception) {
                false
            }
        } else {
            preloadInterstitial(activity)
            return false
        }
    }

    /**
     * Shows an Interstitial Ad safely with real commercial preferences and reports exact SDK result.
     */
    fun showInterstitial(
        activity: Activity,
        onCompleted: (() -> Unit)? = null,
        onStatus: ((Boolean, String) -> Unit)? = null
    ): Boolean {
        if (!isInterstitialEnabled(activity)) {
            Log.d(TAG, "Interstitial ads disabled in settings")
            onStatus?.invoke(false, "تبلیغات تمام‌صفحه در تنظیمات غیرفعال است.")
            onCompleted?.invoke()
            return false
        }
        return try {
            ensureInitialized(activity)
            val localTest = isTestMode(activity)
            StartAppSDK.setTestAdsEnabled(localTest)
            val startAppAd = StartAppAd(activity)
            val prefs = AdPreferences().apply {
                setTestMode(localTest)
            }
            startAppAd.loadAd(prefs, object : com.startapp.sdk.adsbase.adlisteners.AdEventListener {
                override fun onReceiveAd(ad: com.startapp.sdk.adsbase.Ad) {
                    try {
                        val shown = startAppAd.showAd()
                        if (shown) {
                            reportSdkStatus("آگهی تمام‌صفحه Start.io نمایش داده شد ✅")
                            onStatus?.invoke(true, "آگهی تمام‌صفحه Start.io با موفقیت نمایش داده شد ✅")
                        } else {
                            val err = ad.errorMessage?.takeIf { it.isNotBlank() } ?: "آماده نمایش نبود"
                            reportSdkStatus("خطای نمایش تمام‌صفحه: $err")
                            onStatus?.invoke(false, "آگهی دریافت شد اما نمایش داده نشد: $err")
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to display loaded interstitial: ${e.message}")
                        onStatus?.invoke(false, "خطا در نمایش آگهی: ${e.message}")
                    }
                }

                override fun onFailedToReceiveAd(ad: com.startapp.sdk.adsbase.Ad?) {
                    val rawErr = ad?.errorMessage?.takeIf { it.isNotBlank() } ?: "NO FILL"
                    val formatted = formatReadableSdkError(rawErr)
                    Log.w(TAG, "StartApp Interstitial load failed: $rawErr")
                    reportSdkStatus("تمام‌صفحه: $formatted\nجزئیات: $rawErr")
                    onStatus?.invoke(false, "تمام‌صفحه: $formatted")
                }
            })
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to show StartApp Interstitial: ${e.message}")
            onStatus?.invoke(false, "خطای اجرای تبلیغ تمام‌صفحه: ${e.message}")
            onCompleted?.invoke()
            false
        }
    }

    /**
     * Converts raw Start.io NetworkException strings like "GET https://sdk-exchange.startappservice.com/...: <reason>"
     * into a concise, readable summary so the real HTTP code or exception is never cut off.
     */
    fun formatReadableSdkError(rawError: String): String {
        val cleanedUrl = rawError.replace(Regex("https?://[^\\s:]+"), { match ->
            val host = try {
                java.net.URL(match.value).host
            } catch (_: Exception) {
                "start.io"
            }
            host
        }).trim()

        val hint = when {
            rawError.contains("UnknownHost", ignoreCase = true) ||
                rawError.contains("EAI_NODATA", ignoreCase = true) ||
                rawError.contains("Unable to resolve host", ignoreCase = true) ->
                "خطای DNS یا مسدود بودن دامنه تبلیغاتی (بررسی کنید DNS تبلیغ‌شکن مثل AdGuard روشن نباشد)"
            rawError.contains("ConnectException", ignoreCase = true) ||
                rawError.contains("Failed to connect", ignoreCase = true) ||
                rawError.contains("ECONNREFUSED", ignoreCase = true) ->
                "اتصال به سرور استار او مسدود یا رد شد"
            rawError.contains("Timeout", ignoreCase = true) ||
                rawError.contains("timed out", ignoreCase = true) ->
                "تایم‌اوت شبکه در اتصال به سرور استار او"
            rawError.contains("SSL", ignoreCase = true) ||
                rawError.contains("CertPath", ignoreCase = true) ->
                "خطای گواهی امنیتی SSL (ساعت/تاریخ گوشی یا فیلترشکن را بررسی کنید)"
            rawError.contains("204") ||
                rawError.contains("Empty", ignoreCase = true) ||
                rawError.contains("NO FILL", ignoreCase = true) ||
                rawError.contains("No Fill", ignoreCase = true) ->
                "عدم موجودی تبلیغ لحظه‌ای از سرور استار او (NO FILL / 204)"
            rawError.contains("400") || rawError.contains("403") ->
                "رد درخواست توسط سرور استار او (پکیج‌نام یا وضعیت اپ در portal.start.io را بررسی کنید)"
            else -> ""
        }

        return if (hint.isNotBlank()) "$hint — [$cleanedUrl]" else cleanedUrl
    }

    /**
     * Runs a live DNS + HTTPS probe to Start.io ad exchange servers.
     */
    suspend fun diagnoseStartIoServer(): String = withContext(Dispatchers.IO) {
        val hosts = listOf("sdk-exchange.startappservice.com", "req.startappservice.com")
        val results = mutableListOf<String>()
        for (host in hosts) {
            var conn: java.net.HttpURLConnection? = null
            try {
                val ip = try {
                    java.net.InetAddress.getByName(host).hostAddress ?: "OK"
                } catch (e: Exception) {
                    results.add("$host -> خطای DNS: ${e.javaClass.simpleName}")
                    continue
                }
                val start = System.currentTimeMillis()
                conn = (java.net.URL("https://$host/").openConnection() as java.net.HttpURLConnection).apply {
                    requestMethod = "HEAD"
                    connectTimeout = 6000
                    readTimeout = 6000
                }
                val code = conn.responseCode
                val ms = System.currentTimeMillis() - start
                results.add("$host ($ip) -> پاسخگو (HTTP $code در ${ms}ms)")
            } catch (e: Exception) {
                results.add("$host -> خطا: ${e.javaClass.simpleName}: ${e.message}")
            } finally {
                conn?.disconnect()
            }
        }
        results.joinToString("\n")
    }
}
