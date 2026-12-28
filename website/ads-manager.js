(function () {
  var STORAGE_KEY = "minar_ads_hub_v1";
  var CLICKS_KEY = "minar_ads_hub_clicks";

  var DEFAULT_CONFIG = {
    localEnabled: true,
    localFormat: "banner", // "banner" | "halfpage" | "clickable"
    localTitle: "تبلیغ کسب‌وکار شما در تقویم منار جام",
    localDesc: "معرفی فروشگاه، محصولات و خدمات شما به صورت بنری، نیم‌صفحه یا کلیکی در سایت و اپلیکیشن.",
    localCta: "سفارش در واتساپ",
    localLink: "https://wa.me/93764168473",
    localImage: "",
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
            'توجه: تغییراتی که این‌جا ذخیره می‌کنید برای پیش‌نمایش و مدیریت سریع در مرورگر خودتان اعمال می‌شود. برای اینکه تبلیغ دائماً برای <strong>همه کاربران روی سایت</strong> نمایش داده شود، می‌توانید از دکمه «کپی تنظیمات / کد» استفاده کرده و آن را داخل کد سایت قرار دهید.' +
          '</div>' +

          '<div style="display:flex; flex-wrap:wrap; gap:8px; margin-top:12px;">' +
            '<button type="submit" class="btn-mini" style="flex:1 1 140px; justify-content:center; background:#ffd54f; color:#071e1c;">ذخیره و نمایش</button>' +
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
          var maxW = 720;
          var scale = img.width > maxW ? (maxW / img.width) : 1;
          var canvas = document.createElement("canvas");
          canvas.width = Math.round(img.width * scale);
          canvas.height = Math.round(img.height * scale);
          var ctx = canvas.getContext("2d");
          ctx.drawImage(img, 0, 0, canvas.width, canvas.height);
          uploadedDataUrl = canvas.toDataURL("image/jpeg", 0.78);
          previewNote.textContent = "تصویر آماده ذخیره است (" + canvas.width + "×" + canvas.height + ").";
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
      overlay.style.display = "none";
      alert("تنظیمات تبلیغات محلی و بین‌المللی با موفقیت ذخیره شد!");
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
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", init);
  } else {
    init();
  }
})();
