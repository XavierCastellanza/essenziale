# Essenziale per Android

**Essenziale è un browser per Android basato su Chromium, con un adblock integrato: RobeWare BurnWalls.** BurnWalls nasce come fork e rielaborazione di **Hover** e **Gplus (Gazzetta G+ Unlocker)**, due progetti storici di blocco pubblicità e anti paywall, ripresi e aggiornati per questa integrazione Android.

La versione inclusa di BurnWalls è **73.0.2**, adattata a Manifest V3. Riunisce blocco di pubblicità e tracker, funzioni anti paywall, controlli per singolo sito e correzioni dedicate a Gazzetta G+, compresi i cicli di reindirizzamento e il testo coperto dal footer. La compatibilità dipende dal sito e può cambiare.

## Funzioni del browser

- Interfaccia e impostazioni in italiano, organizzate per categoria.
- Siti nella schermata iniziale senza il precedente limite di 8/10 elementi.
- Aggiunta, rinomina e rimozione dei siti con aggiornamento della schermata iniziale.
- Importazione ed esportazione dei preferiti tramite file.
- Google come motore di ricerca predefinito.
- Tema chiaro/scuro nelle impostazioni di personalizzazione.
- Scelta della destinazione dei download, con accesso diretto a Download e alle cartelle pubbliche supportate da Android.
- RobeWare BurnWalls incorporato nell'APK, senza dover installare separatamente l'estensione.

## Scaricare e installare

L'APK Android è nella sezione [Releases](../../releases). La build di riferimento è **v50**, versione Android `153.0.8010.37-essenziale.50`, package `org.essenziale.lite`.

Per aggiornare un'installazione esistente la firma deve coincidere. Una build firmata con una chiave diversa richiede la disinstallazione della precedente, che può cancellare i dati locali: esportare prima i preferiti.

## Cosa contiene questo repository

Questo è il **repository delle personalizzazioni di Essenziale**, con i sorgenti Java attuali delle impostazioni, i sorgenti completi dell'estensione integrata, il caricatore e gli strumenti di assemblaggio. Non contiene il checkout completo di Chromium né un progetto Gradle capace di ricostruire il motore da zero.

Il percorso di build fornito parte dall'APK Essenziale v50, ne conserva il motore e le modifiche già presenti e ricompila le impostazioni e BurnWalls. I riferimenti recuperati dai DEX e i patcher storici sono separati dai sorgenti compilati. Leggere la [guida di build](BUILD.md) e le [note tecniche](ARCHITECTURE.md).

| File | Contenuto |
| --- | --- |
| `Settings*.java` | Sorgenti correnti delle impostazioni Android |
| `background.js`, `content.js`, `popup.*`, `manifest.json` | BurnWalls 73.0.2: JavaScript, popup e manifest |
| `build.py`, `Merge*.java`, `*.java.in` | Generatore del caricatore, compilazione, merge DEX e packaging |
| `Dockerfile` | Toolchain Android in Docker |
| `Reference-*.java.txt` | Sorgenti di riferimento recuperati dai DEX e patcher storico |
| `BUILD.md`, `ARCHITECTURE.md` | Build, architettura e limiti di verifica |

## Progetti originali

- [Hover, di nang-dev](https://github.com/nang-dev/hover-paywalls-browser-extension): estensione originaria per blocco pubblicità e anti paywall.
- [Gazzetta G+ Unlocker, di Salvatore Santagati](https://github.com/salsan/gplus-unlocker): modulo Gplus, licenza MIT.
- [Chromium](https://www.chromium.org/): motore e componenti del browser.

Questo progetto è indipendente dai rispettivi autori. Le attribuzioni e le licenze dei componenti originali restano valide: vedere [NOTICE.md](NOTICE.md).

