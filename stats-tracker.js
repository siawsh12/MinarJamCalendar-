(function () {
  var CLOUD_URL = "https://api.restful-api.dev/objects/ff808181a09d98f701a1111edea708ee";
  var CACHE_KEY = "minar_live_stats_cache_v1";
  var VISITOR_FLAG_KEY = "minar_site_visitor_counted_v1";
  var DL_SESSION_KEY = "minar_apk_dl_counted_sess_v1";
  var MYKET_SESSION_KEY = "minar_myket_counted_sess_v1";
  var SEED_TODAY_VISITS = 1150;
  var MYKET_HOST = "myket.ir";

  // Fast live refresh settings
  var POLL_ACTIVE_MS = 6000;
  var POLL_ERROR_BACKOFF_MS = 20000;
  var FETCH_TIMEOUT_MS = 6000;
  var MIN_EVENT_GAP_MS = 2000;

  var inFlight = false;
  var pollTimer = null;
  var currentPollMs = POLL_ACTIVE_MS;
  var lastSyncStartAt = 0;
  var lastSuccessAt = 0;
  var lastRenderedSnapshot = "";

  var LABELS = {
    fa: {
      badge: "آمار واقعی و زنده",
      updatedTpl: "آمار زنده • {t}",
      refreshTip: "برای تازه‌سازی فوری کلیک کنید",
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
      updatedTpl: "ژوندۍ شمېرې • {t}",
      refreshTip: "د فوري تازه کولو لپاره کلیک وکړئ",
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
      updatedTpl: "إحصائيات مباشرة • {t}",
      refreshTip: "انقر للتحديث الفوري",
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
      updatedTpl: "لائیو اعداد • {t}",
      refreshTip: "فوری ریفریش کے لیے کلک کریں",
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
      updatedTpl: "Live stats • {t}",
      refreshTip: "Tap to refresh now",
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
      updatedTpl: "Canlı veri • {t}",
      refreshTip: "Anında yenilemek için dokunun",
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
      updatedTpl: "लाइव डेटा • {t}",
      refreshTip: "तुरंत रीफ़्रेश करने के लिए टैप करें",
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

  function formatClock(ms, lang) {
    var d = new Date(ms);
    var hh = String(d.getHours()).padStart(2, "0");
    var mm = String(d.getMinutes()).padStart(2, "0");
    var ss = String(d.getSeconds()).padStart(2, "0");
    var str = hh + ":" + mm + ":" + ss;
    if (lang === "fa" || lang === "ps") {
      return str.replace(/\d/g, function (ch) { return "۰۱۲۳۴۵۶۷۸۹"[Number(ch)]; });
    }
    return str;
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

  function flashValueUpdate() {
    var ids = ["statSiteVisitors", "statAppDownloads", "statAppInstalls"];
    for (var i = 0; i < ids.length; i++) {
      var el = document.getElementById(ids[i]);
      if (el && el.animate) {
        try {
          el.animate(
            [{ transform: "scale(1)" }, { transform: "scale(1.12)" }, { transform: "scale(1)" }],
            { duration: 320, easing: "ease-out" }
          );
        } catch (e) {}
      }
    }
  }

  function applyStatsToDom(stats, isFreshNetwork) {
    var lang = currentLang();
    var t = LABELS[lang];

    var badgeEl = document.getElementById("statsLiveBadge");
    if (badgeEl) {
      var ts = lastSuccessAt || (stats && stats.updated_at) || 0;
      badgeEl.textContent = (isFreshNetwork || lastSuccessAt) && ts
        ? t.updatedTpl.replace("{t}", formatClock(ts, lang))
        : t.badge;
      var headEl = badgeEl.parentElement;
      if (headEl && !headEl.getAttribute("title")) {
        headEl.setAttribute("title", t.refreshTip);
      } else if (headEl) {
        headEl.setAttribute("title", t.refreshTip);
      }
    }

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

    var snap = [stats.site_unique_visitors, totalDownloads, installs, checkins, onlineNow].join("|");
    var changed = lastRenderedSnapshot !== "" && lastRenderedSnapshot !== snap;
    lastRenderedSnapshot = snap;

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

    if (changed && isFreshNetwork) {
      flashValueUpdate();
    }
  }

  function fetchWithTimeout(url, options) {
    var ctrl = (typeof AbortController !== "undefined") ? new AbortController() : null;
    var timer = ctrl ? setTimeout(function () { ctrl.abort(); }, FETCH_TIMEOUT_MS) : null;
    var opts = Object.assign({}, options || {});
    if (ctrl) opts.signal = ctrl.signal;
    return fetch(url, opts).finally(function () {
      if (timer) clearTimeout(timer);
    });
  }

  function fetchRawCloud() {
    var url = CLOUD_URL + "?_t=" + Date.now() + "&_r=" + Math.floor(Math.random() * 100000);
    return fetchWithTimeout(url, {
      method: "GET",
      headers: {
        "Accept": "application/json",
        "Cache-Control": "no-cache"
      },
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
    return fetchWithTimeout(CLOUD_URL, {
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
        lastSuccessAt = Date.now();
        writeCache(saved);
        applyStatsToDom(saved, true);
        return saved;
      });
    }).catch(function () {
      return null;
    });
  }

  function scheduleNextPoll(delayMs) {
    if (pollTimer) clearTimeout(pollTimer);
    if (document.hidden) return;
    pollTimer = setTimeout(function () {
      syncAndCountVisitor(false);
    }, delayMs);
  }

  function syncAndCountVisitor(force) {
    if (inFlight) return;
    var now = Date.now();
    if (!force && (now - lastSyncStartAt) < MIN_EVENT_GAP_MS) {
      scheduleNextPoll(currentPollMs);
      return;
    }

    var alreadyCounted = false;
    try { alreadyCounted = localStorage.getItem(VISITOR_FLAG_KEY) === "1"; } catch (e) {}

    inFlight = true;
    lastSyncStartAt = now;

    fetchRawCloud().then(function (root) {
      var dataObj = Object.assign({}, extractDataObj(root));
      if (!alreadyCounted) {
        var current = Math.max(0, Number(dataObj.site_unique_visitors) || 0);
        dataObj.site_unique_visitors = current + 1;
        dataObj.site_stats_updated_at = Date.now();
        return putRawCloud(root, dataObj, false).then(function (saved) {
          try { localStorage.setItem(VISITOR_FLAG_KEY, "1"); } catch (e) {}
          lastSuccessAt = Date.now();
          currentPollMs = POLL_ACTIVE_MS;
          writeCache(saved);
          applyStatsToDom(saved, true);
        }).catch(function () {
          // Display fetched data right away; visitor PUT will retry on next quick poll
          lastSuccessAt = Date.now();
          writeCache(dataObj);
          applyStatsToDom(dataObj, true);
        });
      } else {
        lastSuccessAt = Date.now();
        currentPollMs = POLL_ACTIVE_MS;
        writeCache(dataObj);
        applyStatsToDom(dataObj, true);
      }
    }).catch(function () {
      currentPollMs = POLL_ERROR_BACKOFF_MS;
    }).finally(function () {
      inFlight = false;
      scheduleNextPoll(currentPollMs);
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

  function bindManualRefreshTrigger() {
    var badgeEl = document.getElementById("statsLiveBadge");
    if (!badgeEl || !badgeEl.parentElement) return;
    var head = badgeEl.parentElement;
    head.style.cursor = "pointer";
    head.setAttribute("role", "button");
    head.setAttribute("tabindex", "0");
    head.addEventListener("click", function () {
      syncAndCountVisitor(true);
    });
    head.addEventListener("keydown", function (ev) {
      if (ev.key === "Enter" || ev.key === " ") {
        ev.preventDefault();
        syncAndCountVisitor(true);
      }
    });
  }

  function bindLiveEvents() {
    document.addEventListener("visibilitychange", function () {
      if (!document.hidden) {
        syncAndCountVisitor(false);
      } else if (pollTimer) {
        clearTimeout(pollTimer);
        pollTimer = null;
      }
    });
    window.addEventListener("focus", function () {
      if (!document.hidden) syncAndCountVisitor(false);
    });
    window.addEventListener("pageshow", function () {
      syncAndCountVisitor(true);
    });
    window.addEventListener("online", function () {
      currentPollMs = POLL_ACTIVE_MS;
      syncAndCountVisitor(true);
    });
    window.addEventListener("storage", function (ev) {
      if (ev && ev.key === CACHE_KEY && ev.newValue) {
        try {
          applyStatsToDom(JSON.parse(ev.newValue), false);
        } catch (e) {}
      }
    });
  }

  // Re-render localized labels/digits when language changes on index.html
  if (typeof MutationObserver !== "undefined" && document.body) {
    new MutationObserver(function () {
      applyStatsToDom(readCache(), false);
    }).observe(document.body, { attributes: true, attributeFilter: ["lang"] });
  }

  window.MinarStats = {
    refresh: function () { applyStatsToDom(readCache(), false); },
    forceRefresh: function () { syncAndCountVisitor(true); }
  };

  function start() {
    applyStatsToDom(readCache(), false);
    bindDownloadTracking();
    bindManualRefreshTrigger();
    bindLiveEvents();
    syncAndCountVisitor(true);
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", start);
  } else {
    start();
  }
})();
