"use strict";

let activeHost = "";
// Le impostazioni si leggono e si scrivono direttamente nello storage:
// non dipendono dalla risposta del background, che puo' mancare.
const $ = (id) => document.getElementById(id);
const TOGGLE_IDS = ["adblock", "paywall", "gplusOn", "refOn", "uaOn", "ckOn"];

function setStatus(text) {
  const el = $("status");
  if (el) el.textContent = text;
}

function readToggles(done) {
  chrome.storage.local.get(
    ["adblock", "enabled", "paywall", "gplusOn", "refOn", "uaOn", "ckOn"],
    (s) => {
      if (chrome.runtime.lastError) {
        setStatus("Errore lettura: " + chrome.runtime.lastError.message);
        return;
      }
      const state = {
        adblock: typeof s.adblock === "boolean" ? s.adblock : (typeof s.enabled === "boolean" ? s.enabled : true),
        paywall: s.paywall !== false,
        gplusOn: s.gplusOn !== false,
        refOn: s.refOn !== false,
        uaOn: s.uaOn !== false,
        ckOn: s.ckOn !== false
      };
      $("adblock").checked = state.adblock;
      $("paywall").checked = state.paywall;
      $("gplus").checked = state.gplusOn;
      $("refOn").checked = state.refOn;
      $("uaOn").checked = state.uaOn;
      $("ckOn").checked = state.ckOn;
      if (done) done(state);
    }
  );
}

// Scrive una chiave e verifica che il valore sia rimasto salvato.
function saveToggle(key, value) {
  chrome.storage.local.set({ [key]: value }, () => {
    if (chrome.runtime.lastError) {
      setStatus("Non salvato: " + chrome.runtime.lastError.message);
      readToggles();
      return;
    }
    chrome.storage.local.get([key], (s) => {
      const stored = s[key];
      if (stored === value) {
        setStatus("Salvato. Ricarica la pagina per applicare.");
      } else {
        setStatus("Il valore non e' rimasto salvato (letto: " + JSON.stringify(stored) + ").");
      }
      readToggles();
    });
  });
}

function refreshSite() {
  if (!activeHost) return;
  chrome.storage.local.get(["excludedSites", "customSites"], (s) => {
    const excluded = Array.isArray(s.excludedSites) ? s.excludedSites : [];
    const custom = Array.isArray(s.customSites) ? s.customSites : [];
    const isExcluded = excluded.some((site) => activeHost === site || activeHost.endsWith("." + site));
    const isCustom = custom.some((site) => activeHost === site || activeHost.endsWith("." + site));
    chrome.runtime.sendMessage({ type: "status", host: activeHost }, (reply) => {
      const builtin = !chrome.runtime.lastError && !!(reply && reply.builtin);
      const site = $("paywallSite");
      site.disabled = builtin;
      site.textContent = builtin ? "Bypass attivo (lista integrata)"
        : isCustom ? "Rimuovi il bypass da questo sito"
        : "Attiva il bypass su questo sito";
      const toggle = $("siteToggle");
      toggle.textContent = isExcluded ? "Riattiva BurnWalls su questo sito" : "Disattiva BurnWalls su questo sito";
    });
  });
}

function toggleInList(key, host) {
  chrome.storage.local.get([key], (s) => {
    const list = Array.isArray(s[key]) ? s[key] : [];
    const next = list.includes(host) ? list.filter((h) => h !== host) : list.concat(host);
    chrome.storage.local.set({ [key]: next }, () => {
      if (chrome.runtime.lastError) setStatus("Non salvato: " + chrome.runtime.lastError.message);
      else setStatus("Salvato. Ricarica la pagina per applicare.");
      refreshSite();
    });
  });
}

chrome.tabs.query({ active: true, currentWindow: true }, (tabs) => {
  try {
    const url = new URL(tabs[0].url);
    activeHost = /^https?:$/.test(url.protocol) ? url.hostname.toLowerCase() : "";
  } catch (_) { activeHost = ""; }
  const isGplus = /(^|\.)gazzetta\.it$/.test(activeHost);
  $("site").textContent = isGplus ? "G+" : (activeHost || "Pagina interna del browser");
  readToggles();
  refreshSite();
});

$("adblock").addEventListener("change", (e) => saveToggle("adblock", e.target.checked));
$("paywall").addEventListener("change", (e) => saveToggle("paywall", e.target.checked));
$("gplus").addEventListener("change", (e) => saveToggle("gplusOn", e.target.checked));
$("refOn").addEventListener("change", (e) => saveToggle("refOn", e.target.checked));
$("uaOn").addEventListener("change", (e) => saveToggle("uaOn", e.target.checked));
$("ckOn").addEventListener("change", (e) => saveToggle("ckOn", e.target.checked));

$("paywallSite").addEventListener("click", () => { if (activeHost) toggleInList("customSites", activeHost); });
$("siteToggle").addEventListener("click", () => { if (activeHost) toggleInList("excludedSites", activeHost); });


