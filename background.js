"use strict";

const ADBLOCK_SAFE_DOMAINS = [
  "gazzetta.it",
  // NYT: il blocco di analytics e misurazioni fa scattare il controllo anti-bot del sito
  "nytimes.com"
];

const BLOCKED_HOSTS = [
  "adform.net", "adition.com", "adk2x.com", "admanmedia.com", "adnxs.com",
  "adroll.com", "adsafeprotected.com", "adsrvr.org", "advertising.com",
  "adzerk.net", "aerserv.com", "amazon-adsystem.com", "bidswitch.net",
  "bluekai.com", "casalemedia.com", "chartbeat.com",
  "contextweb.com", "criteo.com", "criteo.net", "demdex.net", "dianomi.com",
  "doubleclick.net", "doubleverify.com", "e-planning.net", "exoclick.com",
  "eyeota.net", "glimr.io", "googleadservices.com",
  "googlesyndication.com", "imrworldwide.com", "indexww.com", "inmobi.com",
  "intentiq.com", "lijit.com", "loopme.com", "media.net", "moatads.com",
  "openx.net", "outbrain.com", "owneriq.net", "pippio.com", "pubmatic.com",
  "quantserve.com", "rfihub.com", "rubiconproject.com", "scorecardresearch.com",
  "sharethrough.com", "smartadserver.com", "taboola.com", "teads.tv",
  "triplelift.com", "undertone.com", "yieldmo.com", "zemanta.com",
  "adservice.google.com", "adservice.google.it", "ads.youtube.com",
  "analytics.tiktok.com", "analytics.twitter.com", "ads-twitter.com",
  "pixel.facebook.com", "connect.facebook.net", "analytics.google.com",
  "google-analytics.com", "hotjar.com", "clarity.ms", "moat.com", "segment.io",
  "segment.com", "newrelic.com", "quantcount.com",
  "branch.io", "appsflyer.com", "adjust.com", "kochava.com", "matomo.cloud",
  "adnxs-simple.com", "adsymptotic.com",
  "adscale.de", "adkernel.com", "adpushup.com", "adspyglass.com",
  "ad-stir.com", "admixer.net", "admob.com", "unityads.unity3d.com",
  "vungle.com", "applovin.com", "ironsrc.com", "chartboost.com",
  "smaato.net", "fyber.com", "mintegral.com", "liftoff.io"
];

const BLOCK_TYPES = [
  "script", "image", "stylesheet", "sub_frame", "xmlhttprequest", "ping",
  "other", "font", "media", "websocket", "object"
];

const COOKIE_TYPES = [
  "main_frame", "sub_frame", "xmlhttprequest", "script", "image",
  "stylesheet", "font", "media", "ping", "other"
];

/*
 * Strategie anti-paywall (riscrittura MV3 di Hover):
 *   r = Referer social (https://t.co/)
 *   u = User-Agent Googlebot + X-Forwarded-For di Google
 *   c = niente cookie (evita i contatori degli articoli gratuiti)
 * Come in Hover, alcuni siti sono esclusi da una singola strategia perche'
 * la rompe (medium/bloomberg senza UA Googlebot, nytimes/quora senza blocco cookie).
 * Non e' una lista ufficiale di Hover: e' un punto di partenza, modificabile dal popup.
 */
const PAYWALL_GROUPS = [
  ["ruc", [
    "wsj.com", "washingtonpost.com", "ft.com", "economist.com", "forbes.com",
    "hbr.org", "wired.com", "technologyreview.com", "newyorker.com",
    "theatlantic.com", "businessinsider.com", "glassdoor.com", "theathletic.com",
    "latimes.com", "bostonglobe.com", "chicagotribune.com", "seattletimes.com",
    "sfchronicle.com", "startribune.com", "denverpost.com", "newsweek.com",
    "foreignpolicy.com", "foreignaffairs.com", "nationalgeographic.com",
    "scmp.com", "haaretz.com", "thetimes.co.uk", "thesundaytimes.co.uk",
    "telegraph.co.uk", "smh.com.au", "theage.com.au", "afr.com",
    "theaustralian.com.au", "couriermail.com.au", "heraldsun.com.au",
    "dailytelegraph.com.au", "brisbanetimes.com.au", "nzherald.co.nz",
    "irishtimes.com", "theglobeandmail.com", "nationalpost.com", "thestar.com",
    "financialpost.com", "barrons.com", "fortune.com", "time.com",
    "vanityfair.com", "lemonde.fr", "lefigaro.fr", "lesechos.fr", "liberation.fr",
    "leparisien.fr", "spiegel.de", "zeit.de", "faz.net", "sueddeutsche.de",
    "welt.de", "handelsblatt.com", "elpais.com", "elmundo.es", "lavanguardia.com",
    "nrc.nl", "volkskrant.nl", "telegraaf.nl", "nzz.ch", "derstandard.at",
    "ilsole24ore.com", "repubblica.it", "lastampa.it", "corriere.it",
    "ilfattoquotidiano.it", "ilmessaggero.it", "ilgazzettino.it", "ilgiornale.it",
    "milanofinanza.it", "ilfoglio.it"
  ]],
  ["ru", ["quora.com"]],
  ["rci", ["nytimes.com"]],
  ["rc", ["medium.com", "bloomberg.com"]]
];

// G+ navigation is managed by content.js after the document has committed.
// A DNR main_frame redirect runs before the content script's retry guard and
// creates an unbounded 307 -> 302 loop when the server returns to _preview.

const GOOGLEBOT_UA =
  "Mozilla/5.0 AppleWebKit/537.36 (KHTML, like Gecko; compatible; " +
  "Googlebot/2.1; +http://www.google.com/bot.html) Chrome/153.0.0.0 Safari/537.36";
const GOOGLE_IP = "66.249.66.1";
const SOCIAL_REFERER = "https://t.co/";

const RULES_VERSION = 5;
const SETTING_KEYS = ["adblock", "enabled", "paywall", "gplusOn", "refOn", "uaOn", "ckOn", "excludedSites", "customSites"];

function normalizeHost(value) {
  let host = String(value || "").trim().toLowerCase().replace(/\.$/, "");
  if (host.indexOf("://") >= 0) {
    try { host = new URL(host).hostname.toLowerCase().replace(/\.$/, ""); }
    catch (_) { return ""; }
  }
  return /^[a-z0-9]([a-z0-9.-]*[a-z0-9])?$/.test(host) ? host : "";
}

function belongsTo(host, domain) {
  return host === domain || host.endsWith("." + domain);
}

function builtinFlags(host) {
  for (const [flags, domains] of PAYWALL_GROUPS) {
    if (domains.some((domain) => belongsTo(host, domain))) return flags;
  }
  return "";
}

function cleanList(list) {
  const seen = new Set();
  for (const item of Array.isArray(list) ? list : []) {
    const host = normalizeHost(item);
    if (host) seen.add(host);
  }
  return Array.from(seen);
}

async function getSettings() {
  const s = await chrome.storage.local.get(SETTING_KEYS);
  return {
    adblock: typeof s.adblock === "boolean" ? s.adblock : (typeof s.enabled === "boolean" ? s.enabled : true),
    paywall: s.paywall !== false,
    gplus: s.gplusOn !== false,
    ref: s.refOn !== false,
    ua: s.uaOn !== false,
    ck: s.ckOn !== false,
    excludedSites: cleanList(s.excludedSites),
    customSites: cleanList(s.customSites)
  };
}

function paywallTargets(st) {
  const ref = [], ua = [], ck = [];
  for (const [flags, domains] of PAYWALL_GROUPS) {
    if (flags.includes("r")) ref.push(...domains);
    if (flags.includes("u")) ua.push(...domains);
    if (flags.includes("c")) ck.push(...domains);
  }
  for (const host of st.customSites) { ref.push(host); ua.push(host); ck.push(host); }
  const uniq = (list) => Array.from(new Set(list));
  return { ref: uniq(ref), ua: uniq(ua), ck: uniq(ck) };
}

function buildRules(st) {
  const rules = [];
  let id = 1;

  if (st.adblock) {
    rules.push({
      id: id++, priority: 1,
      action: { type: "block" },
      // Alcuni siti (es. gazzetta.it, corriere.it) bloccano l'intera pagina finche'
      // non vedono caricare gli script pubblicitari ("anti-adblock wall"): su quei
      // domini il blocco pubblicita' farebbe piu' danno che bene, quindi lo saltiamo
      // li' e lasciamo che sia il bypass paywall a occuparsene.
      condition: { requestDomains: BLOCKED_HOSTS, resourceTypes: BLOCK_TYPES, excludedInitiatorDomains: ADBLOCK_SAFE_DOMAINS }
    });
  }

  if (st.paywall) {
    // Isolamento: per i siti con flag "i", blocchiamo le richieste che la pagina fa dopo il caricamento
    // (fetch/XHR, beacon, websocket). Script, CSS, immagini e la pagina principale restano liberi.
    const iso = [];
    for (const [flags, domains] of PAYWALL_GROUPS) {
      if (flags.includes("i")) iso.push(...domains);
    }
    if (iso.length) {
      rules.push({
        id: id++, priority: 15,
        action: { type: "block" },
        condition: { initiatorDomains: iso, resourceTypes: ["xmlhttprequest", "ping", "websocket"] }
      });
    }
  }

  if (st.paywall) {
    const t = paywallTargets(st);
    if (st.ref && t.ref.length) {
      rules.push({
        id: id++, priority: 10,
        action: { type: "modifyHeaders", requestHeaders: [
          { header: "referer", operation: "set", value: SOCIAL_REFERER }
        ] },
        condition: { requestDomains: t.ref, resourceTypes: ["main_frame"] }
      });
    }
    if (st.ua && t.ua.length) {
      rules.push({
        id: id++, priority: 10,
        action: { type: "modifyHeaders", requestHeaders: [
          { header: "user-agent", operation: "set", value: GOOGLEBOT_UA },
          { header: "x-forwarded-for", operation: "set", value: GOOGLE_IP }
        ] },
        condition: { requestDomains: t.ua, resourceTypes: ["main_frame"] }
      });
    }
    if (st.ck && t.ck.length) {
      rules.push({
        id: id++, priority: 10,
        action: { type: "modifyHeaders",
          requestHeaders: [{ header: "cookie", operation: "remove" }],
          responseHeaders: [{ header: "set-cookie", operation: "remove" }] },
        condition: { requestDomains: t.ck, resourceTypes: COOKIE_TYPES }
      });
    }
  }

  if (st.excludedSites.length) {
    rules.push({
      id: id++, priority: 1000,
      action: { type: "allowAllRequests" },
      condition: { requestDomains: st.excludedSites, resourceTypes: ["main_frame", "sub_frame"] }
    });
  }
  return rules;
}

async function doApply() {
  const st = await getSettings();
  const dnr = chrome.declarativeNetRequest;
  const existing = await dnr.getDynamicRules();
  const removeRuleIds = existing.map((rule) => rule.id);
  // Replaces previously persisted v73.0.0 rules, including the looping redirect.
  await dnr.updateDynamicRules({ removeRuleIds, addRules: buildRules(st) });
  try { await dnr.setExtensionActionOptions({ displayActionCountAsBadgeText: true }); }
  catch (_) { /* badge non disponibile su questa piattaforma */ }
  try { await chrome.storage.session.set({ rulesVersion: RULES_VERSION }); }
  catch (_) { /* storage.session non disponibile */ }
}

let queue = Promise.resolve();
function applyRules() {
  queue = queue.then(doApply).catch((error) => console.error("BurnWall: regole non applicate", error));
  return queue;
}

async function ensureRules() {
  try {
    const s = await chrome.storage.session.get("rulesVersion");
    if (s.rulesVersion === RULES_VERSION) return;
  } catch (_) { /* in dubbio, ricostruisci */ }
  await applyRules();
}

chrome.runtime.onInstalled.addListener(() => { applyRules(); });
chrome.runtime.onStartup.addListener(() => { applyRules(); });

chrome.storage.onChanged.addListener((changes, area) => {
  if (area === "local" && SETTING_KEYS.some((key) => key in changes)) applyRules();
});

chrome.runtime.onMessage.addListener((message, _sender, sendResponse) => {
  if (!message || message.type !== "status") return false;
  getSettings().then((st) => {
    const host = normalizeHost(message.host);
    sendResponse({
      settings: st,
      builtin: host !== "" && builtinFlags(host) !== "",
      custom: st.customSites.some((site) => belongsTo(host, site)),
      excluded: st.excludedSites.some((site) => belongsTo(host, site))
    });
  }).catch(() => sendResponse(null));
  return true;
});

ensureRules();
