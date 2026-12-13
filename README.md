<img align="right" src="docs/immagini/essenziale.png" width="112" height="112" alt="Logo di Essenziale">

# Essenziale · Browser Android con adblock integrato

## RobeWare BurnWalls e Gplus

BurnWalls nasce da un fork di **Hover** e **Gplus**, due estensioni storiche per il blocco della pubblicità e dei paywall, aggiornate per Essenziale e adattate a Manifest V3.

**Essenziale** è un browser per Android basato su Chromium, con interfaccia in italiano. **RobeWare BurnWalls** è già integrato nell’APK e blocca anche i tracker. Dal menu delle estensioni puoi regolare il blocco per ogni sito.

**[Scarica Essenziale v53 per Android](https://github.com/XavierCastellanza/essenziale/releases/download/v53/Essenziale-Android-v53-Gplus.apk)** · [Novità e sorgenti](https://github.com/XavierCastellanza/essenziale/releases/tag/v53) · [Verifica SHA-256](https://github.com/XavierCastellanza/essenziale/releases/download/v53/Essenziale-v53.sha256)

## Personalizza il browser

| Impostazioni in italiano | Tema scuro |
| :---: | :---: |
| <img src="docs/immagini/impostazioni.png" width="260" alt="Impostazioni di Essenziale con le sezioni Personalizzazione, Navigazione e Privacy e protezione"> | <img src="docs/immagini/tema-scuro.png" width="260" alt="Tema scuro di Essenziale con la possibilità di applicarlo anche ai siti compatibili"> |

- **Nuova scheda** · Aggiungi, rinomina e rimuovi i tuoi siti preferiti anche oltre i primi dieci. Google è il motore di ricerca predefinito.
- **Preferiti** · Esporta i segnalibri in un file e importali su un altro dispositivo.
- **Aspetto** · Scegli il tema chiaro, scuro o di sistema. Puoi estendere il tema scuro ai siti compatibili.
- **Download** · Salva i file in Download oppure scegli una delle altre cartelle supportate da Android.

## Novità della v53 per Gplus

**BurnWalls 73.0.5** mostra per intero le immagini di anteprima degli speciali, evita che il piè di pagina copra le pagelle e conserva i controlli interattivi ricevuti dal sito.

Se uno speciale Gplus mostra solo un’immagine di anteprima, usa **Accedi** per aprire il modulo del sito. Poi tocca **Apri speciale** o l’immagine per tornare alla pagina originale. La disponibilità dei capitoli dipende dalla sessione riconosciuta dal sito.

## Cosa contiene questo repository

Questo è il **repository delle personalizzazioni di Essenziale**, con i sorgenti Java attuali delle impostazioni, i sorgenti completi dell'estensione integrata, il caricatore e gli strumenti di assemblaggio. Non contiene il checkout completo di Chromium né un progetto Gradle capace di ricostruire il motore da zero.

Il percorso di build fornito parte dall'APK Essenziale v52, ne conserva il motore e le modifiche già presenti e ricompila le impostazioni e BurnWalls. I riferimenti recuperati dai DEX e i patcher storici sono separati dai sorgenti compilati. Leggere la [guida di build](BUILD.md) e le [note tecniche](ARCHITECTURE.md).

| File | Contenuto |
| --- | --- |
| `Settings*.java` | Sorgenti correnti delle impostazioni Android |
| `background.js`, `content.js`, `popup.*`, `manifest.json` | BurnWalls 73.0.5, JavaScript, popup e manifest |
| `build.py`, `Merge*.java`, `*.java.in` | Generatore del caricatore, compilazione, merge DEX e packaging |
| `Dockerfile` | Toolchain Android in Docker |
| `Reference-*.java.txt` | Sorgenti di riferimento recuperati dai DEX e patcher storico |
| `BUILD.md`, `ARCHITECTURE.md` | Build, architettura e limiti di verifica |

## Progetti originali

- [Hover, di nang-dev](https://github.com/nang-dev/hover-paywalls-browser-extension): estensione originaria per blocco pubblicità e anti paywall.
- [Gplus, di Salvatore Santagati](https://github.com/salsan/gplus-unlocker): modulo Gplus, licenza MIT.
- [Chromium](https://www.chromium.org/): motore e componenti del browser.

Questo progetto è indipendente dai rispettivi autori. Le attribuzioni e le licenze dei componenti originali restano valide: vedere [NOTICE.md](NOTICE.md).
