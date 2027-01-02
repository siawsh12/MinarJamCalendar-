(function () {
  var CLOUD_URL = "https://api.restful-api.dev/objects/ff808181a09d98f701a1111edea708ee";
  var CACHE_KEY = "minar_live_stats_cache_v1";
  var VISITOR_FLAG_KEY = "minar_site_visitor_counted_v1";
  var DL_SESSION_KEY = "minar_apk_dl_counted_sess_v1";
  var MYKET_SESSION_KEY = "minar_myket_counted_sess_v1";
  var SEED_TODAY_VISITS = 1150;
  var MYKET_HOST = "myket.ir";

  var LABELS = {
    fa: {
      badge: "آمار واقعی و زنده",
      visitors: "کاربران سایت",
      visitorsSub: "بازدیدکننده یکتا",
      downloads: "دانلود از سایت",
      downloadsSub: "APK مستقیم و مایکت",
      installs: "نصب‌های ثبت‌شده اپ",
      onlineCheckinsTpl: "آنلاین الان: {o} • فعالیت روزانه: {n}",
      onlineOnlyTpl: "آنلاین الان: {o}",
      checkinsTpl: "فعالیت روزانه ثبت‌شده: {n}",
      installsZeroSub: "شمارش خودکار از اپ جدید",
      syncing: "در حال دریافت..."
    },
    ps: {
      badge: "ریښتیني ژوندۍ شمېرې",
      visitors: "د سایټ کاروونکي",
      visitorsSub: "بېلابېل لیدونکي",
      downloads: "له سایټه ډاونلوډ",
      downloadsSub: "مستقیم APK او مایکت",
      installs: "ثبت شوي نصبونه",
      onlineCheckinsTpl: "اوس آنلاین: {o} • ورځنۍ فعالیت: {n}",
      onlineOnlyTpl: "اوس آنلاین: {o}",
      checkinsTpl: "ورځنۍ فعالیت: {n}",
      installsZeroSub: "له نوي اپه اتومات شمېرنه",
      syncing: "راوړل کېږي..."
    },
    ar: {
      badge: "إحصائيات حقيقية مباشرة",
      visitors: "زوار الموقع",
      visitorsSub: "زائر فريد",
      downloads: "التنزيلات من الموقع",
      downloadsSub: "APK مباشر ومايكت",
      installs: "تثبيتات التطبيق المسجلة",
      onlineCheckinsTpl: "متصل الآن: {o} • نشاط يومي: {n}",
      onlineOnlyTpl: "متصل الآن: {o}",
      checkinsTpl: "نشاط يومي مسجل: {n}",
      installsZeroSub: "يُحتسب تلقائياً من التحديث",
      syncing: "جارٍ التحميل..."
    },
    ur: {
      badge: "اصل لائیو اعداد و شمار",
      visitors: "ویب سائٹ صارفین",
      visitorsSub: "منفرد وزٹرز",
      downloads: "سائٹ سے ڈاؤن لوڈز",
      downloadsSub: "براہِ راست APK اور مائیکٹ",
      installs: "رجسٹرڈ ایپ انسٹالز",
      onlineCheckinsTpl: "اب آن لائن: {o} • روزانہ سرگرمی: {n}",
      onlineOnlyTpl: "اب آن لائن: {o}",
      checkinsTpl: "روزانہ سرگرمی: {n}",
      installsZeroSub: "نئی ایپ سے خودکار گنتی",
      syncing: "لوڈ ہو رہا ہے..."
    },
    en: {
      badge: "Live Real Stats",
      visitors: "Site Visitors",
      visitorsSub: "Unique browsers",
      downloads: "Site Downloads",
      downloadsSub: "Direct APK & Myket",
      installs: "App Installs",
      onlineCheckinsTpl: "Online now: {o} • Daily check-ins: {n}",
      onlineOnlyTpl: "Online now: {o}",
      checkinsTpl: "Daily app check-ins: {n}",
      installsZeroSub: "Auto-tracked in new app",
      syncing: "Loading..."
    },
    tr: {
      badge: "Canlı Gerçek İstatistik",
      visitors: "Site Ziyaretçisi",
      visitorsSub: "Tekil tarayıcı",
      downloads: "Siteden İndirme",
      downloadsSub: "APK ve Myket",
      installs: "Uygulama Kurulumu",
      onlineCheckinsTpl: "Şu an çevrimiçi: {o} • Günlük giriş: {n}",
      onlineOnlyTpl: "Şu an çevrimiçi: {o}",
      checkinsTpl: "Günlük uygulama girişi: {n}",
      installsZeroSub: "Yeni sürümle otomatik",
      syncing: "Yükleniyor..."
    },
    hi: {
      badge: "लाइव वास्तविक आंकड़े",
      visitors: "साइट विज़िटर्स",
      visitorsSub: "अद्वितीय ब्राउज़र",
      downloads: "साइट से डाउनलोड",
      downloadsSub: "डायरेक्ट APK व माईकेट",
      installs: "ऐप इंस्टॉल",
      onlineCheckinsTpl: "अभी ऑनलाइन: {o} • दैनिक गतिविधि: {n}",
      onlineOnlyTpl: "अभी ऑनलाइन: {o}",
      checkinsTpl: "दैनिक ऐप गतिविधि: {n}",
      installsZeroSub: "नए ऐप से ऑटो-ट्रैक",
      syncing: "लोड हो रहा है..."
    }
  };

  function currentLang() {
    var l = (document.body && document.body.getAttribute("lang")) ||
      (document.documentElement && document.documentElement.getAttribute("lang")) || "fa";
    return LABELS[l] ? l : "fa";
  }

  function formatNum(num, lang) {
    var n = Math.max(0, Math.floor(Number(num) || 0));
    var s = n.toLocaleString("en-US");
    if (lang === "fa" || lang === "ps") {
      return s.replace(/\d/g, function (d) { return "۰۱۲۳۴۵۶۷۸۹"[Number(d)]; });
    }
    return s;
  }

  function readCache() {
    try {
      var raw = localStorage.getItem(CACHE_KEY);
      if (raw) return JSON.parse(raw);
    } catch (e) {}
    return null;
  }

  function computeOnlineNow(stats) {
    if (!stats || typeof stats !== "object") return 0;
    if (stats.real_devices && typeof stats.real_devices === "object") {
      var nowSec = Math.floor(Date.now() / 1000);
      var count = 0;
      var keys = Object.keys(stats.real_devices);
      for (var i = 0; i < keys.length; i++) {
        var entry = stats.real_devices[keys[i]];
        var ts = (entry && typeof entry === "object") ? Number(entry.t) : Number(entry);
        if (ts > 0 && (nowSec - ts) <= 600 && (nowSec - ts) >= -300) {
          count++;
        }
      }
      return count;
    }
    return Math.max(0, Math.floor(Number(stats.online_now) || 0));
  }

  function writeCache(stats) {
    try {
      var onlineNow = computeOnlineNow(stats);
      localStorage.setItem(CACHE_KEY, JSON.stringify({
        site_unique_visitors: Number(stats.site_unique_visitors) || 0,
        apk_downloads: Number(stats.apk_downloads) || 0,
        myket_clicks: Number(stats.myket_clicks) || 0,
        app_installs: Number(stats.app_installs) || 0,
        today_visits: Number(stats.today_visits) || 0,
        online_now: onlineNow,
        updated_at: Date.now()
      }));
    } catch (e) {}
  }

  function extractDataObj(root) {
    if (!root || typeof root !== "object") return {};
    if (root.data && typeof root.data === "object") return root.data;
    return root;
  }

  function applyStatsToDom(stats) {
    var lang = currentLang();
    var t = LABELS[lang];

    var badgeEl = document.getElementById("statsLiveBadge");
    if (badgeEl) badgeEl.textContent = t.badge;

    var lblVis = document.getElementById("statLblVisitors");
    var subVis = document.getElementById("statSubVisitors");
    var lblDl = document.getElementById("statLblDownloads");
    var subDl = document.getElementById("statSubDownloads");
    var lblInst = document.getElementById("statLblInstalls");
    var subInst = document.getElementById("statSubInstalls");

    if (lblVis) lblVis.textContent = t.visitors;
    if (subVis) subVis.textContent = t.visitorsSub;
    if (lblDl) lblDl.textContent = t.downloads;
    if (subDl) subDl.textContent = t.downloadsSub;
    if (lblInst) lblInst.textContent = t.installs;

    var valVis = document.getElementById("statSiteVisitors");
    var valDl = document.getElementById("statAppDownloads");
    var valInst = document.getElementById("statAppInstalls");

    if (!stats) {
      if (valVis) valVis.textContent = "…";
      if (valDl) valDl.textContent = "…";
      if (valInst) valInst.textContent = "…";
      if (subInst) subInst.textContent = t.syncing;
      return;
    }

    var totalDownloads = (Number(stats.apk_downloads) || 0) + (Number(stats.myket_clicks) || 0);
    var installs = Number(stats.app_installs) || 0;
    var checkins = Math.max(0, (Number(stats.today_visits) || 0) - SEED_TODAY_VISITS);
    var onlineNow = computeOnlineNow(stats);

    if (valVis) valVis.textContent = formatNum(stats.site_unique_visitors, lang);
    if (valDl) valDl.textContent = formatNum(totalDownloads, lang);
    if (valInst) valInst.textContent = formatNum(installs, lang);
    if (subInst) {
      if (onlineNow > 0 && checkins > 0) {
        subInst.textContent = t.onlineCheckinsTpl
          .replace("{o}", formatNum(onlineNow, lang))
          .replace("{n}", formatNum(checkins, lang));
      } else if (onlineNow > 0) {
        subInst.textContent = t.onlineOnlyTpl.replace("{o}", formatNum(onlineNow, lang));
      } else if (checkins > 0) {
        subInst.textContent = t.checkinsTpl.replace("{n}", formatNum(checkins, lang));
      } else {
        subInst.textContent = t.installsZeroSub;
      }
    }
  }

  function fetchRawCloud() {
    var url = CLOUD_URL + "?_t=" + Date.now();
    return fetch(url, {
      method: "GET",
      headers: { "Accept": "application/json" },
      cache: "no-store"
    }).then(function (res) {
      if (!res.ok) throw new Error("HTTP " + res.status);
      return res.json();
    });
  }

  function putRawCloud(root, dataObj, keepalive) {
    var payload = {
      name: (root && root.name) ? root.name : "MinarJamAnnouncement",
      data: dataObj
    };
    return fetch(CLOUD_URL, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json; charset=UTF-8",
        "Accept": "application/json"
      },
      body: JSON.stringify(payload),
      keepalive: !!keepalive
    }).then(function (res) {
      if (!res.ok) throw new Error("HTTP " + res.status);
      return dataObj;
    });
  }

  function incrementCloudField(fieldName, keepalive) {
    return fetchRawCloud().then(function (root) {
      var dataObj = Object.assign({}, extractDataObj(root));
      var current = Math.max(0, Number(dataObj[fieldName]) || 0);
      dataObj[fieldName] = current + 1;
      dataObj.site_stats_updated_at = Date.now();
      return putRawCloud(root, dataObj, keepalive).then(function (saved) {
        writeCache(saved);
        applyStatsToDom(saved);
        return saved;
      });
    }).catch(function () {
      return null;
    });
  }

  function syncAndCountVisitor() {
    var cached = readCache();
    applyStatsToDom(cached);

    var alreadyCounted = false;
    try { alreadyCounted = localStorage.getItem(VISITOR_FLAG_KEY) === "1"; } catch (e) {}

    fetchRawCloud().then(function (root) {
      var dataObj = Object.assign({}, extractDataObj(root));
      if (!alreadyCounted) {
        var current = Math.max(0, Number(dataObj.site_unique_visitors) || 0);
        dataObj.site_unique_visitors = current + 1;
        dataObj.site_stats_updated_at = Date.now();
        return putRawCloud(root, dataObj, false).then(function (saved) {
          try { localStorage.setItem(VISITOR_FLAG_KEY, "1"); } catch (e) {}
          writeCache(saved);
          applyStatsToDom(saved);
        }).catch(function () {
          writeCache(dataObj);
          applyStatsToDom(dataObj);
        });
      } else {
        writeCache(dataObj);
        applyStatsToDom(dataObj);
      }
    }).catch(function () {
      // Keep cached display silently if offline
    });
  }

  function bindDownloadTracking() {
    document.addEventListener("click", function (ev) {
      var a = ev.target && ev.target.closest ? ev.target.closest("a[href]") : null;
      if (!a) return;
      var href = String(a.getAttribute("href") || "");
      var lower = href.toLowerCase();

      if (lower.includes("minarjamcalendar.apk")) {
        var dlDone = false;
        try { dlDone = sessionStorage.getItem(DL_SESSION_KEY) === "1"; } catch (e) {}
        if (!dlDone) {
          try { sessionStorage.setItem(DL_SESSION_KEY, "1"); } catch (e) {}
          incrementCloudField("apk_downloads", true);
        }
      } else if (lower.includes(MYKET_HOST) && lower.includes("multicalendar.qkzptm")) {
        var mkDone = false;
        try { mkDone = sessionStorage.getItem(MYKET_SESSION_KEY) === "1"; } catch (e) {}
        if (!mkDone) {
          try { sessionStorage.setItem(MYKET_SESSION_KEY, "1"); } catch (e) {}
          incrementCloudField("myket_clicks", true);
        }
      }
    }, true);
  }

  // Re-render localized labels/digits when language changes on index.html
  if (typeof MutationObserver !== "undefined" && document.body) {
    new MutationObserver(function () {
      applyStatsToDom(readCache());
    }).observe(document.body, { attributes: true, attributeFilter: ["lang"] });
  }

  window.MinarStats = {
    refresh: function () { applyStatsToDom(readCache()); }
  };

  bindDownloadTracking();
  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", syncAndCountVisitor);
  } else {
    syncAndCountVisitor();
  }
})();
