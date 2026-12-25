package com.example.data.calendar

enum class AppLanguage(val code: String, val displayName: String, val nativeName: String, val isRtl: Boolean) {
    PERSIAN("fa", "Persian", "فارسی", true),
    PASHTO("ps", "Pashto", "پښتو", true),
    ARABIC("ar", "Arabic", "العربية", true),
    ENGLISH("en", "English", "English", false)
}

enum class CalendarType(val code: String, val titleFa: String, val titlePs: String, val titleAr: String, val titleEn: String) {
    SOLAR("SOLAR", "هجری شمسی", "هجري لمريز", "الهجري الشمسي", "Solar Hijri"),
    LUNAR("LUNAR", "هجری قمری", "هجري قمري", "الهجري القمري", "Lunar Hijri"),
    GREGORIAN("GREGORIAN", "میلادی", "میلادي", "الميلادي", "Gregorian");

    fun getTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.PERSIAN -> titleFa
        AppLanguage.PASHTO -> titlePs
        AppLanguage.ARABIC -> titleAr
        AppLanguage.ENGLISH -> titleEn
    }
}

enum class DigitStyle {
    EASTERN, // ۰۱۲۳۴۵۶۷۸۹
    WESTERN  // 0123456789
}

fun String.toLocalizedDigits(digitStyle: DigitStyle): String {
    if (digitStyle == DigitStyle.WESTERN) return this
    val easternDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    val builder = StringBuilder()
    for (ch in this) {
        if (ch in '0'..'9') {
            builder.append(easternDigits[ch - '0'])
        } else {
            builder.append(ch)
        }
    }
    return builder.toString()
}

fun Int.toLocalizedDigits(digitStyle: DigitStyle): String {
    return this.toString().toLocalizedDigits(digitStyle)
}

enum class AppThemePattern(val code: String, val titleFa: String, val titlePs: String, val titleAr: String, val titleEn: String) {
    SEASONAL_FLOWERS("SEASONAL_FLOWERS", "گل‌های فصلی چهارگانه (بهار، تابستان، خزان، زمستان)", "د څلورو فصلونو ګلان", "أزهار الفصول الأربعة", "Four Seasons Flowers"),
    FLORAL_NATURE("FLORAL", "طرح گل و گیاه (طبیعت و آرامش)", "د ګلانو او بوټو بڼه (طبیعت)", "نمط الأزهار والنباتات", "Floral & Nature Theme"),
    TAZHIB_CLASSIC("TAZHIB", "نقش کتاب و تذهیب (هنر اصیل لاجوردی)", "د کتاب او تذهیب دودیز نقش", "زخرفة الكتب والتذهيب الكلاسيكي", "Traditional Tazhib Illumination"),
    CALLIGRAPHY_ART("CALLIGRAPHY", "خطاطی و خوشنویسی سنتی (نستعلیق)", "دودیزه خطاطي او خوشنویسي", "الخط العربي التقليدي", "Traditional Calligraphy Art"),
    DEFAULT_DARK("DEFAULT", "حالت ساده و کلاسیک", "ساده او کلاسیک حالت", "الوضع البسيط الكلاسيكي", "Simple Classic");

    fun getTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.PERSIAN -> titleFa
        AppLanguage.PASHTO -> titlePs
        AppLanguage.ARABIC -> titleAr
        AppLanguage.ENGLISH -> titleEn
    }
}

enum class AppAppearanceMode(
    val code: String,
    val titleFa: String,
    val titlePs: String,
    val titleAr: String,
    val titleEn: String
) {
    LIGHT("LIGHT", "روشن (روز)", "روښانه (ورځ)", "فاتح (نهاري)", "Light"),
    DARK("DARK", "تیره (شب)", "تیاره (شپه)", "داكن (ليلي)", "Dark"),
    SYSTEM("SYSTEM", "خودکار (سیستم)", "اتومات (سیسټم)", "تلقائي (النظام)", "System");

    fun getTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.PERSIAN -> titleFa
        AppLanguage.PASHTO -> titlePs
        AppLanguage.ARABIC -> titleAr
        AppLanguage.ENGLISH -> titleEn
    }
}
