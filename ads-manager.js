(function () {
  var STORAGE_KEY = "minar_ads_hub_v1";
  var CLICKS_KEY = "minar_ads_hub_clicks";
  var PENDING_PUSH_KEY = "minar_ads_hub_pending_push";
  var CLOUD_API_URL = "https://api.restful-api.dev/objects/ff808181a09d98f701a1111edea708ee";

  var DEFAULT_CONFIG = {
    localEnabled: true,
    localFormat: "banner", // "banner" | "halfpage" | "clickable"
    localTitle: "تبلیغ کسب‌وکار شما در تقویم منار جام",
    localDesc: "معرفی فروشگاه، محصولات و خدمات شما به صورت بنری، نیم‌صفحه یا کلیکی در سایت و اپلیکیشن.",
    localCta: "سفارش در واتساپ",
    localLink: "https://wa.me/93764168473",
    localImage: "",
    localUpdatedAt: 0,
    intlEnabled: false,
    intlNetwork: "Google AdSense",
    intlCode: ""
  };

  function toFa(n) {
    return String(n).replace(/\d/g, function (d) { return "۰۱۲۳۴۵۶۷۸۹"[Number(d)]; });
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
    if (!t) return "https://wa.me/93764168473";
    if (/^(https?:\/\/|tel:|mailto:)/i.test(t)) return t;
    if (/^[0-9+\s-]{7,}$/.test(t)) {
      return "https://wa.me/" + t.replace(/[^0-9]/g, "");
    }
    return "https://wa.me/93764168473";
  }

  function safeImg(u) {
    var t = String(u || "").trim();
    if (/^https?:\/\//i.test(t) || /^data:image\/(png|jpeg|jpg|webp|gif);base64,/i.test(t)) {
      return t;
    }
    return "";
  }

  function loadConfig() {
    try {
      var raw = localStorage.getItem(STORAGE_KEY);
      if (raw) {
        var parsed = JSON.parse(raw);
        if (parsed && typeof parsed === "object") {
          return Object.assign({}, DEFAULT_CONFIG, parsed);
        }
      }
    } catch (e) {}
    return Object.assign({}, DEFAULT_CONFIG);
  }

  function saveConfig(cfg) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(cfg));
  }

  function extractWhatsappDigits(link) {
    var s = String(link || "").trim();
    var m = s.match(/wa\.me\/([0-9]+)/i);
    if (m) return m[1];
    if (/^[0-9+\s-]{7,}$/.test(s)) return s.replace(/[^0-9]/g, "");
    return "";
  }

  function applyCloudPayloadToConfig(root) {
    var d = (root && root.data && typeof root.data === "object") ? root.data : (root || {});
    var hasLocal =
      Object.prototype.hasOwnProperty.call(d, "local_ad_enabled") ||
      Object.prototype.hasOwnProperty.call(d, "local_ad_title") ||
      Object.prototype.hasOwnProperty.call(d, "local_ad_description") ||
      Object.prototype.hasOwnProperty.call(d, "local_ad_whatsapp") ||
      Object.prototype.hasOwnProperty.call(d, "local_ad_image_url") ||
      Object.prototype.hasOwnProperty.call(d, "local_ad_image_b64") ||
      Object.prototype.hasOwnProperty.call(d, "local_ad_format") ||
      Object.prototype.hasOwnProperty.call(d, "local_ad_cta") ||
      Object.prototype.hasOwnProperty.call(d, "local_ad_link");
    if (!hasLocal) return null;

    var cur = loadConfig();
    var cloudTs = Number(d.local_ad_updated_at) || 0;
    if (cur.localUpdatedAt && cloudTs && cloudTs < cur.localUpdatedAt) {
      return null;
    }

    var next = Object.assign({}, cur);
    if (typeof d.local_ad_enabled === "boolean") next.localEnabled = d.local_ad_enabled;
    if (d.local_ad_format === "banner" || d.local_ad_format === "halfpage" || d.local_ad_format === "clickable") {
      next.localFormat = d.local_ad_format;
    }
    if (typeof d.local_ad_title === "string" && d.local_ad_title.trim()) next.localTitle = d.local_ad_title.trim();
    if (typeof d.local_ad_description === "string") next.localDesc = d.local_ad_description;
    if (typeof d.local_ad_cta === "string" && d.local_ad_cta.trim()) next.localCta = d.local_ad_cta.trim();
    if (typeof d.local_ad_link === "string" && d.local_ad_link.trim()) {
      next.localLink = d.local_ad_link.trim();
    } else if (typeof d.local_ad_whatsapp === "string" && d.local_ad_whatsapp.trim()) {
      next.localLink = safeUrl(d.local_ad_whatsapp.trim());
    }

    if (typeof d.local_ad_image_url === "string" && d.local_ad_image_url.trim()) {
      next.localImage = safeImg(d.local_ad_image_url.trim());
    } else if (typeof d.local_ad_image_b64 === "string" && d.local_ad_image_b64.trim()) {
      var b64 = d.local_ad_image_b64.trim();
      next.localImage = /^data:image\//i.test(b64) ? b64 : ("data:image/jpeg;base64," + b64);
    } else if (
      Object.prototype.hasOwnProperty.call(d, "local_ad_image_url") &&
      Object.prototype.hasOwnProperty.call(d, "local_ad_image_b64")
    ) {
      next.localImage = "";
    }

    if (cloudTs > 0) next.localUpdatedAt = cloudTs;
    try { saveConfig(next); } catch (e) {}
    return next;
  }

  function pushLocalAdToCloud(cfg) {
    if (!window.fetch) {
      return Promise.resolve({ success: false, queued: false, message: "مرورگر از همگام‌سازی آنلاین پشتیبانی نمی‌کند." });
    }
    var nowTs = cfg.localUpdatedAt || Date.now();
    cfg.localUpdatedAt = nowTs;
    try { saveConfig(cfg); } catch (e) {}

    return fetch(CLOUD_API_URL + "?_t=" + Date.now(), { cache: "no-store" })
      .then(function (r) { return r.ok ? r.json() : null; })
      .catch(function () { return null; })
      .then(function (root) {
        var existingData = (root && root.data && typeof root.data === "object") ? Object.assign({}, root.data) : {};
        existingData.local_ad_enabled = !!cfg.localEnabled;
        existingData.local_ad_format = cfg.localFormat || "banner";
        existingData.local_ad_title = cfg.localTitle || DEFAULT_CONFIG.localTitle;
        existingData.local_ad_description = cfg.localDesc || "";
        existingData.local_ad_cta = cfg.localCta || "سفارش در واتساپ";
        existingData.local_ad_link = cfg.localLink || DEFAULT_CONFIG.localLink;
        var wa = extractWhatsappDigits(cfg.localLink);
        if (wa) existingData.local_ad_whatsapp = wa;

        var img = String(cfg.localImage || "").trim();
        if (/^https?:\/\//i.test(img)) {
          existingData.local_ad_image_url = img;
          existingData.local_ad_image_b64 = "";
        } else if (/^data:image\//i.test(img)) {
          existingData.local_ad_image_url = "";
          existingData.local_ad_image_b64 = img.split("base64,")[1] || "";
        } else {
          existingData.local_ad_image_url = "";
          existingData.local_ad_image_b64 = "";
        }

        existingData.local_ad_updated_at = nowTs;
        existingData.timestamp = nowTs;

        var bodyObj = {
          name: (root && root.name) ? root.name : "MinarJamAnnouncement",
          data: existingData
        };

        return fetch(CLOUD_API_URL, {
          method: "PUT",
          headers: { "Content-Type": "application/json; charset=UTF-8", "Accept": "application/json" },
          body: JSON.stringify(bodyObj)
        }).then(function (res) {
          if (res.ok) {
            try { localStorage.removeItem(PENDING_PUSH_KEY); } catch (e) {}
            return { success: true, droppedImage: false, message: "تبلیغ روی سرور ابری منتشر شد و به محض آنلاین شدن کاربران روی سایت و اپلیکیشن نمایش داده می‌شود." };
          }
          // Retry once without inline base64 image if server rejects oversized payload
          if ((res.status === 400 || res.status === 413 || res.status === 500) && existingData.local_ad_image_b64) {
            var slimData = Object.assign({}, existingData, { local_ad_image_b64: "" });
            return fetch(CLOUD_API_URL, {
              method: "PUT",
              headers: { "Content-Type": "application/json; charset=UTF-8", "Accept": "application/json" },
              body: JSON.stringify({ name: bodyObj.name, data: slimData })
            }).then(function (slimRes) {
              if (slimRes.ok) {
                try { localStorage.removeItem(PENDING_PUSH_KEY); } catch (e) {}
                return { success: true, droppedImage: true, message: "متن و لینک تبلیغ برای همه کاربران منتشر شد؛ اما حجم عکس برای سرور زیاد بود (لینک مستقیم عکس بگذارید)." };
              }
              try { localStorage.setItem(PENDING_PUSH_KEY, JSON.stringify(cfg)); } catch (e) {}
              return { success: false, queued: true, message: "در صف ارسال خودکار ذخیره شد؛ به محض اتصال پایدار منتشر می‌شود." };
            });
          }
          try { localStorage.setItem(PENDING_PUSH_KEY, JSON.stringify(cfg)); } catch (e) {}
          return { success: false, queued: true, message: "در صف ارسال خودکار ذخیره شد (کد " + res.status + ")." };
        });
      })
      .catch(function () {
        try { localStorage.setItem(PENDING_PUSH_KEY, JSON.stringify(cfg)); } catch (e) {}
        return { success: false, queued: true, message: "آفلاین هستید؛ تبلیغ ذخیره شد و به محض آنلاین شدن خودکار برای همه کاربران منتشر می‌شود." };
      });
  }

  function flushPendingAndFetchCloud() {
    if (!window.fetch || (navigator && navigator.onLine === false)) return;
    var pendingRaw = null;
    try { pendingRaw = localStorage.getItem(PENDING_PUSH_KEY); } catch (e) {}
    if (pendingRaw) {
      try {
        var pendingCfg = JSON.parse(pendingRaw);
        pushLocalAdToCloud(pendingCfg).then(function (r) {
          if (r && r.success) {
            renderLocalAd(loadConfig());
          }
        });
        return;
      } catch (e) {
        try { localStorage.removeItem(PENDING_PUSH_KEY); } catch (err) {}
      }
    }

    fetch(CLOUD_API_URL + "?_t=" + Date.now(), { cache: "no-store" })
      .then(function (res) { return res.ok ? res.json() : null; })
      .then(function (root) {
        if (!root) return;
        var updated = applyCloudPayloadToConfig(root);
        if (updated) {
          renderLocalAd(updated);
        }
      })
      .catch(function () {});
  }

  function getClicks() {
    return parseInt(localStorage.getItem(CLICKS_KEY) || "0", 10) || 0;
  }

  function recordClick() {
    var next = getClicks() + 1;
    localStorage.setItem(CLICKS_KEY, String(next));
    var statEl = document.getElementById("adsHubClickCount");
    if (statEl) statEl.textContent = "کلیک‌های ثبت‌شده: " + toFa(next);
  }

  function formatLabel(fmt) {
    if (fmt === "halfpage") return "نیم‌صفحه";
    if (fmt === "clickable") return "کلیکی";
    return "بنری";
  }

  function injectScripts(container, html) {
    container.innerHTML = html;
    var scripts = container.querySelectorAll("script");
    scripts.forEach(function (oldScript) {
      var newScript = document.createElement("script");
      for (var i = 0; i < oldScript.attributes.length; i++) {
        var attr = oldScript.attributes[i];
        newScript.setAttribute(attr.name, attr.value);
      }
      newScript.textContent = oldScript.textContent;
      oldScript.parentNode.replaceChild(newScript, oldScript);
    });
  }

  function renderLocalAd(cfg) {
    var container = document.getElementById("localAdShowcase");
    var badge = document.getElementById("localAdFormatBadge");
    if (badge) {
      badge.textContent = cfg.localEnabled ? ("تبلیغ محلی • " + formatLabel(cfg.localFormat)) : "تبلیغ محلی غیرفعال";
    }
    if (!container) return;

    if (!cfg.localEnabled) {
      container.innerHTML = '<div style="text-align:center; font-size:12.5px; color:#b9dad6; padding:10px;">جایگاه تبلیغ محلی آماده است — از بخش مدیریت می‌توانید آن را فعال کنید.</div>';
      return;
    }

    var href = safeUrl(cfg.localLink);
    var img = safeImg(cfg.localImage);
    var title = escapeHtml(cfg.localTitle || DEFAULT_CONFIG.localTitle);
    var desc = escapeHtml(cfg.localDesc || "");
    var cta = escapeHtml(cfg.localCta || "مشاهده / تماس");
    var isExternal = /^https?:/i.test(href);
    var targetAttr = isExternal ? ' target="_blank" rel="noopener noreferrer sponsored"' : "";

    var html = "";
    if (cfg.localFormat === "halfpage") {
      html =
        '<a id="localAdActiveLink" class="local-ad-halfpage" href="' + escapeHtml(href) + '"' + targetAttr + '>' +
          '<div style="display:flex; justify-content:center;"><span class="local-ad-tag">تبلیغ ویژه نیم‌صفحه</span></div>' +
          (img
            ? '<img class="local-ad-halfpage-img" src="' + escapeHtml(img) + '" alt="' + title + '" loading="lazy" />'
            : '<div class="local-ad-halfpage-img" style="display:flex; align-items:center; justify-content:center; font-size:54px;">📢</div>') +
          '<h3 class="local-ad-title">' + title + '</h3>' +
          (desc ? '<p class="local-ad-desc">' + desc + '</p>' : '') +
          '<span class="local-ad-cta">' + cta + ' ↗</span>' +
        '</a>';
    } else if (cfg.localFormat === "clickable") {
      html =
        '<a id="localAdActiveLink" class="local-ad-clickable" href="' + escapeHtml(href) + '"' + targetAttr + '>' +
          '<div style="min-width:0;">' +
            '<span class="local-ad-tag">آگهی کلیکی</span>' +
            '<div class="local-ad-title">' + title + '</div>' +
            (desc ? '<div class="local-ad-desc">' + desc + '</div>' : '') +
          '</div>' +
          '<span class="local-ad-clickable-arrow">👈 ' + cta + '</span>' +
        '</a>';
    } else {
      html =
        '<a id="localAdActiveLink" class="local-ad-banner" href="' + escapeHtml(href) + '"' + targetAttr + '>' +
          (img
            ? '<img class="local-ad-thumb" src="' + escapeHtml(img) + '" alt="' + title + '" loading="lazy" />'
            : '<div class="local-ad-thumb-icon" aria-hidden="true">📣</div>') +
          '<div class="local-ad-body">' +
            '<span class="local-ad-tag">تبلیغ محلی</span>' +
            '<h3 class="local-ad-title">' + title + '</h3>' +
            (desc ? '<p class="local-ad-desc">' + desc + '</p>' : '') +
          '</div>' +
          '<span class="local-ad-cta">' + cta + '</span>' +
        '</a>';
    }

    container.innerHTML = html;
    var linkEl = document.getElementById("localAdActiveLink");
    if (linkEl) {
      linkEl.addEventListener("click", recordClick);
    }
  }

  function renderIntlAd(cfg) {
    var slot = document.getElementById("intlAdSlot");
    var label = document.getElementById("intlAdNetworkLabel");
    if (label) {
      label.textContent = "آژانس بین‌المللی: " + (cfg.intlNetwork || "Google AdSense / Adsterra / Monetag");
    }
    if (!slot) return;

    // Preserve any permanent server-injected code inside the HTML if admin didn't override
    if (cfg.intlEnabled && cfg.intlCode && cfg.intlCode.trim()) {
      injectScripts(slot, cfg.intlCode.trim());
    } else if (!slot.getAttribute("data-permanent-ad")) {
      slot.innerHTML = '<span>جایگاه آماده برای تبلیغات بین‌المللی (Google AdSense، Adsterra، Monetag یا سایر شبکه‌ها).</span>';
    }
  }

  function ensureAdminModal() {
    if (document.getElementById("adsAdminOverlay")) return;
    var overlay = document.createElement("div");
    overlay.id = "adsAdminOverlay";
    overlay.className = "ads-admin-overlay";
    overlay.innerHTML =
      '<div class="ads-admin-dialog" role="dialog" aria-modal="true" aria-label="مدیریت تبلیغات محلی و بین‌المللی">' +
        '<div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:10px;">' +
          '<h3 style="margin:0; color:#ffe082; font-size:16.5px;">📢 مدیریت تبلیغات محلی و بین‌المللی</h3>' +
          '<button id="adsAdminClose" type="button" style="background:none; border:none; color:#b9dad6; font-size:20px; cursor:pointer;">✕</button>' +
        '</div>' +

        '<form id="adsAdminForm">' +
          '<div class="ads-admin-group" style="border-top:none; margin-top:0; padding-top:0;">' +
            '<h4>۱. تنظیمات تبلیغ محلی</h4>' +
            '<label class="ads-admin-check"><input type="checkbox" id="hubLocalEnabled" /> نمایش تبلیغ محلی</label>' +

            '<label for="hubLocalFormat">نوع نمایش تبلیغ:</label>' +
            '<select id="hubLocalFormat">' +
              '<option value="banner">بنری (Banner افقی)</option>' +
              '<option value="halfpage">نیم‌صفحه (Half-Page بزرگ و تصویری)</option>' +
              '<option value="clickable">کلیکی (Clickable با دکمه اقدام سریع)</option>' +
            '</select>' +

            '<label for="hubLocalTitle">عنوان تبلیغ:</label>' +
            '<input type="text" id="hubLocalTitle" placeholder="مثلاً: فروشگاه بزرگ غور" />' +

            '<label for="hubLocalDesc">توضیحات کوتاه:</label>' +
            '<input type="text" id="hubLocalDesc" placeholder="معرفی محصول، آدرس یا تخفیف ویژه" />' +

            '<label for="hubLocalCta">متن دکمه:</label>' +
            '<input type="text" id="hubLocalCta" placeholder="مثلاً: سفارش در واتساپ" />' +

            '<label for="hubLocalLink">لینک یا شماره واتساپ (مثلاً 93764168473 یا https://...):</label>' +
            '<input type="text" id="hubLocalLink" placeholder="https://wa.me/93764168473" />' +

            '<label for="hubLocalImageUrl">لینک تصویر تبلیغ (اختیاری):</label>' +
            '<input type="text" id="hubLocalImageUrl" placeholder="https://..." />' +

            '<label for="hubLocalImageFile">یا انتخاب عکس از گالری گوشی/کامپیوتر:</label>' +
            '<input type="file" id="hubLocalImageFile" accept="image/*" style="width:100%; color:#b9dad6; font-size:12px;" />' +
            '<div id="hubImagePreviewNote" style="font-size:11.5px; color:#4db6ac; margin-top:4px;"></div>' +
          '</div>' +

          '<div class="ads-admin-group">' +
            '<h4>۲. آژانس تبلیغات بین‌المللی</h4>' +
            '<label class="ads-admin-check"><input type="checkbox" id="hubIntlEnabled" /> فعال‌سازی پیش‌نمایش تبلیغ بین‌المللی</label>' +

            '<label for="hubIntlNetwork">انتخاب آژانس:</label>' +
            '<select id="hubIntlNetwork">' +
              '<option value="Google AdSense">Google AdSense</option>' +
              '<option value="Adsterra">Adsterra</option>' +
              '<option value="Monetag">Monetag</option>' +
              '<option value="HilltopAds">HilltopAds</option>' +
              '<option value="سایر آژانس‌ها">سایر آژانس‌ها</option>' +
            '</select>' +

            '<label for="hubIntlCode">کد HTML/Script دریافتی از آژانس تبلیغاتی:</label>' +
            '<textarea id="hubIntlCode" placeholder="<script ...></script> یا <ins class=&quot;adsbygoogle&quot; ...></ins>"></textarea>' +
          '</div>' +

          '<div class="ads-admin-note">' +
            'تغییرات تبلیغ محلی مستقیم روی <strong>سرور ابری مرکزی</strong> ثبت می‌شود تا به محض آنلاین شدن کاربران، روی تمام گوشی‌ها (اپلیکیشن و سایت) به‌روزرسانی شود. اگر آفلاین باشید، تغییر در صف ذخیره شده و بعد از اتصال خودکار ارسال می‌شود.' +
          '</div>' +

          '<div style="display:flex; flex-wrap:wrap; gap:8px; margin-top:12px;">' +
            '<button type="submit" id="hubSavePublishBtn" class="btn-mini" style="flex:1 1 140px; justify-content:center; background:#ffd54f; color:#071e1c;">ذخیره و انتشار برای همه</button>' +
            '<button type="button" id="hubCopyConfigBtn" class="btn-mini btn-mini-ghost btn-ghost">کپی تنظیمات / کد</button>' +
            '<button type="button" id="hubResetClicksBtn" class="btn-mini btn-mini-ghost btn-ghost">صفر کردن کلیک‌ها</button>' +
          '</div>' +
        '</form>' +
      '</div>';

    document.body.appendChild(overlay);

    var uploadedDataUrl = "";
    var fileInput = document.getElementById("hubLocalImageFile");
    var previewNote = document.getElementById("hubImagePreviewNote");

    fileInput.addEventListener("change", function () {
      var file = fileInput.files && fileInput.files[0];
      if (!file) return;
      var reader = new FileReader();
      reader.onload = function (ev) {
        var img = new Image();
        img.onload = function () {
          var maxW = 280;
          var scale = img.width > maxW ? (maxW / img.width) : 1;
          var canvas = document.createElement("canvas");
          canvas.width = Math.round(img.width * scale);
          canvas.height = Math.round(img.height * scale);
          var ctx = canvas.getContext("2d");
          ctx.drawImage(img, 0, 0, canvas.width, canvas.height);
          uploadedDataUrl = canvas.toDataURL("image/jpeg", 0.62);
          previewNote.textContent = "تصویر آماده انتشار است (" + canvas.width + "×" + canvas.height + ").";
        };
        img.src = ev.target.result;
      };
      reader.readAsDataURL(file);
    });

    document.getElementById("adsAdminClose").addEventListener("click", function () {
      overlay.style.display = "none";
    });

    overlay.addEventListener("click", function (e) {
      if (e.target === overlay) overlay.style.display = "none";
    });

    document.getElementById("hubResetClicksBtn").addEventListener("click", function () {
      localStorage.setItem(CLICKS_KEY, "0");
      var statEl = document.getElementById("adsHubClickCount");
      if (statEl) statEl.textContent = "کلیک‌های ثبت‌شده: ۰";
      alert("شمارنده کلیک‌ها صفر شد.");
    });

    document.getElementById("hubCopyConfigBtn").addEventListener("click", function () {
      var current = {
        localEnabled: document.getElementById("hubLocalEnabled").checked,
        localFormat: document.getElementById("hubLocalFormat").value,
        localTitle: document.getElementById("hubLocalTitle").value.trim(),
        localDesc: document.getElementById("hubLocalDesc").value.trim(),
        localCta: document.getElementById("hubLocalCta").value.trim(),
        localLink: document.getElementById("hubLocalLink").value.trim(),
        intlEnabled: document.getElementById("hubIntlEnabled").checked,
        intlNetwork: document.getElementById("hubIntlNetwork").value,
        intlCode: document.getElementById("hubIntlCode").value.trim()
      };
      var text = JSON.stringify(current, null, 2);
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(text).then(function () {
          alert("تنظیمات و کد تبلیغ کپی شد!");
        }).catch(function () {
          window.prompt("متن زیر را کپی کنید:", text);
        });
      } else {
        window.prompt("متن زیر را کپی کنید:", text);
      }
    });

    document.getElementById("adsAdminForm").addEventListener("submit", function (e) {
      e.preventDefault();
      var prev = loadConfig();
      var urlInput = document.getElementById("hubLocalImageUrl").value.trim();
      var nextCfg = {
        localEnabled: document.getElementById("hubLocalEnabled").checked,
        localFormat: document.getElementById("hubLocalFormat").value,
        localTitle: document.getElementById("hubLocalTitle").value.trim() || DEFAULT_CONFIG.localTitle,
        localDesc: document.getElementById("hubLocalDesc").value.trim(),
        localCta: document.getElementById("hubLocalCta").value.trim() || "سفارش در واتساپ",
        localLink: document.getElementById("hubLocalLink").value.trim() || DEFAULT_CONFIG.localLink,
        localImage: uploadedDataUrl || (urlInput ? safeImg(urlInput) : prev.localImage),
        localUpdatedAt: Date.now(),
        intlEnabled: document.getElementById("hubIntlEnabled").checked,
        intlNetwork: document.getElementById("hubIntlNetwork").value,
        intlCode: document.getElementById("hubIntlCode").value.trim()
      };
      try {
        saveConfig(nextCfg);
      } catch (err) {
        alert("حجم تصویر زیاد است؛ لطفاً لینک تصویر یا عکس کوچک‌تر انتخاب کنید.");
        return;
      }
      uploadedDataUrl = "";
      previewNote.textContent = "";
      renderLocalAd(nextCfg);
      renderIntlAd(nextCfg);
      var saveBtn = document.getElementById("hubSavePublishBtn");
      if (saveBtn) {
        saveBtn.disabled = true;
        saveBtn.textContent = "در حال انتشار آنلاین...";
      }
      pushLocalAdToCloud(nextCfg).then(function (res) {
        if (saveBtn) {
          saveBtn.disabled = false;
          saveBtn.textContent = "ذخیره و انتشار برای همه";
        }
        overlay.style.display = "none";
        alert((res && res.message) ? res.message : "تنظیمات تبلیغات ذخیره شد.");
      });
    });
  }

  function openAdsAdminWithPassword() {
    ensureAdminModal();
    var pwd = prompt("لطفاً رمز عبور مدیریت تبلیغات را وارد کنید:");
    if (pwd !== "admin12345") {
      if (pwd !== null) alert("رمز عبور اشتباه است.");
      return;
    }
    var cfg = loadConfig();
    document.getElementById("hubLocalEnabled").checked = !!cfg.localEnabled;
    document.getElementById("hubLocalFormat").value = cfg.localFormat || "banner";
    document.getElementById("hubLocalTitle").value = cfg.localTitle || "";
    document.getElementById("hubLocalDesc").value = cfg.localDesc || "";
    document.getElementById("hubLocalCta").value = cfg.localCta || "";
    document.getElementById("hubLocalLink").value = cfg.localLink || "";
    document.getElementById("hubLocalImageUrl").value = /^https?:/i.test(cfg.localImage || "") ? cfg.localImage : "";
    document.getElementById("hubIntlEnabled").checked = !!cfg.intlEnabled;
    document.getElementById("hubIntlNetwork").value = cfg.intlNetwork || "Google AdSense";
    document.getElementById("hubIntlCode").value = cfg.intlCode || "";
    document.getElementById("adsAdminOverlay").style.display = "flex";
  }

  function init() {
    var cfg = loadConfig();
    renderLocalAd(cfg);
    renderIntlAd(cfg);

    var statEl = document.getElementById("adsHubClickCount");
    if (statEl) statEl.textContent = "کلیک‌های ثبت‌شده: " + toFa(getClicks());

    var openBtn = document.getElementById("openAdsHubAdminBtn");
    if (openBtn) {
      openBtn.addEventListener("click", openAdsAdminWithPassword);
    }

    // Sync immediately from cloud server and whenever device comes back online
    flushPendingAndFetchCloud();
    window.addEventListener("online", flushPendingAndFetchCloud);
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", init);
  } else {
    init();
  }
})();
