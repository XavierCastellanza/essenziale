"use strict";

/*
 * Modulo Gplus basato su gplus-unlocker
 * Copyright (c) 2023 Salvatore Santagati - licenza MIT
 * https://github.com/salsan/gplus-unlocker
 * Riscritto per Manifest V3 dentro robeware BurnWall.
 */
(() => {
  const STYLE_ID = "robeware-burnwall-cosmetic";
  const GPLUS_STYLE_ID = "robeware-burnwall-gplus-style";
  const GPLUS_BOX_ID = "robeware-burnwall-gplus";
  const CHAPTERS = ".chapter-view-spc, .menu-root-spc, [data-chapter], .mySwiper .swiper-slide";
  const SPECIAL_CONTENT = CHAPTERS + ", .rcs_pitch-manager-pagelle";
  const SELECTORS = [
    '[id^="google_ads_"]', '[id^="div-gpt-ad"]', '[id^="ad-container"]',
    '[id^="ad_slot"]', '[id^="ad-slot"]', '[class^="ad-container"]',
    '[class*=" ad-container"]', '[class^="ad-slot"]', '[class*=" ad-slot"]',
    '[class~="advertisement"]', '[class*="advertisement-banner"]',
    '[aria-label="advertisement" i]', '[data-ad-client]', '[data-ad-slot]',
    'iframe[src*="doubleclick.net"]', 'iframe[src*="googlesyndication.com"]',
    'iframe[src*="adnxs.com"]', 'iframe[src*="taboola.com"]',
    'iframe[src*="outbrain.com"]'
  ];
  const WALL_SELECTORS = [
    ".bck-freemium__wall", '[class*="freemium__wall"]', '[class*="freemium-wall"]'
  ];

  /* ---------- pubblicità (cosmetico) ---------- */
  function apply(enabled) {
    let style = document.getElementById(STYLE_ID);
    if (!enabled) {
      if (style) style.remove();
      return;
    }
    if (!style) {
      style = document.createElement("style");
      style.id = STYLE_ID;
      (document.head || document.documentElement).appendChild(style);
    }
    style.textContent = SELECTORS.join(",\n") + "{display:none!important;visibility:hidden!important}";
  }

  function isExcluded(state) {
    const current = location.hostname.toLowerCase();
    return Array.isArray(state.excludedSites) && state.excludedSites.some((site) =>
      current === site || current.endsWith("." + site));
  }

  function update() {
    try {
      chrome.storage.local.get(["adblock", "enabled", "excludedSites"], (state) => {
        if (chrome.runtime.lastError) return;
        const on = typeof state.adblock === "boolean" ? state.adblock : state.enabled !== false;
        apply(on && !isExcluded(state));
      });
    } catch (_) { /* contesto estensione non piu' valido */ }
  }

  /* ---------- Gplus ---------- */
  const isGplus = /(^|\.)gazzetta\.it$/i.test(location.hostname);

  // Stesso schema dell'originale: niente "_preview" + parametro Google Showcase.
  function showcaseUrl() {
    return location.href.split("#")[0].split("?")[0].replace("_preview", "") + "?gaa_at=g";
  }

  function isPreviewUrl() {
    // Qualunque pagina "_preview.shtml", con o senza ID numerico davanti:
    // Gplus la mostra sia per i Google Showcase sia per gli slug testuali.
    return /_preview\.shtml(?:[?#]|$)/.test(location.pathname + location.search);
  }

  // Il sito aggiorna le altezze anche dopo il caricamento. Intervieni solo
  // sui contenitori esterni, mai sullo scorrimento interno dei capitoli.
  function installArticleLayout() {
    if (document.getElementById("robeware-gplus-layout")) return;
    const style = document.createElement("style");
    style.id = "robeware-gplus-layout";
    const media = SPECIAL_CONTENT + ', .card-mob img[src*="/speciali/"], .card-desk img[src*="/speciali/"]';
    const section = ".body-article:has(" + media + ")";
    style.textContent =
      "#l-main:has(.body-article :is(" + media + ")),#l-main " + section +
      "{height:auto!important;max-height:none!important;overflow:visible!important}" +
      "#l-main " + section + " :is(.card-desk,.card-mob) img[src*='/speciali/']" +
      "{max-width:100%!important;height:auto!important}" +
      "#l-main:has(.body-article :is(" + media + ")) ~ #l-footer{clear:both!important}" +
      ".body-article:has(" + CHAPTERS + ") #robeware-special-access{display:none!important}";
    (document.head || document.documentElement).appendChild(style);
  }

  function interactiveArticle() {
    return !!document.querySelector("#l-main .body-article :is(" + SPECIAL_CONTENT + ")");
  }

  // Gli speciali possono mostrare i capitoli come una sola immagine.
  // Mantieni raggiungibile l'accesso del sito e riapri la pagina originale.
  function specialPreview() {
    if (!isPreviewUrl() || !location.pathname.endsWith("_preview.shtml")) return false;
    const images = Array.from(document.querySelectorAll(
      '.card-mob img[src*="/speciali/"], .card-desk img[src*="/speciali/"]'
    )).filter(img => /\/img-preview(?:-mob)?\.jpg(?:[?#]|$)/.test(img.src) &&
      !img.closest("a, button, [role=button], [onclick]") && !img.hasAttribute("usemap"));
    if (!images.length || articleParagraphs().length) return false;
    const anchor = images[0].closest(".preview-block") || images[0].parentElement;
    const access = () => document.querySelector(".bck-freemium__wall .is--active a.access-link") ||
      document.querySelector(".bck-freemium__wall a.access-link");
    if (!access() || !document.querySelector(".bck-modal-login")) return true;
    if (document.getElementById("robeware-special-access")) return true;
    const original = new URL(location.href);
    original.pathname = original.pathname.replace(/_preview\.shtml$/, ".shtml");
    original.search = "";
    original.hash = "";
    const panel = document.createElement("div");
    panel.id = "robeware-special-access";
    panel.style.cssText = "display:flex;flex-wrap:wrap;justify-content:center;gap:8px;padding:14px 8px;background:#171717;color:white;text-align:center";
    const hint = document.createElement("p");
    hint.style.cssText = "flex-basis:100%;margin:0 0 4px;color:inherit;font:15px/1.4 system-ui";
    hint.textContent = "Anteprima Gplus. Tocca l’immagine per aprire lo speciale.";
    const login = document.createElement("button");
    login.type = "button";
    login.textContent = "Accedi";
    const retry = document.createElement("a");
    retry.href = original.href;
    retry.textContent = "Apri speciale";
    for (const control of [login, retry]) {
      control.style.cssText = "display:inline-block;padding:12px 16px;border:1px solid #fff;border-radius:22px;font:600 15px/20px system-ui;text-decoration:none;background:#171717;color:#fff;cursor:pointer";
    }
    retry.style.background = "#fff";
    retry.style.color = "#171717";
    login.addEventListener("click", () => {
      access()?.click();
      // Se il sito non ha ancora attivato il modulo, lascia i controlli nativi.
      setTimeout(() => {
        if (!document.querySelector(".bck-modal-login.is-active")) {
          document.getElementById(GPLUS_STYLE_ID)?.remove();
          document.querySelector(".bck-freemium__wall")?.scrollIntoView({block:"center"});
        }
      }, 500);
    });
    panel.append(hint, login, retry);
    anchor.before(panel);
    for (const img of images) {
      const link = document.createElement("a");
      link.href = original.href;
      link.setAttribute("aria-label", "Apri lo speciale Gplus");
      link.style.cssText = "display:block;width:100%";
      img.style.maxWidth = "100%";
      img.before(link);
      link.appendChild(img);
    }
    injectGplusStyle();
    return true;
  }

  function pickBody(node, depth) {
    if (!node || depth > 6) return "";
    if (Array.isArray(node)) {
      for (const item of node) {
        const found = pickBody(item, depth + 1);
        if (found) return found;
      }
      return "";
    }
    if (typeof node !== "object") return "";
    if (typeof node.articleBody === "string" && node.articleBody.trim()) return node.articleBody;
    for (const key of ["@graph", "mainEntity", "mainEntityOfPage"]) {
      const found = pickBody(node[key], depth + 1);
      if (found) return found;
    }
    return "";
  }

  function decodeEntities(text) {
    try {
      const doc = new DOMParser().parseFromString(text, "text/html");
      return doc.documentElement.textContent || "";
    } catch (_) {
      return text.replace(/&nbsp;/g, " ").replace(/&quot;/g, '"').replace(/&#0*39;/g, "'")
        .replace(/&lt;/g, "<").replace(/&gt;/g, ">").replace(/&amp;/g, "&");
    }
  }

  function toParagraphs(raw) {
    const text = decodeEntities(String(raw).replace(/<\s*(br|\/p|\/div)\s*\/?>/gi, "\n"))
      .replace(/\u00a0/g, " ");
    return text.split(/\n+/).map((part) => part.trim()).filter(Boolean);
  }

  function articleParagraphs() {
    const scripts = document.querySelectorAll('script[type="application/ld+json"]');
    for (const script of scripts) {
      let data;
      try { data = JSON.parse(script.textContent); } catch (_) { continue; }
      const paragraphs = toParagraphs(pickBody(data, 0));
      if (paragraphs.length) return paragraphs;
    }
    return [];
  }

  function injectGplusStyle() {
    if (document.getElementById(GPLUS_STYLE_ID)) return;
    const style = document.createElement("style");
    style.id = GPLUS_STYLE_ID;
    style.textContent = WALL_SELECTORS.join(",") + "{display:none!important}" +
      "html,body{overflow:auto!important;height:auto!important}" +
      "#" + GPLUS_BOX_ID + " p{margin:0 0 1em;line-height:1.6}";
    (document.head || document.documentElement).appendChild(style);
  }

  function renderArticle(paragraphs) {
    if (interactiveArticle()) return;
    const box = document.createElement("div");
    box.id = GPLUS_BOX_ID;
    box.className = "container-last-content-desktop";
    paragraphs.forEach((text, index) => {
      const p = document.createElement("p");
      if (index === 0) p.classList.add("has-first-letter");
      p.textContent = text;
      box.appendChild(p);
    });
    const testoArticolo = paragraphs.join(" ").length;
    // Svuotiamo un contenitore solo se contiene l'articolo e nient'altro. Se e' un wrapper della
    // pagina (con intestazione, menu, piè di pagina o titolo) o molto piu' grande del testo, non lo tocchiamo:
    // svuotarlo lascerebbe la pagina vuota.
    const sicuro = (el) => el && !el.querySelector("header, nav, footer, h1") &&
      (el.textContent || "").length <= testoArticolo * 3 + 500;
    const target = articleTarget();
    if (target) {
      if (!sicuro(target)) return;
      target.textContent = "";
      target.appendChild(box);
      return;
    }
    // Nessun contenitore: inseriamo il testo dopo il titolo, senza cancellare nulla.
    const heading = document.querySelector("h1");
    if (heading && heading.parentNode) heading.parentNode.insertBefore(box, heading.nextSibling);
  }

  function gplusMode() {
    return /[?&]gaa_at=g(?:&|$)/.test(location.search);
  }

  function articleTarget() {
    const scope = document.querySelector("#l-main .body-article") || document;
    const body = scope.querySelector('[itemprop="articleBody"]:not(meta)');
    if (body) return body;
    const blocks = scope.querySelectorAll("div.content:not(.subtitle-content)");
    return blocks[blocks.length - 1];
  }

  function visibleArticleLength() {
    const target = articleTarget();
    return target ? (target.textContent || "").trim().length : 0;
  }

  // Sostituisce il corpo solo se: c'e' il muro, oppure siamo in modalita' G+ e
  // il testo completo nel JSON-LD e' chiaramente piu' lungo di quello mostrato.
  function shouldReplace(paragraphs) {
    if (interactiveArticle()) return false;
    const full = paragraphs.join(" ").length;
    const current = visibleArticleLength();
    if (wallVisible()) return full > current;
    return (gplusMode() || isPreviewUrl()) && full > current * 1.2 + 200;
  }

  function hideFreemiumNotice() {
    const candidates = document.querySelectorAll("div,section,p,span,h2,h3,h4");
    for (const node of candidates) {
      if (node.children.length >= 4 || !/La sezione premium/i.test(node.textContent || "")) continue;
      let current = node;
      for (let i = 0; i < 4 && current && current !== document.body; i++) {
        const bg = getComputedStyle(current).backgroundColor;
        if (/^rgba?\(\s*0,\s*0,\s*0(,\s*1)?\s*\)$/.test(bg)) current.style.display = "none";
        current = current.parentElement;
      }
    }
  }

  // In modalita' G+ il testo e' spesso dentro contenitori con altezza fissa e
  // overflow nascosto: si vedono le prime righe e il resto e' tagliato.
  function unclipArticle() {
    const seen = new Set();
    for (const p of document.querySelectorAll('#l-main .body-article div.content p, [itemprop="articleBody"] p')) {
      let node = p.parentElement;
      for (let i = 0; i < 12 && node && node !== document.body && node !== document.documentElement; i++, node = node.parentElement) {
        if (seen.has(node)) continue;
        seen.add(node);
        const cs = getComputedStyle(node);
        const clipped = cs.overflow === "hidden" || cs.overflowY === "hidden" || (cs.maxHeight && cs.maxHeight !== "none");
        if (clipped) {
          node.style.setProperty("overflow", "visible", "important");
          node.style.setProperty("max-height", "none", "important");
          node.style.setProperty("height", "auto", "important");
        }
      }
    }
  }

  function repairArticleFlow() {
    const box = document.getElementById(GPLUS_BOX_ID);
    if (!box) return;
    // The preview can retain a fixed height even with overflow:visible. Allow
    // the complete article and each of its layout containers to determine height.
    for (let node = box; node && node !== document.body; node = node.parentElement) {
      node.style.setProperty("height", "auto", "important");
      node.style.setProperty("max-height", "none", "important");
      node.style.setProperty("overflow", "visible", "important");
      if (node.id === "l-main") break;
    }
    const footer = document.querySelector("#l-footer");
    if (!footer) return;
    footer.style.setProperty("clear", "both", "important");
    footer.style.setProperty("margin-top", "24px", "important");
    const overlap = box.getBoundingClientRect().bottom + 24 - footer.getBoundingClientRect().top;
    if (overlap > 1) footer.style.setProperty("margin-top", (24 + overlap) + "px", "important");
  }

  function unlockGplus() {
    injectGplusStyle();
    let timer = null;
    let resizeObserver = null;
    let observedBox = null;
    const attempt = () => {
      timer = null;
      if (!document.body) return;
      if (interactiveArticle()) return;
      if (gplusMode()) hideFreemiumNotice();
      if (gplusMode() || isPreviewUrl()) unclipArticle();
      if (!document.getElementById(GPLUS_BOX_ID)) {
        const paragraphs = articleParagraphs();
        if (paragraphs.length && shouldReplace(paragraphs)) renderArticle(paragraphs);
      }
      repairArticleFlow();
      const box = document.getElementById(GPLUS_BOX_ID);
      if (box && box !== observedBox && typeof ResizeObserver === "function") {
        if (!resizeObserver) resizeObserver = new ResizeObserver(schedule);
        if (observedBox) resizeObserver.unobserve(observedBox);
        resizeObserver.observe(box);
        observedBox = box;
      }
    };
    const schedule = () => { if (timer === null) timer = setTimeout(attempt, 250); };
    const start = () => {
      attempt();
      const observer = new MutationObserver(schedule);
      observer.observe(document.documentElement, { childList: true, subtree: true });
      setTimeout(() => observer.disconnect(), 15000);
    };
    if (document.readyState === "loading") document.addEventListener("DOMContentLoaded", start, { once: true });
    else start();
  }

  function wallVisible() {
    if (document.body && document.body.classList.contains("has-freemium")) return true;
    return WALL_SELECTORS.some((sel) => document.querySelector(sel) !== null);
  }

  function watchForWall() {
    const check = () => { if (wallVisible()) { unlockGplus(); return true; } return false; };
    if (check()) return;
    const observer = new MutationObserver(() => { if (check()) observer.disconnect(); });
    const attach = () => observer.observe(document.documentElement, { childList: true, subtree: true, attributes: true, attributeFilter: ["class"] });
    if (document.body) attach();
    else document.addEventListener("DOMContentLoaded", attach, { once: true });
    setTimeout(() => observer.disconnect(), 15000);
  }

  const HOP_KEY = "burnwall-gplus-attempts-v2";
  function canHop() {
    try {
      const now = Date.now();
      const article = location.pathname.replace(/_preview\.shtml$/, ".shtml");
      const stored = JSON.parse(sessionStorage.getItem(HOP_KEY) || "[]");
      // Retain a bounded history for this tab, without blocking a different article.
      const recent = (Array.isArray(stored) ? stored : []).filter((entry) =>
        Array.isArray(entry) && typeof entry[0] === "string" &&
        typeof entry[1] === "number" && now >= entry[1] && now - entry[1] < 60000);
      if (recent.some((entry) => entry[0] === article)) return false;
      recent.push([article, now]);
      sessionStorage.setItem(HOP_KEY, JSON.stringify(recent.slice(-64)));
      return true;
    } catch (_) {
      // Without a persistent guard, an automatic navigation could loop forever.
      // The remaining G+ functions can still work on the committed document.
      return false;
    }
  }


  /* ---------- New York Times: muro di login/consenso (da DevTools) ---------- */
  const NYT_WALL_SELECTORS = [
    '[data-testid="onsite-messaging-unit-gateway"]',
    '#gateway-content',
    '#fides-overlay',
    '[class*="fides-modal"]',
    '[class~="fides-overlay"]',
    '[role="dialog"][aria-modal="true"]'
  ];

  function injectNytStyle() {
    if (document.getElementById("robeware-burnwall-nyt")) return;
    const style = document.createElement("style");
    style.id = "robeware-burnwall-nyt";
    style.textContent = NYT_WALL_SELECTORS.join(",") + "{display:none!important}" +
      "html,body{overflow:auto!important;position:static!important;height:auto!important}" +
      // Il contenitore dell'articolo e' fisso e alto quanto lo schermo: il testo non scorre.
      // Lo rendiamo normale, cosi' l'articolo scorre con la pagina (non lo nascondiamo).
      '[data-testid="vi-gateway-container"]{position:static!important;height:auto!important;max-height:none!important;overflow:visible!important;inset:auto!important;transform:none!important;background:transparent!important;background-color:transparent!important;box-shadow:none!important;pointer-events:none!important}' +
      // L'header del sito resta sopra il contenuto dopo qualche secondo e riceve i tocchi:
      // lo rendiamo trasparente ai tocchi, cosi' lo scroll del testo funziona.
      "header,header *{pointer-events:none!important}" +
      // Il contenitore dell'articolo (vi-gateway-container) e' attraversabile dai tocchi, ma
      // l'articolo (main, article) deve ricevere i tocchi: testo e link tornano cliccabili.
      "main,article{pointer-events:auto!important}" +
      // Link e pulsanti dentro il contenitore dell'articolo (anche quelli sotto il testo) devono
      // restare cliccabili, anche se il contenitore e' attraversabile dai tocchi.
      '[data-testid="vi-gateway-container"] a,[data-testid="vi-gateway-container"] button,[data-testid="vi-gateway-container"] [role="button"]{pointer-events:auto!important}' +
      // Il sito blocca lo scroll con classi sul body/html: il selettore deve essere
      // piu' specifico di quello del sito, altrimenti il nostro override perde.
      "html body.gps-show, html body.fides-overlay-modal-link-shown, html.fides-overlay-modal-link-shown, html body.gps-show.fides-overlay-modal-link-shown" +
      "{overflow:auto!important;position:static!important;height:auto!important;max-height:none!important}";
    (document.head || document.documentElement).appendChild(style);
  }

  // Overlay a tutto schermo che restano sopra il testo e rubano i tocchi (NYT):
  // se un elemento fisso o sticky copre piu' della meta' dello schermo, lo rendiamo
  // trasparente ai tocchi. Gli elementi normali del flusso non vengono toccati.
  function freezeBlockingOverlays() {
    if (!document.body || typeof document.elementFromPoint !== "function") return;
    const vh = window.innerHeight || 0, vw = window.innerWidth || 0;
    if (!vh || !vw) return;
    const points = [[vw / 2, vh / 2], [vw / 2, vh * 0.25], [vw / 2, vh * 0.75]];
    for (const [x, y] of points) {
      let node = document.elementFromPoint(x, y);
      for (let depth = 0; node && depth < 12 && node !== document.body && node !== document.documentElement; depth++, node = node.parentElement) {
        const cs = getComputedStyle(node);
        if (cs.position !== "fixed" && cs.position !== "sticky") continue;
        const r = node.getBoundingClientRect();
        if (r.height >= vh * 0.5 && node.style.getPropertyValue("pointer-events") !== "none") {
          node.style.setProperty("pointer-events", "none", "important");
        }
      }
    }
  }

  // Velo scuro semitrasparente del NYT (opacita' parziale, quasi tutto lo schermo):
  // lo nascondiamo. Il nome della classe viene generato dal sito, quindi non lo usiamo;
  // il testo dell'articolo ha opacita' 1 e non viene toccato.
  function hideDimBackdrop() {
    if (!document.body) return;
    const vh = window.innerHeight || 0, vw = window.innerWidth || 0;
    if (!vh || !vw) return;
    // Il velo non e' sempre un <div>: controlliamo tutti gli elementi.
    for (const node of document.querySelectorAll("*")) {
      if (node === document.body || node === document.documentElement) continue;
      if (node.style.display === "none") continue; // gia' nascosto: niente stili da leggere
      const cs = getComputedStyle(node);
      const op = parseFloat(cs.opacity);
      if (!(op > 0 && op < 0.95)) continue;
      if (cs.position !== "fixed" && cs.position !== "absolute") continue;
      const r = node.getBoundingClientRect();
      if (r.height < vh * 0.8 || r.width < vw * 0.8) continue;
      node.style.setProperty("display", "none", "important");
    }
  }

  // Il NYT mette "inert" sull'articolo (MAIN#site-content, section.meteredContent) quando
  // compare il modale: un elemento inert ignora tutti i tocchi. Lo togliamo dagli elementi
  // che contengono il testo dell'articolo. Gli elementi vuoti o nascosti restano come sono.
  function unlockArticleInert() {
    for (const node of document.querySelectorAll("[inert]")) {
      const testo = (node.textContent || "").trim().length;
      if (node.id === "site-content" || node.tagName === "MAIN" || testo > 200) {
        node.removeAttribute("inert");
      }
    }
  }

  // Sfumatura scura del NYT in fondo al testo (gradiente trasparente -> scuro, senza testo):
  // la nascondiamo. Il nome della classe viene generato dal sito, quindi non lo usiamo.
  function hideGradientFade() {
    for (const node of document.querySelectorAll("div,section")) {
      if (node === document.body || node === document.documentElement) continue;
      if (node.style.display === "none") continue;
      const bg = getComputedStyle(node).backgroundImage || "";
      if (!bg.includes("linear-gradient")) continue;
      const alfa = [...bg.matchAll(/rgba?\([^)]*?,\s*([0-9.]+)\)/g)].map(m => parseFloat(m[1]));
      if (!alfa.length || Math.max(...alfa) < 0.5) continue;
      if (node.getBoundingClientRect().height < 150) continue;
      if ((node.textContent || "").trim().length > 30) continue;
      node.style.setProperty("display", "none", "important");
    }
  }

  function startFreezeWatch() {
    let runs = 0;
    // Ogni 2 secondi per 5 minuti: abbastanza per coprire il velo, leggero per il telefono.
    const timer = setInterval(() => {
      freezeBlockingOverlays();
      hideDimBackdrop();
      hideGradientFade();
      unlockArticleInert();
      if (++runs >= 150) clearInterval(timer);
    }, 2000);
  }

  function nytModule() {
    if (!/(^|\.)nytimes\.com$/i.test(location.hostname)) return;
    try {
      chrome.storage.local.get(["paywall", "excludedSites"], (state) => {
        if (chrome.runtime.lastError) return;
        if (state.paywall === false || isExcluded(state)) return;
        injectNytStyle();
        startFreezeWatch();
      });
    } catch (_) { /* contesto estensione non piu' valido */ }
  }

  function gazzettaModule() {
    if (!isGplus) return;
    try {
      chrome.storage.local.get(["paywall", "gplusOn", "excludedSites"], (state) => {
        if (chrome.runtime.lastError) return;
        if (state.paywall === false || state.gplusOn === false || isExcluded(state)) return;
        installArticleLayout();
        if (isPreviewUrl()) {
          const handlePreview = () => {
            if (document.querySelector("#l-main .body-article :is(" + CHAPTERS + ")")) return;
            if (specialPreview()) return;
            // Read the article data already supplied in the preview before
            // attempting another navigation. JSON-LD may arrive after document_start.
            const paragraphs = articleParagraphs();
            if (paragraphs.length && shouldReplace(paragraphs)) {
              unlockGplus();
              return;
            }
            // The navigation guard runs after document commit, unlike DNR.
            // A server rejection cannot start an unbounded redirect chain.
            if (canHop()) location.replace(showcaseUrl());
            else watchForWall();
          };
          if (document.readyState === "loading") {
            document.addEventListener("DOMContentLoaded", handlePreview, { once: true });
          } else {
            handlePreview();
          }
          return;
        }
        if (gplusMode()) { unlockGplus(); return; }
        // Pagina normale: se compare comunque il muro, lo rimuoviamo e recuperiamo il testo.
        watchForWall();
      });
    } catch (_) { /* contesto estensione non piu' valido */ }
  }

  if (typeof globalThis.__burnwallTest === "object" && globalThis.__burnwallTest) {
    Object.assign(globalThis.__burnwallTest, { pickBody, toParagraphs, showcaseUrl, isPreviewUrl, articleParagraphs, renderArticle, wallVisible, watchForWall, canHop, shouldReplace, gplusMode, visibleArticleLength, hideFreemiumNotice, unclipArticle, nytModule, injectNytStyle, freezeBlockingOverlays, hideDimBackdrop, unlockArticleInert, hideGradientFade });
  }

  update();
  chrome.storage.onChanged.addListener(update);
  gazzettaModule();
  nytModule();
})();
