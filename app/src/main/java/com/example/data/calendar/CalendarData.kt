package com.example.data.calendar

import java.time.DayOfWeek

enum class HolidayRegion(val id: String, val titleFa: String, val titlePs: String, val titleAr: String, val titleEn: String) {
    AFGHANISTAN("afghanistan", "افغانستان (بدون تعطیلات ایران)", "افغانستان (د ایران رخصتیو پرته)", "أفغانستان", "Afghanistan (No Iran Holidays)"),
    IRAN("iran", "ایران", "ایران", "إيران", "Iran"),
    ALL("all", "همه مناسبت‌ها و تعطیلات", "ټول مناسبتونه او رخصتۍ", "الكل", "All Occasions & Holidays");

    fun getTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.PERSIAN -> titleFa
        AppLanguage.PASHTO -> titlePs
        AppLanguage.ARABIC -> titleAr
        AppLanguage.ENGLISH -> titleEn
    }
}

enum class EventScope(val id: String, val titleFa: String, val titlePs: String, val titleAr: String, val titleEn: String) {
    AFGHANISTAN("afghanistan", "افغانستان", "افغانستان", "أفغانستان", "Afghanistan"),
    IRAN("iran", "ایران", "ایران", "إيران", "Iran"),
    ISLAMIC("islamic", "اسلامی مشترک", "ګډ اسلامي", "إسلامي", "Islamic"),
    INTERNATIONAL("international", "بین‌المللی", "نړیوال", "دولي", "International");

    fun getTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.PERSIAN -> titleFa
        AppLanguage.PASHTO -> titlePs
        AppLanguage.ARABIC -> titleAr
        AppLanguage.ENGLISH -> titleEn
    }
}

data class CalendarEvent(
    val titleFa: String,
    val titlePs: String,
    val titleAr: String,
    val titleEn: String,
    val calendarType: CalendarType,
    val month: Int,
    val day: Int,
    val isHoliday: Boolean = false,
    val isHolidayInAfghanistan: Boolean = isHoliday,
    val isHolidayInIran: Boolean = false,
    val scope: EventScope = EventScope.AFGHANISTAN
) {
    fun getTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.PERSIAN -> titleFa
        AppLanguage.PASHTO -> titlePs
        AppLanguage.ARABIC -> titleAr
        AppLanguage.ENGLISH -> titleEn
    }

    fun isHolidayFor(region: HolidayRegion): Boolean = when (region) {
        HolidayRegion.AFGHANISTAN -> isHolidayInAfghanistan
        HolidayRegion.IRAN -> isHolidayInIran
        HolidayRegion.ALL -> isHolidayInAfghanistan || isHolidayInIran
    }

    fun isVisibleIn(region: HolidayRegion): Boolean = when (region) {
        HolidayRegion.AFGHANISTAN -> scope != EventScope.IRAN
        HolidayRegion.IRAN -> scope != EventScope.AFGHANISTAN
        HolidayRegion.ALL -> true
    }
}

enum class SolarNamingVariant(val id: String, val titleFa: String, val titlePs: String, val titleAr: String, val titleEn: String) {
    AFGHAN("afghan", "افغانستان (حمل، ثور، جوزا...)", "افغانستان (وری، ثور، غبرګولی...)", "أفغانستان (الحمل، الثور...)", "Afghan Dialect (Hamal, Sowr...)"),
    IRANIAN("iranian", "ایران (فروردین، اردیبهشت، خرداد...)", "ایران (فروردین، اردیبهشت...)", "إيران (فروردين، أرديبهشت...)", "Iranian Dialect (Farvardin, Ordibehesht...)"),
    PASHTO("pashto", "پښتو (وری، ثور، غبرګولی...)", "پښتو (وری، ثور، غبرګولی...)", "البشتو (وري، ثور...)", "Pashto Naming (Wray, Thor...)"),
    COMBINED("combined", "ترکیبی (حمل / فروردین)", "ترکیبي (حمل / فروردین)", "مشترك (الحمل / فروردين)", "Combined Naming (Hamal / Farvardin)");

    fun getTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.PERSIAN -> titleFa
        AppLanguage.PASHTO -> titlePs
        AppLanguage.ARABIC -> titleAr
        AppLanguage.ENGLISH -> titleEn
    }
}

data class MonthNatureTheme(
    val seasonNameFa: String,
    val seasonNamePs: String,
    val seasonNameAr: String,
    val seasonNameEn: String,
    val emojiIcon: String,
    val accentColorHex: Long,
    val containerColorHex: Long,
    val badgeColorHex: Long
) {
    fun getSeasonName(lang: AppLanguage): String = when (lang) {
        AppLanguage.PERSIAN -> seasonNameFa
        AppLanguage.PASHTO -> seasonNamePs
        AppLanguage.ARABIC -> seasonNameAr
        AppLanguage.ENGLISH -> seasonNameEn
    }
}

object CalendarData {

    // --- SEASONAL NATURE THEMES (طبیعت هر ماه و فصل) ---
    // Spring (بهار) - Months 1, 2, 3 (حمل، ثور، جوزا / فروردین، اردیبهشت، خرداد)
    val SEASON_SPRING = MonthNatureTheme(
        seasonNameFa = "فصل بهار (طبیعت شکوفه و سبزه)",
        seasonNamePs = "د بهار موسم (د ګلانو موسم)",
        seasonNameAr = "فصل الربيع (طبيعة الإخضار)",
        seasonNameEn = "Spring (Fresh Green Nature)",
        emojiIcon = "🌸",
        accentColorHex = 0xFF81C784,    // Light Fresh Green
        containerColorHex = 0xFF1F3825, // Deep Meadow Canopy
        badgeColorHex = 0xFF2E7D32
    )

    // Summer (تابستان) - Months 4, 5, 6 (سرطان، اسد، سنبله / تیر، مرداد، شهریور)
    val SEASON_SUMMER = MonthNatureTheme(
        seasonNameFa = "فصل تابستان (طبیعت آفتاب و گندم‌زار)",
        seasonNamePs = "د اوړي موسم (د لمر او غنمو موسم)",
        seasonNameAr = "فصل الصيف (طبيعة الشواطئ والشمس)",
        seasonNameEn = "Summer (Golden Sunshine)",
        emojiIcon = "☀️",
        accentColorHex = 0xFFFFC107,    // Warm Amber Gold
        containerColorHex = 0xFF3D2E14, // Warm Dusk Amber
        badgeColorHex = 0xFFF57F17
    )

    // Autumn (پاییز) - Months 7, 8, 9 (میزان، عقرب، قوس / مهر، آبان، آذر)
    val SEASON_AUTUMN = MonthNatureTheme(
        seasonNameFa = "فصل پاییز (طبیعت برگ‌های طلایی و مسی)",
        seasonNamePs = "د منې موسم (د پاڼو د توېدلو موسم)",
        seasonNameAr = "فصل الخريف (طبيعة الأوراق الذهبية)",
        seasonNameEn = "Autumn (Copper Leaves Nature)",
        emojiIcon = "🍂",
        accentColorHex = 0xFFFF8A65,    // Copper Foliage
        containerColorHex = 0xFF3E1F18, // Deep Terracotta
        badgeColorHex = 0xFFD84315
    )

    // Winter (زمستان) - Months 10, 11, 12 (جدی، دلو، حوت / دی، بهمن، اسفند)
    val SEASON_WINTER = MonthNatureTheme(
        seasonNameFa = "فصل زمستان (طبیعت برف و یخ فیروزه‌ای)",
        seasonNamePs = "د ژمي موسم (د واورې او یخ موسم)",
        seasonNameAr = "فصل الشتاء (طبيعة الثلوج والصقيع)",
        seasonNameEn = "Winter (Icy Snow & Sapphire)",
        emojiIcon = "❄️",
        accentColorHex = 0xFF80DEEA,    // Icy Cyan
        containerColorHex = 0xFF132B38, // Midnight Sapphire Frost
        badgeColorHex = 0xFF00838F
    )

    fun getSeasonalNatureTheme(solarMonth: Int): MonthNatureTheme {
        return when (solarMonth) {
            1, 2, 3 -> SEASON_SPRING
            4, 5, 6 -> SEASON_SUMMER
            7, 8, 9 -> SEASON_AUTUMN
            else -> SEASON_WINTER
        }
    }

    // --- MONTH NAMES ---

    // 1. Afghan Dialect Month Names (حمل، ثور، جوزا...)
    val SOLAR_MONTH_NAMES_AFGHAN_FA = listOf(
        "حمل", "ثور", "جوزا", "سرطان", "اسد", "سنبله",
        "میزان", "عقرب", "قوس", "جدی", "دلو", "حوت"
    )

    val SOLAR_MONTH_NAMES_AFGHAN_PS = listOf(
        "وری", "ثور", "غبرګولی", "چنګاښ", "زمرری", "وږی",
        "تلې", "لړم", "لیندۍ", "مرغومی", "سلواغه", "کب"
    )

    val SOLAR_MONTH_NAMES_AFGHAN_AR = listOf(
        "الحمل", "الثور", "الجوزاء", "السرطان", "الأسد", "السنبلة",
        "الميزان", "العقرب", "القوس", "الجدي", "الدلو", "الحوت"
    )

    val SOLAR_MONTH_NAMES_AFGHAN_EN = listOf(
        "Hamal", "Sowr", "Jawza", "Saratan", "Assad", "Sonbola",
        "Mizan", "Aqrab", "Qows", "Jadi", "Dalwa", "Hoot"
    )

    // 2. Iranian Dialect Month Names (فروردین، اردیبهشت، خرداد...)
    val SOLAR_MONTH_NAMES_IRANIAN_FA = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    val SOLAR_MONTH_NAMES_IRANIAN_PS = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    val SOLAR_MONTH_NAMES_IRANIAN_AR = listOf(
        "فروردين", "أرديبهشت", "خرداد", "تير", "مرداد", "شهريور",
        "مهر", "آبان", "آذر", "دي", "بهمن", "إسفند"
    )

    val SOLAR_MONTH_NAMES_IRANIAN_EN = listOf(
        "Farvardin", "Ordibehesht", "Khordad", "Tir", "Amordad", "Shahrivar",
        "Mehr", "Aban", "Azar", "Dey", "Bahman", "Esfand"
    )

    // 3. Lunar Hijri Month Names
    val HIJRI_MONTH_NAMES_FA = listOf("محرم", "صفر", "ربیع‌الأول", "ربیع‌الثانی", "جمادی‌الأول", "جمادی‌الثانی", "رجب", "شعبان", "رمضان", "شوال", "ذی‌القعده", "ذی‌الحجه")
    val HIJRI_MONTH_NAMES_PS = listOf("محرم", "صفر", "ربیع الأول", "ربیع الثاني", "جمادي الأول", "جمادي الثاني", "رجب", "شعبان", "رمضان", "شوال", "ذی القعده", "ذی الحجه")
    val HIJRI_MONTH_NAMES_AR = listOf("محرم", "صفر", "ربيع الأول", "ربيع الثاني", "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة")
    val HIJRI_MONTH_NAMES_EN = listOf("Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani", "Jumada al-Awwal", "Jumada al-Thani", "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah")

    // 4. Gregorian Month Names
    val GREGORIAN_MONTH_NAMES_FA = listOf("ژانویه", "فوریه", "مارس", "آوریل", "مه", "ژوئن", "ژوئیه", "اوت", "سپتامبر", "اکتبر", "نوامبر", "دسامبر")
    val GREGORIAN_MONTH_NAMES_AFGHAN_FA = listOf("جنوری", "فبروری", "مارچ", "اپریل", "می", "جون", "جولای", "اگست", "سپتمبر", "اکتوبر", "نومبر", "دسمبر")
    val GREGORIAN_MONTH_NAMES_PS = listOf("جنوري", "فبروري", "مارچ", "اپریل", "می", "جون", "جولای", "اگست", "سیپتمبر", "اکتوبر", "نومبر", "دسمبر")
    val GREGORIAN_MONTH_NAMES_AR = listOf("يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر")
    val GREGORIAN_MONTH_NAMES_EN = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")

    fun getMonthName(
        type: CalendarType,
        month: Int,
        lang: AppLanguage,
        solarVariant: SolarNamingVariant = SolarNamingVariant.AFGHAN
    ): String {
        val index = (month - 1).coerceIn(0, 11)
        return when (type) {
            CalendarType.SOLAR -> when (solarVariant) {
                SolarNamingVariant.AFGHAN -> when (lang) {
                    AppLanguage.PERSIAN -> SOLAR_MONTH_NAMES_AFGHAN_FA[index]
                    AppLanguage.PASHTO -> SOLAR_MONTH_NAMES_AFGHAN_PS[index]
                    AppLanguage.ARABIC -> SOLAR_MONTH_NAMES_AFGHAN_AR[index]
                    AppLanguage.ENGLISH -> SOLAR_MONTH_NAMES_AFGHAN_EN[index]
                }
                SolarNamingVariant.IRANIAN -> when (lang) {
                    AppLanguage.PERSIAN -> SOLAR_MONTH_NAMES_IRANIAN_FA[index]
                    AppLanguage.PASHTO -> SOLAR_MONTH_NAMES_IRANIAN_PS[index]
                    AppLanguage.ARABIC -> SOLAR_MONTH_NAMES_IRANIAN_AR[index]
                    AppLanguage.ENGLISH -> SOLAR_MONTH_NAMES_IRANIAN_EN[index]
                }
                SolarNamingVariant.PASHTO -> SOLAR_MONTH_NAMES_AFGHAN_PS[index]
                SolarNamingVariant.COMBINED -> {
                    val afg = SOLAR_MONTH_NAMES_AFGHAN_FA[index]
                    val irn = SOLAR_MONTH_NAMES_IRANIAN_FA[index]
                    if (lang == AppLanguage.ENGLISH) "${SOLAR_MONTH_NAMES_AFGHAN_EN[index]} ($irn)"
                    else "$afg ($irn)"
                }
            }
            CalendarType.LUNAR -> when (lang) {
                AppLanguage.PERSIAN -> HIJRI_MONTH_NAMES_FA[index]
                AppLanguage.PASHTO -> HIJRI_MONTH_NAMES_PS[index]
                AppLanguage.ARABIC -> HIJRI_MONTH_NAMES_AR[index]
                AppLanguage.ENGLISH -> HIJRI_MONTH_NAMES_EN[index]
            }
            CalendarType.GREGORIAN -> when (lang) {
                AppLanguage.PERSIAN -> when (solarVariant) {
                    SolarNamingVariant.AFGHAN -> GREGORIAN_MONTH_NAMES_AFGHAN_FA[index]
                    SolarNamingVariant.IRANIAN -> GREGORIAN_MONTH_NAMES_FA[index]
                    SolarNamingVariant.PASHTO -> GREGORIAN_MONTH_NAMES_PS[index]
                    SolarNamingVariant.COMBINED -> "${GREGORIAN_MONTH_NAMES_AFGHAN_FA[index]} (${GREGORIAN_MONTH_NAMES_FA[index]})"
                }
                AppLanguage.PASHTO -> GREGORIAN_MONTH_NAMES_PS[index]
                AppLanguage.ARABIC -> GREGORIAN_MONTH_NAMES_AR[index]
                AppLanguage.ENGLISH -> GREGORIAN_MONTH_NAMES_EN[index]
            }
        }
    }

    // --- DAY OF WEEK NAMES ---
    // Starting Saturday (index 0) to Friday (index 6) for Solar/Lunar RTL culture
    val WEEKDAY_NAMES_FA = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه")
    val WEEKDAY_SHORT_FA = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")

    val WEEKDAY_NAMES_PS = listOf("نښته (شنبه)", "یک شنبې", "دوه شنبې", "درې شنبې", "څلور شنبې", "پنځنۍ", "جمعه (سخته)")
    val WEEKDAY_SHORT_PS = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")

    val WEEKDAY_NAMES_AR = listOf("السبت", "الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة")
    val WEEKDAY_SHORT_AR = listOf("س", "ح", "ن", "ث", "ر", "خ", "ج")

    val WEEKDAY_NAMES_EN = listOf("Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday")
    val WEEKDAY_SHORT_EN = listOf("Sat", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri")

    fun getWeekdayName(dayOfWeek: DayOfWeek, lang: AppLanguage): String {
        val saturdayIndex = when (dayOfWeek) {
            DayOfWeek.SATURDAY -> 0
            DayOfWeek.SUNDAY -> 1
            DayOfWeek.MONDAY -> 2
            DayOfWeek.TUESDAY -> 3
            DayOfWeek.WEDNESDAY -> 4
            DayOfWeek.THURSDAY -> 5
            DayOfWeek.FRIDAY -> 6
        }
        return when (lang) {
            AppLanguage.PERSIAN -> WEEKDAY_NAMES_FA[saturdayIndex]
            AppLanguage.PASHTO -> WEEKDAY_NAMES_PS[saturdayIndex]
            AppLanguage.ARABIC -> WEEKDAY_NAMES_AR[saturdayIndex]
            AppLanguage.ENGLISH -> WEEKDAY_NAMES_EN[saturdayIndex]
        }
    }

    fun getWeekdayShortNames(lang: AppLanguage): List<String> {
        return when (lang) {
            AppLanguage.PERSIAN -> WEEKDAY_SHORT_FA
            AppLanguage.PASHTO -> WEEKDAY_SHORT_PS
            AppLanguage.ARABIC -> WEEKDAY_SHORT_AR
            AppLanguage.ENGLISH -> WEEKDAY_SHORT_EN
        }
    }

    // --- ZODIAC SIGNS ---
    val ZODIAC_SIGNS = listOf(
        Triple("حمل (بره)", "وری", "Aries ♈"),
        Triple("ثور (گاو)", "غبرګولی", "Taurus ♉"),
        Triple("جوزا (دوپیکر)", "جوزا", "Gemini ♊"),
        Triple("سرطان (خرچنگ)", "چنګاښ", "Cancer ♋"),
        Triple("اسد (شیر)", "زمرری", "Leo ♌"),
        Triple("سنبله (خوشه)", "وږی", "Virgo ♍"),
        Triple("میزان (ترازو)", "تلې", "Libra ♎"),
        Triple("عقرب (کژدم)", "لړم", "Scorpio ♏"),
        Triple("قوس (کمان)", "لیندۍ", "Sagittarius ♐"),
        Triple("جدی (بزغاله)", "مرغومی", "Capricorn ♑"),
        Triple("دلو (آب‌پاش)", "سلواغه", "Aquarius ♒"),
        Triple("حوت (ماهی)", "کب", "Pisces ♓")
    )

    fun getZodiacSign(solarMonth: Int, lang: AppLanguage): String {
        val index = (solarMonth - 1).coerceIn(0, 11)
        val sign = ZODIAC_SIGNS[index]
        return when (lang) {
            AppLanguage.PERSIAN, AppLanguage.ARABIC -> sign.first
            AppLanguage.PASHTO -> sign.second
            AppLanguage.ENGLISH -> sign.third
        }
    }

    // --- PREDEFINED EVENTS & HOLIDAYS ---
    val EVENTS_LIST = listOf(
        // === مناسبت‌ها و رخصتی‌های رسمی افغانستان و تقویم شمسی ===
        CalendarEvent(
            titleFa = "عید نوروز و روز دهقان (رخصتی عمومی افغانستان)",
            titlePs = "د نوي کال اختر او د بزګر ورځ (عمومي رخصتي)",
            titleAr = "عيد النوروز ويوم الفلاح (عطلة رسمية)",
            titleEn = "Nowruz & Farmers Day (Afghanistan Holiday)",
            calendarType = CalendarType.SOLAR, month = 1, day = 1,
            isHoliday = true, isHolidayInAfghanistan = true, isHolidayInIran = true,
            scope = EventScope.AFGHANISTAN
        ),
        CalendarEvent(
            titleFa = "روز شکست و خروج قشون سرخ شوروی از افغانستان",
            titlePs = "له افغانستان څخه د شوروي د سرو لښکرو د وتلو ورځ",
            titleAr = "ذكرى اندحار وخروج القوات السوفيتية من أفغانستان",
            titleEn = "Soviet Troop Withdrawal Day (Afghanistan Holiday)",
            calendarType = CalendarType.SOLAR, month = 11, day = 26,
            isHoliday = true, isHolidayInAfghanistan = true, isHolidayInIran = false,
            scope = EventScope.AFGHANISTAN
        ),
        CalendarEvent(
            titleFa = "روز پیروزی جهاد مردم افغانستان (۸ ثور)",
            titlePs = "د مجاهدینو د بریا او جهاد د بریالیتوب ورځ (۸ غویی)",
            titleAr = "يوم انتصار الجهاد في أفغانستان",
            titleEn = "Afghanistan Victory Day (8 Sawr Holiday)",
            calendarType = CalendarType.SOLAR, month = 2, day = 8,
            isHoliday = true, isHolidayInAfghanistan = true, isHolidayInIran = false,
            scope = EventScope.AFGHANISTAN
        ),
        CalendarEvent(
            titleFa = "روز خروج نیروهای خارجی و پایان اشغال در افغانستان (۲۴ اسد)",
            titlePs = "د بهرنیو ځواکونو د وتلو او د کابل د فتحې ورځ (۲۴ زمری)",
            titleAr = "يوم انسحاب القوات الأجنبية من أفغانستان (۲۴ أسد)",
            titleEn = "Foreign Troop Departure & Victory Day (24 Asad Holiday)",
            calendarType = CalendarType.SOLAR, month = 5, day = 24,
            isHoliday = true, isHolidayInAfghanistan = true, isHolidayInIran = false,
            scope = EventScope.AFGHANISTAN
        ),
        CalendarEvent(
            titleFa = "روز استرداد استقلال کشور افغانستان (۲۸ اسد)",
            titlePs = "د افغانستان د خپلواکۍ د بېرته اخیستلو ملي ورځ (۲۸ زمری)",
            titleAr = "اليوم الوطني لاستقلال أفغانستان (۲۸ أسد)",
            titleEn = "Afghan Independence Day (28 Asad Holiday)",
            calendarType = CalendarType.SOLAR, month = 5, day = 28,
            isHoliday = true, isHolidayInAfghanistan = true, isHolidayInIran = false,
            scope = EventScope.AFGHANISTAN
        ),
        CalendarEvent(
            titleFa = "روز ملی زبان مادری در افغانستان",
            titlePs = "د مورنۍ ژبې ملي ورځ په افغانستان کې",
            titleAr = "اليوم الوطني للغة الأم في أفغانستان",
            titleEn = "National Mother Language Day",
            calendarType = CalendarType.SOLAR, month = 12, day = 2,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.AFGHANISTAN
        ),
        CalendarEvent(
            titleFa = "روز بزرگداشت مولانا جلال‌الدین محمد بلخی",
            titlePs = "د مولانا جلال الدین محمد بلخي د لمانځنې ورځ",
            titleAr = "يوم تكريم مولانا جلال الدين الرومي البلخي",
            titleEn = "Rumi Commemoration Day",
            calendarType = CalendarType.SOLAR, month = 7, day = 8,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.AFGHANISTAN
        ),
        CalendarEvent(
            titleFa = "روز بزرگداشت ابوریحان بیرونی",
            titlePs = "د ابوریحان البیروني د لمانځنې ورځ",
            titleAr = "يوم تكريم أبي الريحان البيروني",
            titleEn = "Abu Rayhan al-Biruni Day",
            calendarType = CalendarType.SOLAR, month = 6, day = 13,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.AFGHANISTAN
        ),
        CalendarEvent(
            titleFa = "روز بزرگداشت حکیم ناصرخسرو بلخی",
            titlePs = "د حکیم ناصر خسرو بلخي د لمانځنې ورځ",
            titleAr = "يوم تكريم الحكيم ناصر خسرو البلخي",
            titleEn = "Nasir Khusraw Commemoration Day",
            calendarType = CalendarType.SOLAR, month = 6, day = 12,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.AFGHANISTAN
        ),
        CalendarEvent(
            titleFa = "روز پزشک (گرامی‌داشت ابن‌سینا بلخی)",
            titlePs = "د ډاکټر ورځ (د ابن سینا بلخي لمانځنه)",
            titleAr = "يوم الطبيب (تكريم ابن سينا)",
            titleEn = "Doctor's Day (Avicenna)",
            calendarType = CalendarType.SOLAR, month = 6, day = 1,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.AFGHANISTAN
        ),
        CalendarEvent(
            titleFa = "شب یلدا / چله (بلندترین شب سال)",
            titlePs = "د یلدا شپه (د کال تر ټولو اوږده شپه)",
            titleAr = "ليلة يلدا (أطول ليلة في السنة)",
            titleEn = "Yalda Night (Winter Solstice)",
            calendarType = CalendarType.SOLAR, month = 9, day = 30,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.AFGHANISTAN
        ),

        // === مناسبت‌های اختصاصی تقویم ایران (در افغانستان تعطیل نیستند) ===
        CalendarEvent(
            titleFa = "روز جمهوری اسلامی (تعطیل اختصاصی ایران)",
            titlePs = "د اسلامي جمهوریت ورځ (د ایران رخصتي)",
            titleAr = "يوم الجمهورية الإسلامية (عطلة في إيران)",
            titleEn = "Islamic Republic Day (Iran Holiday Only)",
            calendarType = CalendarType.SOLAR, month = 1, day = 12,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = true,
            scope = EventScope.IRAN
        ),
        CalendarEvent(
            titleFa = "روز طبیعت / سیزده‌بدر (تعطیل اختصاصی ایران)",
            titlePs = "د طبیعت ورځ (د ایران رخصتي)",
            titleAr = "يوم الطبيعة (عطلة في إيران)",
            titleEn = "Nature Day / Sizdah Bedar (Iran Holiday Only)",
            calendarType = CalendarType.SOLAR, month = 1, day = 13,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = true,
            scope = EventScope.IRAN
        ),
        CalendarEvent(
            titleFa = "روز بزرگداشت فردوسی",
            titlePs = "د فردوسي لمانځنه",
            titleAr = "يوم الفردوسي",
            titleEn = "Ferdowsi Day",
            calendarType = CalendarType.SOLAR, month = 2, day = 25,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.IRAN
        ),
        CalendarEvent(
            titleFa = "روز بزرگداشت حافظ شیرازی",
            titlePs = "د حافظ لمانځنه",
            titleAr = "يوم تكريم حافظ الشيرازي",
            titleEn = "Hafez Day",
            calendarType = CalendarType.SOLAR, month = 7, day = 20,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.IRAN
        ),
        CalendarEvent(
            titleFa = "پیروزی انقلاب اسلامی ایران (تعطیل اختصاصی ایران)",
            titlePs = "د انقلاب بریا (د ایران رخصتي)",
            titleAr = "ذكرى انتصار الثورة (عطلة في إيران)",
            titleEn = "Revolution Day (Iran Holiday Only)",
            calendarType = CalendarType.SOLAR, month = 11, day = 22,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = true,
            scope = EventScope.IRAN
        ),
        CalendarEvent(
            titleFa = "روز ملی شدن صنعت نفت در ایران (تعطیل اختصاصی ایران)",
            titlePs = "د تیلو ملي کیدو ورځ (د ایران رخصتي)",
            titleAr = "يوم تأميم النفط (عطلة في إيران)",
            titleEn = "Oil Nationalization Day (Iran Holiday Only)",
            calendarType = CalendarType.SOLAR, month = 12, day = 29,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = true,
            scope = EventScope.IRAN
        ),

        // === مناسبت‌ها و رخصتی‌های مشترک قمری و اسلامی ===
        CalendarEvent(
            titleFa = "آغاز سال نو هجری قمری",
            titlePs = "د نوي هجري قمري کال پیل",
            titleAr = "رأس السنة الهجرية القمرية",
            titleEn = "Islamic New Year",
            calendarType = CalendarType.LUNAR, month = 1, day = 1,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.ISLAMIC
        ),
        CalendarEvent(
            titleFa = "روز تاسوعای حسینی (تعطیل در ایران)",
            titlePs = "د تاسوعا ورځ",
            titleAr = "يوم تاسوعاء",
            titleEn = "Tasua Day (Iran Holiday)",
            calendarType = CalendarType.LUNAR, month = 1, day = 9,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = true,
            scope = EventScope.IRAN
        ),
        CalendarEvent(
            titleFa = "روز عاشورای حسینی (۱۰ محرم)",
            titlePs = "د عاشورا ورځ (۱۰ محرم)",
            titleAr = "يوم عاشوراء المبارك",
            titleEn = "Ashura Day (Holiday)",
            calendarType = CalendarType.LUNAR, month = 1, day = 10,
            isHoliday = true, isHolidayInAfghanistan = true, isHolidayInIran = true,
            scope = EventScope.ISLAMIC
        ),
        CalendarEvent(
            titleFa = "اربعین حسینی (تعطیل در ایران)",
            titlePs = "د اربعین ورځ",
            titleAr = "الأربعين الحسيني",
            titleEn = "Arbaeen (Iran Holiday)",
            calendarType = CalendarType.LUNAR, month = 2, day = 20,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = true,
            scope = EventScope.IRAN
        ),
        CalendarEvent(
            titleFa = "رحلت پیامبر اکرم (ص) و شهادت امام حسن (ع) (تعطیل در ایران)",
            titlePs = "د پیغمبر اکرم (ص) رحلت",
            titleAr = "وفاة النبي محمد (ص)",
            titleEn = "Prophet Muhammad Demise (Iran Holiday)",
            calendarType = CalendarType.LUNAR, month = 2, day = 28,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = true,
            scope = EventScope.IRAN
        ),
        CalendarEvent(
            titleFa = "میلاد مسعود پیامبر اکرم (ص) (۱۲ ربیع‌الأول - رخصتی رسمی افغانستان)",
            titlePs = "د حضرت محمد (ص) د زوکړې مبارکه ورځ (۱۲ د ربیع الاول)",
            titleAr = "المولد النبوي الشريف (۱۲ ربيع الأول)",
            titleEn = "Mawlid an-Nabi (Prophet's Birthday - Afghanistan Holiday)",
            calendarType = CalendarType.LUNAR, month = 3, day = 12,
            isHoliday = true, isHolidayInAfghanistan = true, isHolidayInIran = false,
            scope = EventScope.ISLAMIC
        ),
        CalendarEvent(
            titleFa = "میلاد پیامبر اکرم (ص) به روایت شیعه و امام جعفر صادق (ع) (تعطیل در ایران)",
            titlePs = "د پیغمبر اکرم (ص) زوکړه او امام صادق (ع)",
            titleAr = "المولد النبوي ومولد الإمام الصادق (ع)",
            titleEn = "Prophet's Birthday (17 Rabi' - Iran Holiday)",
            calendarType = CalendarType.LUNAR, month = 3, day = 17,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = true,
            scope = EventScope.IRAN
        ),
        CalendarEvent(
            titleFa = "ولادت حضرت علی (ع) (روز پدر - تعطیل در ایران)",
            titlePs = "د حضرت علي (ع) د زوکړې ورځ",
            titleAr = "مولد الإمام علي (ع)",
            titleEn = "Imam Ali Birthday (Iran Holiday)",
            calendarType = CalendarType.LUNAR, month = 7, day = 13,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = true,
            scope = EventScope.IRAN
        ),
        CalendarEvent(
            titleFa = "مبعث پیامبر اکرم (ص) (تعطیل در ایران)",
            titlePs = "د پیغمبر اکرم (ص) د بعثت مبارکه ورځ",
            titleAr = "المبعث النبوي الشريف",
            titleEn = "Prophet's Ascension Mab'ath (Iran Holiday)",
            calendarType = CalendarType.LUNAR, month = 7, day = 27,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = true,
            scope = EventScope.IRAN
        ),
        CalendarEvent(
            titleFa = "ولادت حضرت مهدی (عج) (نیمه شعبان - تعطیل در ایران)",
            titlePs = "د نیمه شعبان جشن",
            titleAr = "مولد الإمام المهدي (عج)",
            titleEn = "Mid-Sha'ban (Iran Holiday)",
            calendarType = CalendarType.LUNAR, month = 8, day = 15,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = true,
            scope = EventScope.IRAN
        ),
        CalendarEvent(
            titleFa = "آغاز ماه مبارک رمضان",
            titlePs = "د روژې د مبارکې میاشتې پیل",
            titleAr = "أول أيام شهر رمضان المبارك",
            titleEn = "First Day of Ramadan",
            calendarType = CalendarType.LUNAR, month = 9, day = 1,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.ISLAMIC
        ),
        CalendarEvent(
            titleFa = "شب‌های مبارک قدر و شهادت حضرت علی (رض)",
            titlePs = "د قدر مبارکې شپې او د حضرت علي (رض) شهادت",
            titleAr = "ليلة القدر المباركة وذكرى استشهاد سيدنا علي (رض)",
            titleEn = "Laylat al-Qadr & Martyrdom of Hazrat Ali (RA)",
            calendarType = CalendarType.LUNAR, month = 9, day = 21,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = true,
            scope = EventScope.ISLAMIC
        ),
        CalendarEvent(
            titleFa = "عید سعید فطر (اول شوال - ۳ روز رخصتی عمومی در افغانستان)",
            titlePs = "کوچنی اختر (لومړۍ ورځ - ۳ ورځې عمومي رخصتي په افغانستان کې)",
            titleAr = "عيد الفطر المبارك (عطلة رسمية ۳ أيام)",
            titleEn = "Eid al-Fitr (First Day - Afghanistan Public Holiday)",
            calendarType = CalendarType.LUNAR, month = 10, day = 1,
            isHoliday = true, isHolidayInAfghanistan = true, isHolidayInIran = true,
            scope = EventScope.ISLAMIC
        ),
        CalendarEvent(
            titleFa = "عید سعید فطر (دومین روز رخصتی)",
            titlePs = "د کوچني اختر دویمه ورځ (رخصتي)",
            titleAr = "ثاني أيام عيد الفطر المبارك",
            titleEn = "Eid al-Fitr (Day 2 - Afghanistan Public Holiday)",
            calendarType = CalendarType.LUNAR, month = 10, day = 2,
            isHoliday = true, isHolidayInAfghanistan = true, isHolidayInIran = true,
            scope = EventScope.ISLAMIC
        ),
        CalendarEvent(
            titleFa = "عید سعید فطر (سومین روز رخصتی)",
            titlePs = "د کوچني اختر درېیمه ورځ (رخصتي)",
            titleAr = "ثالث أيام عيد الفطر المبارك",
            titleEn = "Eid al-Fitr (Day 3 - Afghanistan Public Holiday)",
            calendarType = CalendarType.LUNAR, month = 10, day = 3,
            isHoliday = true, isHolidayInAfghanistan = true, isHolidayInIran = false,
            scope = EventScope.ISLAMIC
        ),
        CalendarEvent(
            titleFa = "روز عرفه (۹ ذی‌الحجه - رخصتی رسمی در افغانستان)",
            titlePs = "د عرفې مبارکه ورځ (۹ د ذی الحجې - په افغانستان کې رخصتي)",
            titleAr = "يوم عرفة المبارك (عطلة رسمية)",
            titleEn = "Arafah Day (Afghanistan Public Holiday)",
            calendarType = CalendarType.LUNAR, month = 12, day = 9,
            isHoliday = true, isHolidayInAfghanistan = true, isHolidayInIran = false,
            scope = EventScope.ISLAMIC
        ),
        CalendarEvent(
            titleFa = "عید سعید قربان (۱۰ ذی‌الحجه - روز اول رخصتی عمومی)",
            titlePs = "لوی اختر (۱۰ د ذی الحجې - د لوی اختر لومړۍ ورځ)",
            titleAr = "عيد الأضحى المبارك (أول أيام العيد)",
            titleEn = "Eid al-Adha (Day 1 - Afghanistan Public Holiday)",
            calendarType = CalendarType.LUNAR, month = 12, day = 10,
            isHoliday = true, isHolidayInAfghanistan = true, isHolidayInIran = true,
            scope = EventScope.ISLAMIC
        ),
        CalendarEvent(
            titleFa = "عید سعید قربان (دومین روز رخصتی)",
            titlePs = "د لوی اختر دویمه ورځ (رخصتي)",
            titleAr = "ثاني أيام عيد الأضحى المبارك",
            titleEn = "Eid al-Adha (Day 2 - Afghanistan Public Holiday)",
            calendarType = CalendarType.LUNAR, month = 12, day = 11,
            isHoliday = true, isHolidayInAfghanistan = true, isHolidayInIran = false,
            scope = EventScope.ISLAMIC
        ),
        CalendarEvent(
            titleFa = "عید سعید قربان (سومین روز رخصتی)",
            titlePs = "د لوی اختر درېیمه ورځ (رخصتي)",
            titleAr = "ثالث أيام عيد الأضحى المبارك",
            titleEn = "Eid al-Adha (Day 3 - Afghanistan Public Holiday)",
            calendarType = CalendarType.LUNAR, month = 12, day = 12,
            isHoliday = true, isHolidayInAfghanistan = true, isHolidayInIran = false,
            scope = EventScope.ISLAMIC
        ),
        CalendarEvent(
            titleFa = "عید سعید غدیر خم (تعطیل در ایران)",
            titlePs = "د غدیر اختر",
            titleAr = "عيد الغدير الأغر",
            titleEn = "Eid al-Ghadir (Iran Holiday)",
            calendarType = CalendarType.LUNAR, month = 12, day = 18,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = true,
            scope = EventScope.IRAN
        ),

        // === مناسبت‌های بین‌المللی و رویدادهای جهانی میلادی (World & International Events) ===
        // ژانویه (January)
        CalendarEvent(
            titleFa = "آغاز سال نو میلادی",
            titlePs = "د میلادي نوي کال پیل",
            titleAr = "رأس السنة الميلادية",
            titleEn = "New Year's Day",
            calendarType = CalendarType.GREGORIAN, month = 1, day = 1,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز بین‌المللی آموزش و تعلیم (یونسکو)",
            titlePs = "د ښوونې او روزنې نړیواله ورځ",
            titleAr = "اليوم الدولي للتعليم",
            titleEn = "International Day of Education",
            calendarType = CalendarType.GREGORIAN, month = 1, day = 24,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),

        // فوریه (February)
        CalendarEvent(
            titleFa = "روز جهانی مبارزه با سرطان",
            titlePs = "د سرطان پر وړاندې د مبارزې نړیواله ورځ",
            titleAr = "اليوم العالمي للسرطان",
            titleEn = "World Cancer Day",
            calendarType = CalendarType.GREGORIAN, month = 2, day = 4,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی رادیو (یونسکو)",
            titlePs = "د راډیو نړیواله ورځ",
            titleAr = "اليوم العالمي للإذاعة",
            titleEn = "World Radio Day",
            calendarType = CalendarType.GREGORIAN, month = 2, day = 13,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز بین‌المللی زبان مادری (یونسکو)",
            titlePs = "د مورنۍ ژبې نړیواله ورځ",
            titleAr = "اليوم الدولي للغة الأم",
            titleEn = "International Mother Language Day",
            calendarType = CalendarType.GREGORIAN, month = 2, day = 21,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),

        // مارس (March)
        CalendarEvent(
            titleFa = "روز جهانی حیات وحش",
            titlePs = "د وحشي ژوو نړیواله ورځ",
            titleAr = "اليوم العالمي للحياة البرية",
            titleEn = "World Wildlife Day",
            calendarType = CalendarType.GREGORIAN, month = 3, day = 3,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی زن",
            titlePs = "د ښځو نړیواله ورځ",
            titleAr = "اليوم العالمي للمرأة",
            titleEn = "International Women's Day",
            calendarType = CalendarType.GREGORIAN, month = 3, day = 8,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی جنگل‌ها و شعر (یونسکو)",
            titlePs = "د ځنګلونو او شعر نړیواله ورځ",
            titleAr = "اليوم العالمي للغابات والشعر",
            titleEn = "World Forestry & Poetry Day",
            calendarType = CalendarType.GREGORIAN, month = 3, day = 21,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی آب",
            titlePs = "د اوبو نړیواله ورځ",
            titleAr = "اليوم العالمي للمياه",
            titleEn = "World Water Day",
            calendarType = CalendarType.GREGORIAN, month = 3, day = 22,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی هواشناسی",
            titlePs = "د هوا پېژندنې نړیواله ورځ",
            titleAr = "اليوم العالمي للأرصاد الجوية",
            titleEn = "World Meteorological Day",
            calendarType = CalendarType.GREGORIAN, month = 3, day = 23,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),

        // آوریل (April)
        CalendarEvent(
            titleFa = "روز جهانی بهداشت و سلامت (WHO)",
            titlePs = "د روغتیا نړیواله ورځ",
            titleAr = "يوم الصحة العالمي",
            titleEn = "World Health Day",
            calendarType = CalendarType.GREGORIAN, month = 4, day = 7,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی زمین پاک",
            titlePs = "د پاکې ځمکې نړیواله ورځ",
            titleAr = "يوم الأرض العالمي",
            titleEn = "Earth Day",
            calendarType = CalendarType.GREGORIAN, month = 4, day = 22,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی کتاب و حق نشر",
            titlePs = "د کتاب او چاپ حق نړیواله ورځ",
            titleAr = "اليوم العالمي للكتاب وحقوق المؤلف",
            titleEn = "World Book and Copyright Day",
            calendarType = CalendarType.GREGORIAN, month = 4, day = 23,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی مالاریا",
            titlePs = "د ملاریا پر وړاندې د مبارزې نړیواله ورځ",
            titleAr = "اليوم العالمي للملاريا",
            titleEn = "World Malaria Day",
            calendarType = CalendarType.GREGORIAN, month = 4, day = 25,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),

        // مِی (May)
        CalendarEvent(
            titleFa = "روز جهانی کارگر (۱ مِی - رخصتی در قانون کار افغانستان)",
            titlePs = "د کارګرانو نړیواله ورځ (۱ د می - رخصتي)",
            titleAr = "اليوم العالمي للعمال (عطلة رسمية)",
            titleEn = "International Workers' Day (Holiday)",
            calendarType = CalendarType.GREGORIAN, month = 5, day = 1,
            isHoliday = true, isHolidayInAfghanistan = true, isHolidayInIran = true,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی آزادی مطبوعات",
            titlePs = "د مطبوعاتو د ازادۍ نړیواله ورځ",
            titleAr = "اليوم العالمي لحرية الصحافة",
            titleEn = "World Press Freedom Day",
            calendarType = CalendarType.GREGORIAN, month = 5, day = 3,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی هلال احمر و صلیب سرخ",
            titlePs = "د سرې میاشتې او سره صلیب نړیواله ورځ",
            titleAr = "اليوم العالمي للهلال الأحمر والصليب الأحمر",
            titleEn = "World Red Cross and Red Crescent Day",
            calendarType = CalendarType.GREGORIAN, month = 5, day = 8,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی خانواده",
            titlePs = "د کورنۍ نړیواله ورځ",
            titleAr = "اليوم الدولي للأسر",
            titleEn = "International Day of Families",
            calendarType = CalendarType.GREGORIAN, month = 5, day = 15,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی مبارزه با دخانیات (بدون دخانیات)",
            titlePs = "د تمباکو نه څکولو نړیواله ورځ",
            titleAr = "اليوم العالمي للامتناع عن تعاطي التبغ",
            titleEn = "World No Tobacco Day",
            calendarType = CalendarType.GREGORIAN, month = 5, day = 31,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),

        // ژوئن (June)
        CalendarEvent(
            titleFa = "روز جهانی محیط زیست",
            titlePs = "د چاپیریال ساتنې نړیواله ورځ",
            titleAr = "اليوم العالمي للبيئة",
            titleEn = "World Environment Day",
            calendarType = CalendarType.GREGORIAN, month = 6, day = 5,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی مبارزه با کار کودکان",
            titlePs = "د ماشومانو د کار پر وړاندې د مبارزې نړیواله ورځ",
            titleAr = "اليوم العالمي لمكافحة عمل الأطفال",
            titleEn = "World Day Against Child Labour",
            calendarType = CalendarType.GREGORIAN, month = 6, day = 12,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی اهدای خون",
            titlePs = "د وینې ورکولو نړیواله ورځ",
            titleAr = "اليوم العالمي للمتبرعين بالدم",
            titleEn = "World Blood Donor Day",
            calendarType = CalendarType.GREGORIAN, month = 6, day = 14,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی پناهندگان",
            titlePs = "د کډوالو نړیواله ورځ",
            titleAr = "اليوم العالمي للاجئين",
            titleEn = "World Refugee Day",
            calendarType = CalendarType.GREGORIAN, month = 6, day = 20,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),

        // ژوئیه (July)
        CalendarEvent(
            titleFa = "روز جهانی جمعیت",
            titlePs = "د نفوس نړیواله ورځ",
            titleAr = "اليوم العالمي للسكان",
            titleEn = "World Population Day",
            calendarType = CalendarType.GREGORIAN, month = 7, day = 11,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز بین‌المللی مهارت‌های جوانان",
            titlePs = "د ځوانانو د مهارتونو نړیواله ورځ",
            titleAr = "اليوم العالمي لمهارات الشباب",
            titleEn = "World Youth Skills Day",
            calendarType = CalendarType.GREGORIAN, month = 7, day = 15,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),

        // اوت (August)
        CalendarEvent(
            titleFa = "روز جهانی جوانان",
            titlePs = "د ځوانانو نړیواله ورځ",
            titleAr = "اليوم الدولي للشباب",
            titleEn = "International Youth Day",
            calendarType = CalendarType.GREGORIAN, month = 8, day = 12,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی انسان‌دوستی و امدادرسانی",
            titlePs = "د بشردوستانه مرستو نړیواله ورځ",
            titleAr = "اليوم العالمي للعمل الإنساني",
            titleEn = "World Humanitarian Day",
            calendarType = CalendarType.GREGORIAN, month = 8, day = 19,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),

        // سپتامبر (September)
        CalendarEvent(
            titleFa = "روز جهانی سوادآموزی (یونسکو)",
            titlePs = "د سواد زده کړې نړیواله ورځ",
            titleAr = "اليوم الدولي لمحو الأمية",
            titleEn = "International Literacy Day",
            calendarType = CalendarType.GREGORIAN, month = 9, day = 8,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی صلح",
            titlePs = "د سولې نړیواله ورځ",
            titleAr = "اليوم العالمي للسلام",
            titleEn = "International Peace Day",
            calendarType = CalendarType.GREGORIAN, month = 9, day = 21,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی گردشگری",
            titlePs = "د ګرځندوی نړیواله ورځ",
            titleAr = "اليوم العالمي للسياحة",
            titleEn = "World Tourism Day",
            calendarType = CalendarType.GREGORIAN, month = 9, day = 27,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),

        // اکتبر (October)
        CalendarEvent(
            titleFa = "روز جهانی سالمندان",
            titlePs = "د زړو کسانو نړیواله ورځ",
            titleAr = "اليوم الدولي للمسنين",
            titleEn = "International Day of Older Persons",
            calendarType = CalendarType.GREGORIAN, month = 10, day = 1,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی معلم",
            titlePs = "د ښوونکي نړیواله ورځ",
            titleAr = "يوم المعلم العالمي",
            titleEn = "World Teachers' Day",
            calendarType = CalendarType.GREGORIAN, month = 10, day = 5,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی سلامت روان",
            titlePs = "د رواني روغتیا نړیواله ورځ",
            titleAr = "اليوم العالمي للصحة النفسية",
            titleEn = "World Mental Health Day",
            calendarType = CalendarType.GREGORIAN, month = 10, day = 10,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی غذا",
            titlePs = "د خوړو نړیواله ورځ",
            titleAr = "يوم الأغذية العالمي",
            titleEn = "World Food Day",
            calendarType = CalendarType.GREGORIAN, month = 10, day = 16,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز بین‌المللی ریشه‌کنی فقر",
            titlePs = "د فقر د له منځه وړلو نړیواله ورځ",
            titleAr = "اليوم الدولي للقضاء على الفقر",
            titleEn = "International Day for the Eradication of Poverty",
            calendarType = CalendarType.GREGORIAN, month = 10, day = 17,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز سازمان ملل متحد",
            titlePs = "د ملګرو ملتونو ورځ",
            titleAr = "يوم الأمم المتحدة",
            titleEn = "United Nations Day",
            calendarType = CalendarType.GREGORIAN, month = 10, day = 24,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),

        // نوامبر (November)
        CalendarEvent(
            titleFa = "روز جهانی علم در خدمت صلح و توسعه",
            titlePs = "د سولې او پرمختګ لپاره د ساینس نړیواله ورځ",
            titleAr = "اليوم العالمي للعلوم لصالح السلام والتنمية",
            titleEn = "World Science Day for Peace and Development",
            calendarType = CalendarType.GREGORIAN, month = 11, day = 10,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی دیابت (قند خون)",
            titlePs = "د شکرې پر وړاندې د مبارزې نړیواله ورځ",
            titleAr = "اليوم العالمي للسكري",
            titleEn = "World Diabetes Day",
            calendarType = CalendarType.GREGORIAN, month = 11, day = 14,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی کودک",
            titlePs = "د ماشومانو نړیواله ورځ",
            titleAr = "اليوم العالمي للطفل",
            titleEn = "World Children's Day",
            calendarType = CalendarType.GREGORIAN, month = 11, day = 20,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی رفع خشونت علیه زنان",
            titlePs = "د ښځو پر وړاندې د تاوتریخوالي د مخنیوي نړیواله ورځ",
            titleAr = "اليوم الدولي للقضاء على العنف ضد المرأة",
            titleEn = "International Day for the Elimination of Violence against Women",
            calendarType = CalendarType.GREGORIAN, month = 11, day = 25,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),

        // دسامبر (December)
        CalendarEvent(
            titleFa = "روز جهانی مبارزه با ایدز",
            titlePs = "د ایډز پر وړاندې د مبارزې نړیواله ورځ",
            titleAr = "اليوم العالمي للإيدز",
            titleEn = "World AIDS Day",
            calendarType = CalendarType.GREGORIAN, month = 12, day = 1,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز بین‌المللی افراد دارای معلولیت",
            titlePs = "د معلولینو نړیواله ورځ",
            titleAr = "اليوم الدولي للأشخاص ذوي الإعاقة",
            titleEn = "International Day of Persons with Disabilities",
            calendarType = CalendarType.GREGORIAN, month = 12, day = 3,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز جهانی حقوق بشر",
            titlePs = "د بشري حقونو نړیواله ورځ",
            titleAr = "اليوم العالمي لحقوق الإنسان",
            titleEn = "Human Rights Day",
            calendarType = CalendarType.GREGORIAN, month = 12, day = 10,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "روز بین‌المللی مهاجران و روز جهانی زبان عربی",
            titlePs = "د کډوالو او عربي ژبې نړیواله ورځ",
            titleAr = "اليوم الدولي للمهاجرين واليوم العالمي للغة العربية",
            titleEn = "International Migrants Day & Arabic Language Day",
            calendarType = CalendarType.GREGORIAN, month = 12, day = 18,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        ),
        CalendarEvent(
            titleFa = "عید میلاد مسیح (کریسمس)",
            titlePs = "د کرسمس اختر",
            titleAr = "عيد الميلاد المجيد (الكريسماس)",
            titleEn = "Christmas Day",
            calendarType = CalendarType.GREGORIAN, month = 12, day = 25,
            isHoliday = false, isHolidayInAfghanistan = false, isHolidayInIran = false,
            scope = EventScope.INTERNATIONAL
        )
    )
}
