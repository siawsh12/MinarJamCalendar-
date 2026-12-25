package com.example.data.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Helper to manage Local Sponsor Advertising configuration, product image, and state.
 * Syncs seamlessly between SharedPreferences (minar_jam_admin_prefs),
 * Cloud Sync, UI Composables, and the Admin Panel.
 */
object LocalAdHelper {
    private const val PREFS_NAME = "minar_jam_admin_prefs"
    private const val KEY_ENABLED = "local_ad_enabled"
    private const val KEY_TITLE = "local_ad_title"
    private const val KEY_DESC = "local_ad_description"
    private const val KEY_DEV_NAME = "developer_name"
    private const val KEY_WHATSAPP = "whatsapp_number"
    private const val KEY_EMAIL = "contact_email"
    private const val KEY_IMAGE_URL = "local_ad_image_url"
    private const val KEY_IMAGE_B64 = "local_ad_image_b64"
    private const val URL_CACHE_FILE = "local_ad_product_cache.jpg"

    const val DEFAULT_TITLE = "قبول تبلیغات محلی با بهترین بازدهی"
    const val DEFAULT_DESC = "برای درج آگهی و تبلیغات کسب‌وکار خود در تقویم منار جام با ما تماس بگیرید."
    const val DEFAULT_WHATSAPP = "0764168473"
    const val DEFAULT_DEV = "عبدالناصر زمانی"
    const val DEFAULT_EMAIL = "siawshzamani@gmail.com"

    private val _enabledFlow = MutableStateFlow(true)
    val enabledFlow = _enabledFlow.asStateFlow()

    private val _titleFlow = MutableStateFlow(DEFAULT_TITLE)
    val titleFlow = _titleFlow.asStateFlow()

    private val _descFlow = MutableStateFlow(DEFAULT_DESC)
    val descFlow = _descFlow.asStateFlow()

    private val _whatsappFlow = MutableStateFlow(DEFAULT_WHATSAPP)
    val whatsappFlow = _whatsappFlow.asStateFlow()

    private val _devNameFlow = MutableStateFlow(DEFAULT_DEV)
    val devNameFlow = _devNameFlow.asStateFlow()

    private val _emailFlow = MutableStateFlow(DEFAULT_EMAIL)
    val emailFlow = _emailFlow.asStateFlow()

    private val _imageUrlFlow = MutableStateFlow("")
    val imageUrlFlow = _imageUrlFlow.asStateFlow()

    private val _imageB64Flow = MutableStateFlow("")
    val imageB64Flow = _imageB64Flow.asStateFlow()

    private val _productBitmapFlow = MutableStateFlow<ImageBitmap?>(null)
    val productBitmapFlow = _productBitmapFlow.asStateFlow()

    fun initialize(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _enabledFlow.value = prefs.getBoolean(KEY_ENABLED, true)
        _titleFlow.value = prefs.getString(KEY_TITLE, DEFAULT_TITLE) ?: DEFAULT_TITLE
        _descFlow.value = prefs.getString(KEY_DESC, DEFAULT_DESC) ?: DEFAULT_DESC
        _whatsappFlow.value = prefs.getString(KEY_WHATSAPP, DEFAULT_WHATSAPP) ?: DEFAULT_WHATSAPP
        _devNameFlow.value = prefs.getString(KEY_DEV_NAME, DEFAULT_DEV) ?: DEFAULT_DEV
        _emailFlow.value = prefs.getString(KEY_EMAIL, DEFAULT_EMAIL) ?: DEFAULT_EMAIL
        _imageUrlFlow.value = prefs.getString(KEY_IMAGE_URL, "") ?: ""
        _imageB64Flow.value = prefs.getString(KEY_IMAGE_B64, "") ?: ""
        refreshProductBitmap(context)
    }

    fun updateConfig(
        context: Context,
        enabled: Boolean,
        title: String,
        desc: String,
        whatsapp: String,
        devName: String = DEFAULT_DEV,
        email: String = DEFAULT_EMAIL,
        imageUrl: String? = null,
        imageB64: String? = null
    ) {
        _enabledFlow.value = enabled
        _titleFlow.value = title
        _descFlow.value = desc
        _whatsappFlow.value = whatsapp
        _devNameFlow.value = devName
        _emailFlow.value = email
        if (imageUrl != null) _imageUrlFlow.value = imageUrl.trim()
        if (imageB64 != null) _imageB64Flow.value = imageB64.trim()

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
            .putBoolean(KEY_ENABLED, enabled)
            .putString(KEY_TITLE, title)
            .putString(KEY_DESC, desc)
            .putString(KEY_WHATSAPP, whatsapp)
            .putString(KEY_DEV_NAME, devName)
            .putString(KEY_EMAIL, email)
        if (imageUrl != null) editor.putString(KEY_IMAGE_URL, imageUrl.trim())
        if (imageB64 != null) editor.putString(KEY_IMAGE_B64, imageB64.trim())
        editor.apply()

        refreshProductBitmap(context)
    }

    fun decodeBase64Bitmap(b64: String?): ImageBitmap? {
        val clean = b64?.trim().orEmpty()
        if (clean.isBlank()) return null
        return try {
            val raw = clean.substringAfter("base64,", clean)
            val bytes = Base64.decode(raw, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    suspend fun processPickedImageUri(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, boundsOpts)
            }
            val origW = boundsOpts.outWidth
            val origH = boundsOpts.outHeight
            if (origW <= 0 || origH <= 0) return@withContext null

            var sampleSize = 1
            while (origW / sampleSize > 900 || origH / sampleSize > 900) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return@withContext null

            val maxDim = 360
            val scale = minOf(maxDim.toFloat() / decoded.width, maxDim.toFloat() / decoded.height, 1f)
            val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
            val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)
            val scaled = if (targetW != decoded.width || targetH != decoded.height) {
                Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
                    if (it != decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 72, baos)
            scaled.recycle()
            Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    fun refreshProductBitmap(context: Context) {
        val appCtx = context.applicationContext
        val b64 = _imageB64Flow.value.trim()
        val urlStr = _imageUrlFlow.value.trim()

        if (b64.isNotBlank()) {
            CoroutineScope(Dispatchers.IO).launch {
                val bmp = decodeBase64Bitmap(b64)
                if (bmp != null) {
                    _productBitmapFlow.value = bmp
                    return@launch
                }
                if (urlStr.isNotBlank()) {
                    loadFromUrl(appCtx, urlStr)
                } else {
                    _productBitmapFlow.value = null
                }
            }
            return
        }

        if (urlStr.isNotBlank()) {
            CoroutineScope(Dispatchers.IO).launch {
                loadFromUrl(appCtx, urlStr)
            }
        } else {
            _productBitmapFlow.value = null
        }
    }

    private fun loadFromUrl(context: Context, rawUrl: String) {
        var s = rawUrl.trim()
        if (s.isBlank()) {
            _productBitmapFlow.value = null
            return
        }
        if (!s.startsWith("http://") && !s.startsWith("https://")) {
            s = "https://$s"
        }
        val cacheFile = File(context.cacheDir, URL_CACHE_FILE)
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(s).openConnection() as HttpURLConnection).apply {
                connectTimeout = 7000
                readTimeout = 7000
                instanceFollowRedirects = true
            }
            if (conn.responseCode in 200..299) {
                val bytes = conn.inputStream.use { it.readBytes() }
                if (bytes.isNotEmpty()) {
                    val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    if (bmp != null) {
                        cacheFile.writeBytes(bytes)
                        _productBitmapFlow.value = bmp.asImageBitmap()
                        return
                    }
                }
            }
        } catch (_: Exception) {
        } finally {
            conn?.disconnect()
        }

        // Fallback to cached URL bitmap if offline
        if (cacheFile.exists()) {
            try {
                BitmapFactory.decodeFile(cacheFile.absolutePath)?.let {
                    _productBitmapFlow.value = it.asImageBitmap()
                    return
                }
            } catch (_: Exception) {}
        }
        _productBitmapFlow.value = null
    }
}
