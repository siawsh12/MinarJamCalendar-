(function () {
  var STORAGE_KEY = "minar_second_app_v1";
  var CLICKS_KEY = "minar_second_app_clicks";
  var ADMIN_PASS = "admin12345";

  // Permanent default config — update these fields in GitHub to publish for ALL visitors permanently
  var DEFAULT_APP = {
    enabled: true,
    name: "افغان صدا",
    version: "1.0",
    sizeText: "9.7 MB",
    description: "",
    downloadUrl: "./web-assets/AfghanSada.apk",
    iconData: "./web-assets/afghan-sada-icon.png",
    apkFileName: "AfghanSada.apk"
  };

  var DEFAULT_APP_I18N = {
    fa: {
      name: "افغان صدا",
      desc: "اپلیکیشن اندروید «افغان صدا» برای برقراری ارتباط صوتی و پیام‌رسانی ساده و سریع — طراحی‌شده توسط سازنده تقویم منار جام.",
      cta: "دانلود افغان صدا (APK)",
      foot: "فرمت: APK رسمی • حجم: حدود ۱۰ مگابایت"
    },
    ps: {
      name: "افغان صدا",
      desc: "د «افغان صدا» اندروید اپلیکیشن د اسانه او چټکې غږیزې اړیکې او پیغام رسولو لپاره — د منار جام جنتري د جوړوونکي له خوا.",
      cta: "د افغان صدا ډاونلوډ (APK)",
      foot: "رسمي APK • اندازه: نږدې ۱۰ MB"
    },
    ar: {
      name: "افغان صدا",
      desc: "تطبيق «افغان صدا» لأندرويد للتواصل الصوتي والمراسلة السريعة والبسيطة — من تطوير مطور تقويم منار جام.",
      cta: "تحميل افغان صدا (APK)",
      foot: "صيغة APK رسمية • الحجم: ~10 MB"
    },
    ur: {
      name: "افغان صدا",
      desc: "آسان اور تیز آڈیو رابطے اور پیغام رسانی کے لیے اینڈرائیڈ ایپ «افغان صدا» — منار جام کیلنڈر کے ڈیولپر کی پیشکش۔",
      cta: "افغان صدا ڈاؤن لوڈ (APK)",
      foot: "آفیشل APK • سائز: تقریباً 10 MB"
    },
    en: {
      name: "Afghan Sada",
      desc: "Official Afghan Sada Android app for simple, fast voice communication and messaging — built by the developer of Minar Jam Calendar.",
      cta: "Download Afghan Sada (APK)",
      foot: "Official APK • Size: ~10 MB"
    },
    tr: {
      name: "Afghan Sada",
      desc: "Kolay ve hızlı sesli iletişim için resmi Android uygulaması Afghan Sada — Minar Jam Takvimi geliştiricisinden.",
      cta: "Afghan Sada İndir (APK)",
      foot: "Resmi APK • Boyut: ~10 MB"
    },
    hi: {
      name: "अफ़ग़ान सदा (افغان صدا)",
      desc: "आसान और तेज़ वॉइस कम्युनिकेशन और मैसेजिंग के लिए आधिकारिक Android ऐप — मीनार जाम कैलेंडर के डेवलपर द्वारा निर्मित।",
      cta: "अफ़ग़ान सदा डाउनलोड (APK)",
      foot: "आधिकारिक APK • आकार: ~10 MB"
    }
  };

  var UI_TEXT = {
    fa: {
      sectionTitle: "📲 اپلیکیشن‌های ما (هر دو برنامه در یک لینک)",
      manageBtn: "⚙️ افزودن / مدیریت اپلیکیشن دوم",
      app1Badge: "اپلیکیشن اصلی • رسمی",
      app1Title: "تقویم منار جام",
      app1Sub: "نسخه ۱.۴ • اندروید ۷.۰ به بالا",
      app1Desc: "تقویم هجری شمسی (افغانی و ایرانی)، قمری و میلادی همراه با اوقات شرعی دقیق، قبله‌نمای واقعی و مناسبت‌های رسمی.",
      app1Cta: "دانلود تقویم منار جام (APK)",
      app1Myket: "دریافت از مایکت (Myket) ↗",
      app1Foot: "فرمت: APK رسمی • حدود ۳.۷ مگابایت",
      app2BadgeActive: "اپلیکیشن دوم • جدید",
      app2BadgeSoon: "جایگاه اپلیکیشن دوم • به زودی",
      app2EmptyTitle: "اپلیکیشن دوم در راه است",
      app2EmptySub: "آماده برای افزودن نام، آیکن، توضیحات و فایل APK",
      app2EmptyDesc: "وقتی لینک سایت منار جام را برای مردم می‌فرستید، هر دو اپلیکیشن در همین بخش کنار هم نمایش داده می‌شوند. از دکمه مدیریت بالا می‌توانید مشخصات اپلیکیشن دوم را وارد کنید.",
      app2AddBtn: "➕ افزودن اپلیکیشن دوم",
      app2DownloadBtn: "دانلود مستقیم (APK)",
      app2NoUrlBtn: "لینک دانلود هنوز ثبت نشده",
      app2Clicks: "دانلودها / کلیک‌ها: "
    },
    ps: {
      sectionTitle: "📲 زموږ اپلیکیشنونه (دواړه په یوه لینک کې)",
      manageBtn: "⚙️ دویم اپلیکیشن مدیریت",
      app1Badge: "اصلي اپلیکیشن • رسمي",
      app1Title: "د منار جام جنتري",
      app1Sub: "نسخه ۱.۴ • اندروید ۷.۰+",
      app1Desc: "هجري شمسي، قمري او میلادي جنتري د دقیقو لمونځ وختونو او ریښتینې قبله‌نما سره.",
      app1Cta: "د منار جام جنتري ډاونلوډ",
      app1Myket: "له مایکت څخه ترلاسه کړئ (Myket) ↗",
      app1Foot: "رسمي APK • نږدې ۳.۷ MB",
      app2BadgeActive: "دویم اپلیکیشن • نوی",
      app2BadgeSoon: "د دویم اپلیکیشن ځای • ژر",
      app2EmptyTitle: "دویم اپلیکیشن په لاره دی",
      app2EmptySub: "د نوم، آیکون، تشریح او APK لپاره چمتو",
      app2EmptyDesc: "کله چې د منار جام لینک خلکو ته لیږئ، دواړه اپلیکیشنونه به دلته یوځای ښکاري.",
      app2AddBtn: "➕ دویم اپلیکیشن اضافه کړئ",
      app2DownloadBtn: "مستقیم ډاونلوډ (APK)",
      app2NoUrlBtn: "د ډاونلوډ لینک نه دی ثبت شوی",
      app2Clicks: "کلیکونه: "
    },
    ar: {
      sectionTitle: "📲 تطبيقاتنا (التطبيقان في رابط واحد)",
      manageBtn: "⚙️ إضافة / إدارة التطبيق الثاني",
      app1Badge: "التطبيق الرئيسي • رسمي",
      app1Title: "تقويم منار جام",
      app1Sub: "الإصدار 1.4 • أندرويد 7.0+",
      app1Desc: "التقويم الشمسي والقمري والميلادي مع مواقيت الصلاة الدقيقة وبوصلة القبلة الحقيقية.",
      app1Cta: "تحميل تقويم منار جام (APK)",
      app1Myket: "تحميل من مايكت (Myket) ↗",
      app1Foot: "صيغة APK رسمية • ~3.7 MB",
      app2BadgeActive: "التطبيق الثاني • جديد",
      app2BadgeSoon: "مكان التطبيق الثاني • قريباً",
      app2EmptyTitle: "التطبيق الثاني قريباً",
      app2EmptySub: "جاهز لإضافة الاسم والأيقونة والوصف وملف APK",
      app2EmptyDesc: "عند مشاركة رابط موقع منار جام مع الناس، سيظهر كلا التطبيقين معاً هنا.",
      app2AddBtn: "➕ إضافة التطبيق الثاني",
      app2DownloadBtn: "تحميل مباشر (APK)",
      app2NoUrlBtn: "لم يُضف رابط التحميل بعد",
      app2Clicks: "النقرات: "
    },
    ur: {
      sectionTitle: "📲 ہماری ایپس (دونوں ایک ہی لنک پر)",
      manageBtn: "⚙️ دوسری ایپ شامل / منیج کریں",
      app1Badge: "مرکزی ایپ • آفیشل",
      app1Title: "منار جام کیلنڈر",
      app1Sub: "ورژن 1.4 • اینڈرائیڈ 7.0+",
      app1Desc: "ہجری شمسی، قمری اور عیسوی کیلنڈر، درست نماز کے اوقات اور قبلہ نما کے ساتھ۔",
      app1Cta: "منار جام کیلنڈر ڈاؤن لوڈ",
      app1Myket: "مائکٹ سے حاصل کریں (Myket) ↗",
      app1Foot: "آفیشل APK • تقریباً 3.7 MB",
      app2BadgeActive: "دوسری ایپ • نئی",
      app2BadgeSoon: "دوسری ایپ کی جگہ • جلد",
      app2EmptyTitle: "دوسری ایپ جلد آرہی ہے",
      app2EmptySub: "نام، آئیکن، تفصیل اور APK کے لیے تیار",
      app2EmptyDesc: "جب آپ منار جام ویب سائٹ کا لنک لوگوں کو بھیجیں گے تو دونوں ایپس ایک ساتھ یہاں نظر آئیں گی۔",
      app2AddBtn: "➕ دوسری ایپ شامل کریں",
      app2DownloadBtn: "براہِ راست ڈاؤن لوڈ (APK)",
      app2NoUrlBtn: "ڈاؤن لوڈ لنک ابھی شامل نہیں",
      app2Clicks: "کلکس: "
    },
    en: {
      sectionTitle: "📲 Our Apps (Both in One Link)",
      manageBtn: "⚙️ Add / Manage Second App",
      app1Badge: "Main App • Official",
      app1Title: "Minar Jam Calendar",
      app1Sub: "Version 1.4 • Android 7.0+",
      app1Desc: "Solar Hijri, Islamic Lunar, and Gregorian calendar with accurate prayer times and real Qibla compass.",
      app1Cta: "Download Minar Jam (APK)",
      app1Myket: "Get on Myket ↗",
      app1Foot: "Official APK • ~3.7 MB",
      app2BadgeActive: "Second App • New",
      app2BadgeSoon: "Second App Slot • Coming Soon",
      app2EmptyTitle: "Second App Coming Soon",
      app2EmptySub: "Ready for name, icon, description & APK",
      app2EmptyDesc: "When you share the Minar Jam website link, visitors will see both of your apps right here side by side.",
      app2AddBtn: "➕ Add Second App",
      app2DownloadBtn: "Direct Download (APK)",
      app2NoUrlBtn: "Download link not set yet",
      app2Clicks: "Downloads / clicks: "
    },
    tr: {
      sectionTitle: "📲 Uygulamalarımız (İkisi Tek Linkte)",
      manageBtn: "⚙️ İkinci Uygulamayı Yönet",
      app1Badge: "Ana Uygulama • Resmi",
      app1Title: "Minar Jam Takvimi",
      app1Sub: "Sürüm 1.4 • Android 7.0+",
      app1Desc: "Hicri Şemsi, Kameri ve Miladi takvim, namaz vakitleri ve gerçek kıble pusulası.",
      app1Cta: "Minar Jam İndir (APK)",
      app1Myket: "Myket'ten İndir ↗",
      app1Foot: "Resmi APK • ~3.7 MB",
      app2BadgeActive: "İkinci Uygulama • Yeni",
      app2BadgeSoon: "İkinci Uygulama • Yakında",
      app2EmptyTitle: "İkinci Uygulama Yakında",
      app2EmptySub: "Ad, simge, açıklama ve APK için hazır",
      app2EmptyDesc: "Minar Jam site bağlantısını paylaştığınızda iki uygulamanız da burada yan yana görünür.",
      app2AddBtn: "➕ İkinci Uygulamayı Ekle",
      app2DownloadBtn: "Doğrudan İndir (APK)",
      app2NoUrlBtn: "İndirme bağlantısı eklenmedi",
      app2Clicks: "Tıklamalar: "
    },
    hi: {
      sectionTitle: "📲 हमारे ऐप्स (दोनों एक ही लिंक में)",
      manageBtn: "⚙️ दूसरा ऐप जोड़ें / प्रबंधित करें",
      app1Badge: "मुख्य ऐप • आधिकारिक",
      app1Title: "मीनार जाम कैलेंडर",
      app1Sub: "संस्करण 1.4 • एंड्रॉइड 7.0+",
      app1Desc: "हिजरी शम्सी, क़मरी और ग्रेगोरियन कैलेंडर, सटीक नमाज़ समय और क़िबला कंपास के साथ।",
      app1Cta: "मीनार जाम डाउनलोड (APK)",
      app1Myket: "Myket से डाउनलोड करें ↗",
      app1Foot: "आधिकारिक APK • ~3.7 MB",
      app2BadgeActive: "दूसरा ऐप • नया",
      app2BadgeSoon: "दूसरा ऐप • जल्द आ रहा है",
      app2EmptyTitle: "दूसरा ऐप जल्द आ रहा है",
      app2EmptySub: "नाम, आइकन, विवरण और APK के लिए तैयार",
      app2EmptyDesc: "जब आप मीनार जाम वेबसाइट का लिंक लोगों को भेजेंगे तो दोनों ऐप यहाँ साथ दिखेंगे।",
      app2AddBtn: "➕ दूसरा ऐप जोड़ें",
      app2DownloadBtn: "सीधा डाउनलोड (APK)",
      app2NoUrlBtn: "डाउनलोड लिंक अभी सेट नहीं है",
      app2Clicks: "क्लिक: "
    }
  };

  function getLang() {
    var l = "fa";
    try {
      var stored = localStorage.getItem("minar_site_lang");
      if (stored && UI_TEXT[stored]) l = stored;
    } catch (e) {}
    return l;
  }

  function escapeHtml(s) {
    return String(s || "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function safeUrl(u) {
    var t = String(u || "").trim();
    if (!t) return "";
    if (/^(https?:\/\/|\.\/|\.\.\/)/i.test(t)) return t;
    return "";
  }

  function safeImg(u) {
    var t = String(u || "").trim();
    if (/^(https?:\/\/|\.\/|\.\.\/)/i.test(t) || /^data:image\/(png|jpeg|jpg|webp|gif);base64,/i.test(t)) {
      return t;
    }
    return "";
  }

  function loadAppConfig() {
    try {
      var raw = localStorage.getItem(STORAGE_KEY);
      if (raw) {
        var parsed = JSON.parse(raw);
        if (parsed && typeof parsed === "object") {
          return Object.assign({}, DEFAULT_APP, parsed);
        }
      }
    } catch (e) {}
    return Object.assign({}, DEFAULT_APP);
  }

  function saveAppConfig(cfg) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(cfg));
  }

  function getClicks() {
    return parseInt(localStorage.getItem(CLICKS_KEY) || "0", 10) || 0;
  }

  function recordClick() {
    var next = getClicks() + 1;
    localStorage.setItem(CLICKS_KEY, String(next));
    var el = document.getElementById("secondAppClicksStat");
    if (el) el.textContent = (UI_TEXT[getLang()] || UI_TEXT.fa).app2Clicks + next;
  }

  function compressIcon(file, callback) {
    var reader = new FileReader();
    reader.onload = function (ev) {
      var img = new Image();
      img.onload = function () {
        var max = 192;
        var canvas = document.createElement("canvas");
        canvas.width = max;
        canvas.height = max;
        var ctx = canvas.getContext("2d");
        var size = Math.min(img.width, img.height);
        var sx = (img.width - size) / 2;
        var sy = (img.height - size) / 2;
        ctx.drawImage(img, sx, sy, size, size, 0, 0, max, max);
        callback(canvas.toDataURL("image/png"));
      };
      img.onerror = function () { callback(ev.target.result); };
      img.src = ev.target.result;
    };
    reader.readAsDataURL(file);
  }

  function renderAppsHub() {
    var section = document.getElementById("myAppsSection");
    if (!section) return;
    var lang = getLang();
    var t = UI_TEXT[lang] || UI_TEXT.fa;
    var loc2 = DEFAULT_APP_I18N[lang] || DEFAULT_APP_I18N.fa;
    var cfg = loadAppConfig();
    var isDefaultApp2 = (cfg.name === DEFAULT_APP.name && !cfg.description);
    var displayName = isDefaultApp2 ? loc2.name : cfg.name;
    var displayDesc = (cfg.description && cfg.description.trim()) ? cfg.description : loc2.desc;
    var displayCta = isDefaultApp2 ? loc2.cta : t.app2DownloadBtn;
    var hasCustom = Boolean(displayName && displayName.trim());
    var clicks = getClicks();
    var cleanUrl = safeUrl(cfg.downloadUrl);
    var cleanIcon = safeImg(cfg.iconData);

    var secondCardHtml = "";
    if (!hasCustom) {
      secondCardHtml =
        '<article class="app-showcase-card app-card-empty">' +
          '<div class="app-card-top">' +
            '<div class="app-card-icon-wrap">' +
              '<div class="app-card-icon-placeholder">➕</div>' +
            '</div>' +
            '<div class="app-card-meta">' +
              '<span class="app-card-badge badge-soon">' + escapeHtml(t.app2BadgeSoon) + '</span>' +
              '<h3 class="app-card-title">' + escapeHtml(t.app2EmptyTitle) + '</h3>' +
              '<p class="app-card-sub">' + escapeHtml(t.app2EmptySub) + '</p>' +
            '</div>' +
          '</div>' +
          '<p class="app-card-desc">' + escapeHtml(t.app2EmptyDesc) + '</p>' +
          '<div class="app-card-actions">' +
            '<button type="button" id="secondAppAddInlineBtn" class="app-card-dl-btn is-secondary">' + escapeHtml(t.app2AddBtn) + '</button>' +
          '</div>' +
        '</article>';
    } else if (cfg.enabled) {
      var subParts = [];
      if (cfg.version) subParts.push("v" + cfg.version);
      if (cfg.sizeText) subParts.push(cfg.sizeText);
      var subText = subParts.join(" • ") || "Android APK";

      var iconHtml = cleanIcon
        ? '<img src="' + escapeHtml(cleanIcon) + '" alt="' + escapeHtml(displayName) + '" />'
        : '<div class="app-card-icon-placeholder">📱</div>';

      var btnIconHtml = cleanIcon
        ? '<img src="' + escapeHtml(cleanIcon) + '" alt="" aria-hidden="true" />'
        : '<span>⬇</span>';

      var actionHtml = cleanUrl
        ? '<a id="secondAppDownloadBtn" class="app-card-dl-btn" href="' + escapeHtml(cleanUrl) + '"' +
            (/^(\.\/|\.\.\/)/.test(cleanUrl) ? ' download="' + escapeHtml(cfg.apkFileName || "app.apk") + '"' : ' target="_blank" rel="noopener noreferrer"') +
            '>' + btnIconHtml + '<span>' + escapeHtml(displayCta) + '</span></a>'
        : '<button type="button" class="app-card-dl-btn is-secondary" disabled style="opacity:0.7;cursor:default;">' + escapeHtml(t.app2NoUrlBtn) + '</button>';

      secondCardHtml =
        '<article class="app-showcase-card">' +
          '<div class="app-card-top">' +
            '<div class="app-card-icon-wrap">' + iconHtml + '</div>' +
            '<div class="app-card-meta">' +
              '<span class="app-card-badge">' + escapeHtml(t.app2BadgeActive) + '</span>' +
              '<h3 class="app-card-title">' + escapeHtml(displayName) + '</h3>' +
              '<p class="app-card-sub">' + escapeHtml(subText) + '</p>' +
            '</div>' +
          '</div>' +
          '<p class="app-card-desc">' + escapeHtml(displayDesc) + '</p>' +
          '<div class="app-card-actions">' +
            actionHtml +
            '<div class="app-card-foot">' +
              '<span id="secondAppFootMeta">' + escapeHtml(isDefaultApp2 ? loc2.foot : (t.app2Clicks + clicks)) + '</span>' +
              (cfg.apkFileName ? '<span dir="ltr">' + escapeHtml(cfg.apkFileName) + '</span>' : '') +
            '</div>' +
          '</div>' +
        '</article>';
    }

    var headingEl = document.getElementById("appsHubHeading");
    var manageBtnEl = document.getElementById("openSecondAppAdminBtn");
    var gridEl = document.getElementById("appsHubGrid");
    if (headingEl) headingEl.textContent = t.sectionTitle;
    if (manageBtnEl) manageBtnEl.textContent = t.manageBtn;
    if (!gridEl) return;

    var app1Html =
      '<article class="app-showcase-card">' +
        '<div class="app-card-top">' +
          '<div class="app-card-icon-wrap">' +
            '<img src="./web-assets/app-icon.png" alt="' + escapeHtml(t.app1Title) + '" />' +
          '</div>' +
          '<div class="app-card-meta">' +
            '<span class="app-card-badge">' + escapeHtml(t.app1Badge) + '</span>' +
            '<h3 class="app-card-title">' + escapeHtml(t.app1Title) + '</h3>' +
            '<p class="app-card-sub">' + escapeHtml(t.app1Sub) + '</p>' +
          '</div>' +
        '</div>' +
        '<p class="app-card-desc">' + escapeHtml(t.app1Desc) + '</p>' +
        '<div class="app-card-actions">' +
          '<a class="app-card-dl-btn" href="./MinarJamCalendar.apk" download="MinarJamCalendar.apk">' +
            '<img src="./web-assets/app-icon.png" alt="" aria-hidden="true" />' +
            '<span>' + escapeHtml(t.app1Cta) + '</span>' +
          '</a>' +
          '<a class="app-card-myket-btn" href="https://myket.ir/app/com.aistudio.multicalendar.qkzptm" target="_blank" rel="noopener noreferrer">' +
            '<span>🛍️ ' + escapeHtml(t.app1Myket) + '</span>' +
          '</a>' +
          '<div class="app-card-foot"><span>' + escapeHtml(t.app1Foot) + '</span><span dir="ltr">MinarJamCalendar.apk</span></div>' +
        '</div>' +
      '</article>';

    gridEl.innerHTML = app1Html + secondCardHtml;

    var inlineAdd = document.getElementById("secondAppAddInlineBtn");
    if (inlineAdd) inlineAdd.addEventListener("click", promptAndOpenModal);

    var dlBtn = document.getElementById("secondAppDownloadBtn");
    if (dlBtn) dlBtn.addEventListener("click", recordClick);
  }

  function ensureAdminModal() {
    if (document.getElementById("secondAppAdminOverlay")) return;
    var wrap = document.createElement("div");
    wrap.id = "secondAppAdminOverlay";
    wrap.className = "app-admin-overlay";
    wrap.innerHTML =
      '<div class="app-admin-dialog" role="dialog" aria-modal="true" aria-label="مدیریت اپلیکیشن دوم">' +
        '<div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:10px;">' +
          '<h3 style="margin:0;color:#ffe082;font-size:16.5px;">📲 مدیریت و افزودن اپلیکیشن دوم</h3>' +
          '<button type="button" id="closeSecondAppModal" style="background:none;border:none;color:#b0d4cf;font-size:20px;cursor:pointer;">✕</button>' +
        '</div>' +
        '<div class="app-admin-note">' +
          '⚠️ <strong>نکته مهم درباره آپلود:</strong> این سایت روی Vercel بدون دیتابیس/سرور است. تغییراتی که اینجا وارد می‌کنید فعلاً در <strong>همین مرورگر</strong> ذخیره و نمایش داده می‌شوند. برای اینکه <strong>همه مردم</strong> اپلیکیشن دوم و فایل APK را ببینند و دانلود کنند، یکی از دو کار را انجام دهید:<br />' +
          '۱) فایل <code>APK</code> و آیکن را در مخزن گیت‌هاب سایت بگذارید یا لینک مستقیم (Google Drive / GitHub Releases / مایکت) قرار دهید.<br />' +
          '۲) بعد از پر کردن فرم، روی <strong>«کپی تنظیمات»</strong> بزنید و برای من بفرستید تا به‌صورت دائمی روی سایت قرار دهم!' +
        '</div>' +
        '<form id="secondAppForm">' +
          '<label>نام اپلیکیشن دوم:</label>' +
          '<input type="text" id="saName" placeholder="مثلاً: دعاها و اذکار منار جام" required />' +
          '<div class="app-admin-row">' +
            '<div><label>نسخه (Version):</label><input type="text" id="saVersion" placeholder="1.0" /></div>' +
            '<div><label>حجم فایل (اختیاری):</label><input type="text" id="saSize" placeholder="مثلاً: 4.2 MB" /></div>' +
          '</div>' +
          '<label>توضیحات اپلیکیشن:</label>' +
          '<textarea id="saDesc" placeholder="معرفی کوتاه امکانات و کاربرد اپلیکیشن دوم..."></textarea>' +
          '<label>انتخاب آیکن اپلیکیشن (از گوشی یا کامپیوتر):</label>' +
          '<div class="app-admin-upload-box">' +
            '<div id="saIconPreview" class="app-admin-icon-preview">📱</div>' +
            '<div style="flex:1;min-width:0;">' +
              '<input type="file" id="saIconFile" accept="image/*" style="width:100%;font-size:12px;color:#b0d4cf;" />' +
              '<button type="button" id="saClearIconBtn" class="btn-mini btn-mini-ghost" style="margin-top:6px;min-height:30px;padding:4px 10px;font-size:11px;">حذف آیکن</button>' +
            '</div>' +
          '</div>' +
          '<label>انتخاب فایل APK (برای خواندن خودکار نام و حجم فایل):</label>' +
          '<div class="app-admin-upload-box" style="display:block;">' +
            '<input type="file" id="saApkFile" accept=".apk,application/vnd.android.package-archive" style="width:100%;font-size:12px;color:#b0d4cf;" />' +
            '<div id="saApkStatus" class="app-admin-apk-status"></div>' +
          '</div>' +
          '<label>لینک دانلود مستقیم APK (یا نام فایل داخل سایت مثل ./SecondApp.apk):</label>' +
          '<input type="text" id="saDownloadUrl" dir="ltr" placeholder="https://... یا ./SecondApp.apk" />' +
          '<label style="display:flex;align-items:center;gap:8px;margin-top:12px;cursor:pointer;color:#f5f9f8;">' +
            '<input type="checkbox" id="saEnabled" checked />' +
            '<span>نمایش اپلیکیشن دوم در صفحه اصلی</span>' +
          '</label>' +
          '<div style="display:flex;flex-wrap:wrap;gap:8px;margin-top:16px;">' +
            '<button type="submit" class="btn-mini" style="flex:1;">💾 ذخیره و پیش‌نمایش</button>' +
            '<button type="button" id="saCopyConfigBtn" class="btn-mini btn-mini-ghost">📋 کپی تنظیمات</button>' +
            '<button type="button" id="saResetBtn" class="btn-mini btn-mini-ghost">بازنشانی</button>' +
          '</div>' +
        '</form>' +
      '</div>';
    document.body.appendChild(wrap);

    var tempIconData = "";
    var tempApkFileName = "";

    function updatePreview(src) {
      var box = document.getElementById("saIconPreview");
      if (!box) return;
      if (src) {
        box.innerHTML = '<img src="' + escapeHtml(src) + '" alt="preview" style="width:100%;height:100%;object-fit:cover;border-radius:12px;display:block;" />';
      } else {
        box.textContent = "📱";
      }
    }

    document.getElementById("closeSecondAppModal").addEventListener("click", function () {
      wrap.style.display = "none";
    });

    wrap.addEventListener("click", function (e) {
      if (e.target === wrap) wrap.style.display = "none";
    });

    document.getElementById("saIconFile").addEventListener("change", function (e) {
      var file = e.target.files && e.target.files[0];
      if (!file) return;
      compressIcon(file, function (dataUrl) {
        tempIconData = dataUrl;
        updatePreview(dataUrl);
      });
    });

    document.getElementById("saClearIconBtn").addEventListener("click", function () {
      tempIconData = "";
      document.getElementById("saIconFile").value = "";
      updatePreview("");
    });

    document.getElementById("saApkFile").addEventListener("change", function (e) {
      var file = e.target.files && e.target.files[0];
      if (!file) return;
      tempApkFileName = file.name;
      var mb = (file.size / (1024 * 1024)).toFixed(1) + " MB";
      document.getElementById("saSize").value = mb;
      var urlInput = document.getElementById("saDownloadUrl");
      if (!urlInput.value.trim()) {
        urlInput.value = "./" + file.name;
      }
      document.getElementById("saApkStatus").textContent =
        "✓ فایل انتخاب شد: " + file.name + " (" + mb + ") — برای دانلود توسط همه، این فایل را داخل پوشه سایت/گیت‌هاب یا یک لینک عمومی بگذارید.";
    });

    document.getElementById("secondAppForm").addEventListener("submit", function (e) {
      e.preventDefault();
      var next = {
        enabled: document.getElementById("saEnabled").checked,
        name: document.getElementById("saName").value.trim(),
        version: document.getElementById("saVersion").value.trim() || "1.0",
        sizeText: document.getElementById("saSize").value.trim(),
        description: document.getElementById("saDesc").value.trim(),
        downloadUrl: safeUrl(document.getElementById("saDownloadUrl").value.trim()),
        iconData: tempIconData,
        apkFileName: tempApkFileName
      };
      saveAppConfig(next);
      renderAppsHub();
      wrap.style.display = "none";
      alert("مشخصات اپلیکیشن دوم ذخیره و نمایش داده شد!");
    });

    document.getElementById("saCopyConfigBtn").addEventListener("click", function () {
      var summary = JSON.stringify({
        name: document.getElementById("saName").value.trim(),
        version: document.getElementById("saVersion").value.trim() || "1.0",
        sizeText: document.getElementById("saSize").value.trim(),
        description: document.getElementById("saDesc").value.trim(),
        downloadUrl: document.getElementById("saDownloadUrl").value.trim(),
        apkFileName: tempApkFileName,
        hasIcon: Boolean(tempIconData)
      }, null, 2);
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(summary).then(function () {
          alert("تنظیمات کپی شد! می‌توانید آن را اینجا بفرستید تا دائمی روی سایت قرار گیرد.");
        });
      } else {
        window.prompt("این متن را کپی کنید:", summary);
      }
    });

    document.getElementById("saResetBtn").addEventListener("click", function () {
      localStorage.removeItem(STORAGE_KEY);
      tempIconData = "";
      tempApkFileName = "";
      renderAppsHub();
      wrap.style.display = "none";
    });

    wrap._populate = function () {
      var cfg = loadAppConfig();
      tempIconData = cfg.iconData || "";
      tempApkFileName = cfg.apkFileName || "";
      document.getElementById("saName").value = cfg.name || "";
      document.getElementById("saVersion").value = cfg.version || "1.0";
      document.getElementById("saSize").value = cfg.sizeText || "";
      document.getElementById("saDesc").value = cfg.description || "";
      document.getElementById("saDownloadUrl").value = cfg.downloadUrl || "";
      document.getElementById("saEnabled").checked = cfg.enabled !== false;
      document.getElementById("saApkStatus").textContent = cfg.apkFileName ? ("فایل ثبت‌شده: " + cfg.apkFileName) : "";
      updatePreview(tempIconData);
    };
  }

  function promptAndOpenModal() {
    var pwd = prompt("لطفاً رمز عبور مدیریت اپلیکیشن را وارد کنید:");
    if (pwd !== ADMIN_PASS) {
      if (pwd !== null) alert("رمز عبور اشتباه است.");
      return;
    }
    ensureAdminModal();
    var overlay = document.getElementById("secondAppAdminOverlay");
    overlay._populate();
    overlay.style.display = "flex";
  }

  function probeSecondApk() {
    var cfg = loadAppConfig();
    if (!cfg.downloadUrl || !/AfghanSada\.apk/i.test(cfg.downloadUrl) || !window.fetch) return;
    var candidates = ["./web-assets/AfghanSada.apk", cfg.downloadUrl, "./AfghanSada.apk", "./assets/AfghanSada.apk", "./website/web-assets/AfghanSada.apk"];
    var seen = {};
    candidates = candidates.filter(function (u) {
      if (!u || seen[u]) return false;
      seen[u] = true;
      return true;
    });

    (function tryNext(i) {
      if (i >= candidates.length) return;
      fetch(candidates[i], { method: "HEAD" })
        .then(function (res) {
          var len = Number(res.headers.get("content-length") || "0");
          var ct = String(res.headers.get("content-type") || "").toLowerCase();
          var isRealApk = res.ok && ct.indexOf("text/html") === -1;
          if (isRealApk) {
            var btn = document.getElementById("secondAppDownloadBtn");
            if (btn) btn.href = candidates[i];
            if (len > 100000) {
              var mb = (len / (1024 * 1024)).toFixed(1) + " MB";
              var subEls = document.querySelectorAll("#appsHubGrid .app-showcase-card:nth-child(2) .app-card-sub");
              if (subEls.length > 0) subEls[0].textContent = "v" + (cfg.version || "1.0") + " • " + mb;
            }
          } else {
            tryNext(i + 1);
          }
        })
        .catch(function () { tryNext(i + 1); });
    })(0);
  }

  function init() {
    var manageBtn = document.getElementById("openSecondAppAdminBtn");
    if (manageBtn) manageBtn.addEventListener("click", promptAndOpenModal);

    // Re-render whenever user switches site language
    document.querySelectorAll(".lang-btn").forEach(function (btn) {
      btn.addEventListener("click", function () {
        setTimeout(renderAppsHub, 0);
      });
    });

    renderAppsHub();
    probeSecondApk();
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", init);
  } else {
    init();
  }
})();
