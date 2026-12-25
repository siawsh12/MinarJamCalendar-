package com.example.data.service

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.calendar.AppLanguage
import com.example.data.calendar.CalendarConverter
import com.example.data.calendar.CalendarData
import com.example.data.calendar.CalendarType
import com.example.data.calendar.DigitStyle
import com.example.data.calendar.HolidayRegion
import com.example.data.calendar.SolarNamingVariant
import com.example.data.calendar.toLocalizedDigits
import java.time.LocalDate
import java.util.Calendar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object DailyNotificationHelper {

    const val CHANNEL_ID = "daily_drawer_message_channel"
    const val NOTIFICATION_ID = 1001
    const val PREFS_NAME = "minar_jam_admin_prefs"

    const val KEY_DRAWER_ENABLED = "daily_drawer_notification_enabled"
    const val KEY_CUSTOM_ADMIN_MESSAGE = "admin_broadcast_drawer_message"

    val DAILY_MESSAGES = listOf(
        "حضرت محمد (ص): بهترین مردم سودمندترین آنان برای دیگران است.",
        "حضرت محمد (ص): مسلمان کسی است که مردم از زبان و دست او در امان و آسایش باشند.",
        "حضرت محمد (ص): خوش‌رویی و حسن خلق، کینه‌ها را می‌زداید و دوستی و محبت می‌آفریند.",
        "حضرت محمد (ص): هر کس راهی برای علم‌آموزی برود، خداوند راه بهشت را برایش آسان می‌سازد.",
        "حضرت محمد (ص): پاکیزگی نیمی از ایمان است و انسان پاکیزه محبوب درگاه الهی است.",
        "حضرت محمد (ص): صدقه دادن مال را کم نمی‌کند، بلکه برکت و پاداش آن را فزونی می‌بخشد.",
        "حضرت محمد (ص): داناترین مردم کسی است که دانش دیگران را به دانش خود بیفزاید.",
        "حضرت محمد (ص): به یکدیگر محبت کنید و گره از کار برادران دینی خود بگشایید.",
        "حضرت محمد (ص): به یکدیگر هدیه دهید تا بذر محبت در دل‌هایتان ریشه بدواند.",
        "حضرت محمد (ص): مهربانی در هیچ چیزی قرار نگرفت مگر اینکه آن را زینت بخشید.",
        "حضرت محمد (ص): روزیِ با برکت در کسب حلال و رعایت انصاف و امانت‌داری در کارهاست.",
        "حضرت محمد (ص): مومن آیینه‌ی مومن است و با نرمی و دلسوزی راهنمایی می‌کند.",
        "حضرت محمد (ص): سلامت و تندرستی و آسودگی، دو نعمت بزرگ الهی هستند؛ قدردانشان باشیم.",
        "حضرت محمد (ص): تبسم تو در روی برادر مسلمانت، صدقه‌ای ارزشمند به حساب می‌آید.",
        "حضرت محمد (ص): هیچ‌یک از شما ایمان واقعی ندارد مگر اینکه آنچه برای خود می‌پسندد برای برادرش نیز بپسندد.",
        "حضرت محمد (ص): بر شما باد راستگویی، چرا که راستگویی به نیکی و نیکی به بهشت رهنمون می‌شود.",
        "حضرت محمد (ص): قوی‌ترین شما کسی است که هنگام خشم، عنان نفس خود را مهار کند.",
        "حضرت محمد (ص): هر کس به خدا و روز قیامت ایمان دارد، سخن نیکو بگوید یا سکوت اختیار کند.",
        "حضرت محمد (ص): آسان بگیرید و سخت نگیرید، مژده دهید و مردم را ناامید و دل‌زده نسازید.",
        "حضرت محمد (ص): صله رحم و نیکی به خویشاوندان، مایه برکت عمر و فزونی رزق و روزی است.",
        "حضرت محمد (ص): برترین عمل نزد خداوند، نماز اول وقت و نیکی و احترام به والدین است.",
        "حضرت محمد (ص): بهترین خانه خانه‌ای است که در آن به یتیمی با اکرام و مهربانی رسیدگی شود.",
        "حضرت علی (رض): نیکی به پدر و مادر، بزرگ‌ترین واجب الهی و کلید گشایش روزی است.",
        "حضرت علی (رض): فرصت‌ها مانند ابرها می‌گذرند؛ فرصت‌های خیر و خدمت را غنیمت شمارید.",
        "حضرت علی (رض): صبوری در برابر سختی‌ها، کلید پیروزی و آرامش درون است.",
        "حضرت علی (رض): نادانی تاریکی است و دانش و آگاهی، چراغ راه سعادت انسان است.",
        "حضرت علی (رض): خود را به کارهای خیر و گفتار نیک عادت دهید تا محبوب دل‌ها شوید.",
        "حضرت علی (رض): ارزش و بهاء هر انسان، به اندازه همت، راستی و دانش اوست.",
        "قرآن کریم: أَلا بِذِکْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ (همانا با یاد خدا دل‌ها آرام می‌گیرد.)",
        "قرآن کریم: إِنَّ مَعَ الْعُسْرِ یُسْرًا (همانا همراه با هر سختی آسانی و گشایش است.)",
        "خدایا امروزمان را با نور هدایت، آرامش دل، تندرستی و رزق حلال سرشار فرما."
    )

    val DAILY_MESSAGES_PS = listOf(
        "حضرت محمد (ص): تر ټولو غوره خلک هغه دي چې نورو ته تر ټولو زیات ګټور وي.",
        "حضرت محمد (ص): مسلمان هغه دی چې نور خلک یې له ژبې او لاس څخه په امن کې وي.",
        "حضرت محمد (ص): ورین تندی او ښه اخلاق کینې له منځه وړي او مینه رامنځته کوي.",
        "حضرت محمد (ص): څوک چې د علم زده‌کړې په لاره ولاړ شي، خدای ورته د جنت لاره اسانه کوي.",
        "حضرت محمد (ص): پاکوالی د ایمان نیمایي برخه ده او پاک انسان خدای ته ګران دی.",
        "حضرت محمد (ص): صدقه مال نه کموي، بلکې برکت او اجر یې زیاتوي.",
        "حضرت محمد (ص): تر ټولو هوښیار انسان هغه دی چې د نورو له پوهې ګټه واخلي.",
        "حضرت محمد (ص): له یو بل سره مینه وکړئ او د خپلو وروڼو ستونزې هوارې کړئ.",
        "حضرت محمد (ص): یو بل ته ډالۍ ورکړئ، ترڅو مو په زړونو کې مینه زیاته شي.",
        "حضرت محمد (ص): نرمي او مهرباني په هر شي کې چې وي، هغه ښایسته کوي.",
        "حضرت محمد (ص): برکتناکه روزي په حلال کسب، انصاف او امانتدارۍ کې ده.",
        "حضرت محمد (ص): مومن د مومن هنداره ده او په نرمۍ سره ورته لارښوونه کوي.",
        "حضرت محمد (ص): روغتیا او فراغت دوه ستر الهي نعمتونه دي؛ قدر یې وپېژنئ.",
        "حضرت محمد (ص): ستا موسکا د خپل مسلمان ورور پر مخ ارزښتناکه صدقه ده.",
        "حضرت محمد (ص): تر هغه مو ایمان بشپړ نه دی ترڅو چې د خپل ورور لپاره هغه څه ونه غواړئ چې د ځان لپاره یې خوښوئ.",
        "حضرت محمد (ص): تل رښتیا وایئ، ځکه رښتیا نېکۍ ته او نېکي جنت ته لاره هواروي.",
        "حضرت محمد (ص): په تاسو کې تر ټولو پیاوړی هغه دی چې د غوسې پر مهال ځان کنټرول کړي.",
        "حضرت محمد (ص): څوک چې پر خدای او اخرت ایمان لري، ښه خبره دې وکړي او یا دې چوپ پاتې شي.",
        "حضرت محمد (ص): اساني کوئ او سختي مه کوئ، خلکو ته زېری ورکوئ او زړه‌توري یې مه کوئ.",
        "حضرت محمد (ص): صله رحمي او له خپلوانو سره نېکي د عمر برکت او د روزۍ زیاتوالی راولي.",
        "حضرت محمد (ص): د خدای په نزد غوره عمل پر وخت لمونځ او له مور او پلار سره نېکي ده.",
        "حضرت محمد (ص): تر ټولو غوره کور هغه دی چې په کې له یتیم سره په درناوي او مهربانۍ چلند وشي.",
        "حضرت علی (رض): له مور او پلار سره نېکي تر ټولو ستر واجب او د روزۍ د پرانېستلو کیلي ده.",
        "حضرت علی (رض): فرصتونه د ورېځو په څېر تېرېږي؛ د خیر او خدمت فرصتونه غنیمت وګڼئ.",
        "حضرت علی (رض): د سختیو پر وړاندې زغم د بریا او زړه د ارامۍ کیلي ده.",
        "حضرت علی (رض): ناپوهي تیاره ده او علم د انسان د نېکمرغۍ د لارې ډیوه ده.",
        "حضرت علی (رض): ځان په نېکو کارونو او ښو خبرو عادت کړئ، چې د خلکو محبوب شئ.",
        "حضرت علی (رض): د هر انسان ارزښت د هغه د همت، رښتینولۍ او پوهې په اندازه دی.",
        "قرآن کریم: أَلا بِذِکْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ (بېشکه د خدای په یاد زړونه ارامېږي.)",
        "قرآن کریم: إِنَّ مَعَ الْعُسْرِ یُسْرًا (بېشکه له هرې سختۍ سره اساني شته.)",
        "خدایه زموږ نننۍ ورځ د هدایت په رڼا، د زړه په ارامۍ، روغتیا او حلال رزق ښکلې کړه."
    )

    val DAILY_MESSAGES_AR = listOf(
        "النبي محمد ﷺ: خَيْرُ النَّاسِ أَنْفَعُهُمْ لِلنَّاسِ.",
        "النبي محمد ﷺ: الْمُسْلِمُ مَنْ سَلِمَ الْمُسْلِمُونَ مِنْ لِسَانِهِ وَيَدِهِ.",
        "النبي محمد ﷺ: حُسْنُ الْخُلُقِ وَالتَّبَسُّمُ يُذْهِبَانِ الْغِلَّ وَيُورِثَانِ الْمَحَبَّةَ.",
        "النبي محمد ﷺ: مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ.",
        "النبي محمد ﷺ: الطُّهُورُ شَطْرُ الإِيمَانِ وَإِنَّ اللَّهَ طَيِّبٌ يُحِبُّ الطَّيِّبَ.",
        "النبي محمد ﷺ: مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ، بَلْ تَزِيدُهُ بَرَكَةً وَنَمَاءً.",
        "النبي محمد ﷺ: أَعْلَمُ النَّاسِ مَنْ جَمَعَ عِلْمَ النَّاسِ إِلَى عِلْمِهِ.",
        "النبي محمد ﷺ: تَحَابُّوا فِي اللَّهِ وَفَرِّجُوا كُرَبَ إِخْوَانِكُمْ.",
        "النبي محمد ﷺ: تَهَادَوْا تَحَابُّوا، فَإِنَّ الْهَدِيَّةَ تُذْهِبُ وَغَرَ الصَّدْرِ.",
        "النبي محمد ﷺ: مَا كَانَ الرِّفْقُ فِي شَيْءٍ إِلَّا زَانَهُ، وَمَا نُزِعَ مِنْ شَيْءٍ إِلَّا شَانَهُ.",
        "النبي محمد ﷺ: الرِّزْقُ الْمُبَارَكُ فِي الْكَسْبِ الْحَلَالِ وَالصِّدْقِ وَالْأَمَانَةِ.",
        "النبي محمد ﷺ: الْمُؤْمِنُ مِرْآةُ الْمُؤْمِنِ، يَنْصَحُهُ بِرِفْقٍ وَمَوَدَّةٍ.",
        "النبي محمد ﷺ: نِعْمَتَانِ مَغْبُونٌ فِيهِمَا كَثِيرٌ مِنَ النَّاسِ: الصِّحَّةُ وَالْفَرَاغُ.",
        "النبي محمد ﷺ: تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ.",
        "النبي محمد ﷺ: لَا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ.",
        "النبي محمد ﷺ: عَلَيْكُمْ بِالصِّدْقِ، فَإِنَّ الصِّدْقَ يَهْدِي إِلَى الْبِرِّ، وَالْبِرَّ يَهْدِي إِلَى الْجَنَّةِ.",
        "النبي محمد ﷺ: لَيْسَ الشَّدِيدُ بِالصُّرَعَةِ، إِنَّمَا الشَّدِيدُ الَّذِي يَمْلِكُ نَفْسَهُ عِنْدَ الْغَضَبِ.",
        "النبي محمد ﷺ: مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الْآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ.",
        "النبي محمد ﷺ: يَسِّرُوا وَلَا تُعَسِّرُوا، وَبَشِّرُوا وَلَا تُنَفِّرُوا.",
        "النبي محمد ﷺ: مَنْ أَحَبَّ أَنْ يُبْسَطَ لَهُ فِي رِزْقِهِ وَيُنْسَأَ لَهُ فِي أَثَرِهِ فَلْيَصِلْ رَحِمَهُ.",
        "النبي محمد ﷺ: أَحَبُّ الْأَعْمَالِ إِلَى اللَّهِ الصَّلَاةُ عَلَى وَقْتِهَا، ثُمَّ بِرُّ الْوَالِدَيْنِ.",
        "النبي محمد ﷺ: خَيْرُ بَيْتٍ فِي الْمُسْلِمِينَ بَيْتٌ فِيهِ يَتِيمٌ يُحْسَنُ إِلَيْهِ.",
        "علي بن أبي طالب (رض): بِرُّ الْوَالِدَيْنِ أَكْبَرُ الْفَرَائِضِ وَمِفْتَاحُ الرِّزْقِ.",
        "علي بن أبي طالب (رض): الْفُرَصُ تَمُرُّ مَرَّ السَّحَابِ، فَانْتَهِزُوا فُرَصَ الْخَيْرِ.",
        "علي بن أبي طالب (رض): الصَّبْرُ عِنْدَ الشَّدَائِدِ مِفْتَاحُ النَّصْرِ وَطُمَأْنِينَةِ النَّفْسِ.",
        "علي بن أبي طالب (رض): الْجَهْلُ ظُلْمَةٌ وَالْعِلْمُ نُورٌ يَهْدِي الْإِنْسَانَ إِلَى السَّعَادَةِ.",
        "علي بن أبي طالب (رض): عَوِّدْ نَفْسَكَ فِعْلَ الْخَيْرِ وَطِيبَ الْكَلَامِ تَمْلِكْ قُلُوبَ النَّاسِ.",
        "علي بن أبي طالب (رض): قِيمَةُ كُلِّ امْرِئٍ مَا يُحْسِنُهُ مِنْ هِمَّةٍ وَصِدْقٍ وَعِلْمٍ.",
        "القرآن الكريم: أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ.",
        "القرآن الكريم: فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا.",
        "اللَّهُمَّ بَارِكْ لَنَا فِي يَوْمِنَا هَذَا بِالْهُدَى وَالطُّمَأْنِينَةِ وَالْعَافِيَةِ وَالرِّزْقِ الْحَلَالِ."
    )

    val DAILY_MESSAGES_EN = listOf(
        "Prophet Muhammad (PBUH): The best of people are those who are most beneficial to others.",
        "Prophet Muhammad (PBUH): A true believer is one from whose tongue and hands others are safe.",
        "Prophet Muhammad (PBUH): A cheerful face and good character melt away resentment and foster love.",
        "Prophet Muhammad (PBUH): Whoever follows a path in pursuit of knowledge, God makes easy for them a path to Paradise.",
        "Prophet Muhammad (PBUH): Cleanliness is half of faith, and purity is beloved to the Almighty.",
        "Prophet Muhammad (PBUH): Charity never diminishes wealth; rather, it multiplies blessing and reward.",
        "Prophet Muhammad (PBUH): The wisest of people is one who adds the wisdom of others to their own.",
        "Prophet Muhammad (PBUH): Care for one another and help relieve the hardships of your fellow brothers and sisters.",
        "Prophet Muhammad (PBUH): Exchange gifts with one another so that seeds of affection take root in your hearts.",
        "Prophet Muhammad (PBUH): Kindness is never placed in anything except that it adorns and beautifies it.",
        "Prophet Muhammad (PBUH): Blessed sustenance lies in lawful work, fairness, and keeping one's trust.",
        "Prophet Muhammad (PBUH): A believer is a mirror to another believer, guiding with gentleness and care.",
        "Prophet Muhammad (PBUH): Good health and peaceful time are two immense blessings; cherish them gratefully.",
        "Prophet Muhammad (PBUH): Your warm smile to another person is itself a noble act of charity.",
        "Prophet Muhammad (PBUH): None of you truly believes until you wish for others what you wish for yourself.",
        "Prophet Muhammad (PBUH): Hold fast to truthfulness, for truth leads to righteousness and righteousness leads to Paradise.",
        "Prophet Muhammad (PBUH): The truly strong person is the one who controls their self in moments of anger.",
        "Prophet Muhammad (PBUH): Whoever believes in God and the Last Day should speak kindly or remain silent.",
        "Prophet Muhammad (PBUH): Make things easy for people and do not make them hard; bring good tidings, not despair.",
        "Prophet Muhammad (PBUH): Maintaining family ties and kindness to relatives brings blessings to life and sustenance.",
        "Prophet Muhammad (PBUH): Among the noblest deeds are timely prayer and honoring one's parents.",
        "Prophet Muhammad (PBUH): The finest home is one where an orphan is treated with dignity and compassion.",
        "Ali ibn Abi Talib (RA): Kindness to parents is a sacred duty and a key that opens doors of blessing.",
        "Ali ibn Abi Talib (RA): Opportunities pass like clouds; seize every chance to do good and serve.",
        "Ali ibn Abi Talib (RA): Patience through hardship is the key to triumph and inner serenity.",
        "Ali ibn Abi Talib (RA): Ignorance is darkness, while knowledge and awareness are a lantern toward felicity.",
        "Ali ibn Abi Talib (RA): Accustom yourself to good deeds and gracious speech to win the hearts of people.",
        "Ali ibn Abi Talib (RA): A person's true worth is measured by their resolve, integrity, and wisdom.",
        "Holy Quran: Verily, in the remembrance of God do hearts find rest and tranquility. (13:28)",
        "Holy Quran: Verily, with every hardship comes ease and relief. (94:5-6)",
        "May today be filled with light, peace of heart, good health, and blessed sustenance."
    )

    fun getTodayMessage(context: Context, language: AppLanguage? = null): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val customMsg = prefs.getString(KEY_CUSTOM_ADMIN_MESSAGE, null)
        if (!customMsg.isNullOrBlank()) {
            return customMsg.trim()
        }
        val lang = language ?: (AppLanguage.values().find {
            it.code == prefs.getString("app_language", "fa")
        } ?: AppLanguage.PERSIAN)
        val pool = when (lang) {
            AppLanguage.PERSIAN -> DAILY_MESSAGES
            AppLanguage.PASHTO -> DAILY_MESSAGES_PS
            AppLanguage.ARABIC -> DAILY_MESSAGES_AR
            AppLanguage.ENGLISH -> DAILY_MESSAGES_EN
        }
        val today = LocalDate.now()
        val index = kotlin.math.abs(today.dayOfYear + today.year * 31) % pool.size
        return pool[index]
    }

    fun isNotificationDrawerEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_DRAWER_ENABLED, true)
    }

    fun setNotificationDrawerEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_DRAWER_ENABLED, enabled).apply()
        if (enabled) {
            updateDailyDrawerNotification(context)
            scheduleDailyAlarm(context)
        } else {
            cancelDailyDrawerNotification(context)
        }
    }

    fun setCustomAdminMessage(context: Context, message: String?) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (message.isNullOrBlank()) {
            prefs.edit().remove(KEY_CUSTOM_ADMIN_MESSAGE).apply()
        } else {
            prefs.edit().putString(KEY_CUSTOM_ADMIN_MESSAGE, message.trim()).apply()
        }
        if (isNotificationDrawerEnabled(context)) {
            updateDailyDrawerNotification(context)
        }
    }

    fun getCustomAdminMessage(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_CUSTOM_ADMIN_MESSAGE, null)
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "پیام روزانه و تقویم در کشوی اعلانات",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "نمایش تاریخ جاری و پیام حکمت‌آموز روز در کشوی اعلانات (Notification Drawer)"
                setShowBadge(false)
                enableVibration(false)
                setSound(null, null)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private data class DrawerNotificationData(
        val singleDateTitle: String,
        val occasionLine: String,
        val dailyMessage: String,
        val messageLabel: String,
        val appTag: String,
        val previewBody: String
    )

    private fun buildNotificationData(context: Context): DrawerNotificationData {
        val todayDate = LocalDate.now()
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val primaryCalendar = CalendarType.values().find {
            it.name.equals(prefs.getString("primary_calendar", "SOLAR"), ignoreCase = true)
        } ?: CalendarType.SOLAR
        val holidayRegion = HolidayRegion.values().find {
            it.id == prefs.getString("holiday_region", "afghanistan")
        } ?: HolidayRegion.AFGHANISTAN
        val solarVariant = SolarNamingVariant.values().find {
            it.id == prefs.getString("solar_naming_variant", "afghan")
        } ?: SolarNamingVariant.AFGHAN
        val digitStyle = DigitStyle.values().find {
            it.name.equals(prefs.getString("digit_style", "EASTERN"), ignoreCase = true)
        } ?: DigitStyle.EASTERN
        val lang = AppLanguage.values().find {
            it.code == prefs.getString("app_language", "fa")
        } ?: AppLanguage.PERSIAN

        val tripleDate = CalendarConverter.fromGregorian(todayDate, 0)
        val jalali = tripleDate.jalaliDate
        val hijri = tripleDate.hijriDate
        val solarMonthName = CalendarData.getMonthName(CalendarType.SOLAR, jalali.month, lang, solarVariant)
        val hijriMonthName = CalendarData.getMonthName(CalendarType.LUNAR, hijri.month, lang)
        val gregorianMonthName = CalendarData.getMonthName(CalendarType.GREGORIAN, todayDate.monthValue, lang, solarVariant)
        val dayOfWeekName = CalendarData.getWeekdayName(todayDate.dayOfWeek, lang)

        val jDayStr = jalali.day.toLocalizedDigits(digitStyle)
        val jYearStr = jalali.year.toLocalizedDigits(digitStyle)
        val hDayStr = hijri.day.toLocalizedDigits(digitStyle)
        val hYearStr = hijri.year.toLocalizedDigits(digitStyle)
        val gDayStr = todayDate.dayOfMonth.toLocalizedDigits(digitStyle)
        val gYearStr = todayDate.year.toLocalizedDigits(digitStyle)

        val solarSuffix = when (lang) {
            AppLanguage.PERSIAN -> "خورشیدی"
            AppLanguage.PASHTO -> "لمریز"
            AppLanguage.ARABIC -> "شمسي"
            AppLanguage.ENGLISH -> "SH"
        }
        val lunarSuffix = when (lang) {
            AppLanguage.PERSIAN, AppLanguage.PASHTO -> "هـ.ق"
            AppLanguage.ARABIC -> "هـ"
            AppLanguage.ENGLISH -> "AH"
        }
        val gregSuffix = when (lang) {
            AppLanguage.PERSIAN, AppLanguage.PASHTO -> "میلادی"
            AppLanguage.ARABIC -> "م"
            AppLanguage.ENGLISH -> "AD"
        }
        val commaSep = if (lang == AppLanguage.ENGLISH) ", " else "، "

        // Show only ONE clean date in notification (based on primary calendar, no duplicates)
        val singleDateTitle = when (primaryCalendar) {
            CalendarType.SOLAR -> "🗓️ $dayOfWeekName$commaSep$jDayStr $solarMonthName $jYearStr $solarSuffix"
            CalendarType.LUNAR -> "🌙 $dayOfWeekName$commaSep$hDayStr $hijriMonthName $hYearStr $lunarSuffix"
            CalendarType.GREGORIAN -> "🌍 $dayOfWeekName$commaSep$gDayStr $gregorianMonthName $gYearStr $gregSuffix"
        }

        val dailyMessage = getTodayMessage(context, lang)

        val messageLabel = when (lang) {
            AppLanguage.PERSIAN -> "✨ پیام روز"
            AppLanguage.PASHTO -> "✨ د ورځې پیغام"
            AppLanguage.ARABIC -> "✨ رسالة اليوم"
            AppLanguage.ENGLISH -> "✨ Daily Wisdom"
        }

        val appTag = when (lang) {
            AppLanguage.PERSIAN -> "تقویم منار جام"
            AppLanguage.PASHTO -> "د منار جام تقویم"
            AppLanguage.ARABIC -> "تقويم منارة جام"
            AppLanguage.ENGLISH -> "Minar-e-Jam"
        }

        // Find today's occasion if any
        val occasions = CalendarConverter.getOccasionsForDate(tripleDate, holidayRegion)
        val occasionLine = if (occasions.isNotEmpty()) {
            val occ = occasions.first()
            val holidayTag = if (occ.isHolidayFor(holidayRegion)) {
                when (lang) {
                    AppLanguage.PERSIAN -> " (رخصتی عمومی)"
                    AppLanguage.PASHTO -> " (عمومي رخصتي)"
                    AppLanguage.ARABIC -> " (عطلة رسمية)"
                    AppLanguage.ENGLISH -> " (Public Holiday)"
                }
            } else ""
            val occPrefix = when (lang) {
                AppLanguage.PERSIAN -> "🎉 مناسبت امروز:"
                AppLanguage.PASHTO -> "🎉 د نن مناسبت:"
                AppLanguage.ARABIC -> "🎉 مناسبة اليوم:"
                AppLanguage.ENGLISH -> "🎉 Today:"
            }
            "$occPrefix ${occ.getTitle(lang)}$holidayTag"
        } else {
            ""
        }

        val previewBody = buildString {
            if (occasionLine.isNotEmpty()) {
                append(occasionLine)
                append("\n")
            }
            append("$messageLabel:\n«$dailyMessage»")
        }

        return DrawerNotificationData(
            singleDateTitle = singleDateTitle,
            occasionLine = occasionLine,
            dailyMessage = dailyMessage,
            messageLabel = messageLabel,
            appTag = appTag,
            previewBody = previewBody
        )
    }

    fun getNotificationContent(context: Context): Pair<String, String> {
        val data = buildNotificationData(context)
        return Pair(data.singleDateTitle, data.previewBody)
    }

    fun updateDailyDrawerNotification(context: Context) {
        if (!isNotificationDrawerEnabled(context)) {
            cancelDailyDrawerNotification(context)
            return
        }

        createNotificationChannel(context)

        val data = buildNotificationData(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val collapsedViews = RemoteViews(context.packageName, R.layout.notification_drawer_collapsed).apply {
            setTextViewText(R.id.notif_date_text, data.singleDateTitle)
            setTextViewText(R.id.notif_message_text, "${data.messageLabel}: ${data.dailyMessage}")
        }

        val expandedViews = RemoteViews(context.packageName, R.layout.notification_drawer_expanded).apply {
            setTextViewText(R.id.notif_date_text, data.singleDateTitle)
            setTextViewText(R.id.notif_app_tag, data.appTag)
            if (data.occasionLine.isNotEmpty()) {
                setViewVisibility(R.id.notif_occasion_text, View.VISIBLE)
                setTextViewText(R.id.notif_occasion_text, data.occasionLine)
            } else {
                setViewVisibility(R.id.notif_occasion_text, View.GONE)
            }
            setTextViewText(R.id.notif_message_text, "${data.messageLabel}:\n«${data.dailyMessage}»")
        }

        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_calendar)
            .setColor(0xFF0E6E6A.toInt())
            .setContentTitle(data.singleDateTitle)
            .setContentText("${data.messageLabel}: ${data.dailyMessage}")
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(collapsedViews)
            .setCustomBigContentView(expandedViews)
            .setOngoing(true) // Pinned in notification shade (کشوی اعلانات)
            .setAutoCancel(false)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setSubText(data.appTag)

        try {
            val largeIconBitmap = BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher)
            if (largeIconBitmap != null) {
                notificationBuilder.setLargeIcon(largeIconBitmap)
            }
        } catch (_: Exception) {}

        try {
            val manager = NotificationManagerCompat.from(context)
            manager.notify(NOTIFICATION_ID, notificationBuilder.build())
        } catch (_: SecurityException) {
            // Android 13+ permission not yet granted; will show once permission is granted
        }
    }

    fun cancelDailyDrawerNotification(context: Context) {
        try {
            val manager = NotificationManagerCompat.from(context)
            manager.cancel(NOTIFICATION_ID)
        } catch (_: Exception) {}
    }

    private const val BROADCAST_ALERT_NOTIFICATION_ID = 1009
    private const val BROADCAST_CHANNEL_ID = "channel_minar_jam_admin_broadcast"

    private fun createBroadcastNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                BROADCAST_CHANNEL_ID,
                "پیام‌های مهم مدیریت تقویم منار جام",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "نمایش پیام‌های زنده ارسالی توسط مدیریت تقویم منار جام"
                enableVibration(true)
                setShowBadge(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun showNewBroadcastAlertNotification(context: Context, message: String) {
        if (message.isBlank()) return
        createBroadcastNotificationChannel(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1003,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, BROADCAST_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_calendar)
            .setColor(0xFF0E6E6A.toInt())
            .setContentTitle("📢 پیام جدید از مدیریت تقویم منار جام")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText("✨ پیام جدید مدیریت:\n«$message»"))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

        try {
            val manager = NotificationManagerCompat.from(context)
            manager.notify(BROADCAST_ALERT_NOTIFICATION_ID, builder.build())
        } catch (_: SecurityException) {}
    }

    fun scheduleDailyAlarm(context: Context) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, DailyNotificationReceiver::class.java).apply {
                action = DailyNotificationReceiver.ACTION_UPDATE_DAILY_NOTIFICATION
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                1002,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 5) // 5:00 AM daily
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                if (before(Calendar.getInstance())) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            alarmManager.setInexactRepeating(
                AlarmManager.RTC,
                calendar.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        } catch (_: Exception) {}
    }
}

class DailyNotificationReceiver : BroadcastReceiver() {
    companion object {
        const val ACTION_UPDATE_DAILY_NOTIFICATION = "com.example.action.UPDATE_DAILY_NOTIFICATION"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            ACTION_UPDATE_DAILY_NOTIFICATION -> {
                DailyNotificationHelper.updateDailyDrawerNotification(context)
                DailyNotificationHelper.scheduleDailyAlarm(context)
                com.example.widget.CalendarPrayerWidgetUpdater.updateAllWidgets(context)

                // Background check for updated cloud broadcast announcements
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val payload = ServerSyncService.fetchCloudServerData(null)
                        payload?.let { data ->
                            val cloudMsg = data.broadcastMessage?.trim()
                            val currentMsg = DailyNotificationHelper.getCustomAdminMessage(context)?.trim()
                            if (cloudMsg != currentMsg) {
                                DailyNotificationHelper.setCustomAdminMessage(context, cloudMsg)
                                DailyNotificationHelper.updateDailyDrawerNotification(context)
                                if (!cloudMsg.isNullOrBlank()) {
                                    DailyNotificationHelper.showNewBroadcastAlertNotification(context, cloudMsg)
                                }
                            }
                        }
                    } catch (_: Exception) {
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
