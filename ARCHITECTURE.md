# Architettura e stato della versione

## Componenti correnti

La base è Essenziale per Android, versione `153.0.8010.37-essenziale.52`. Il motore Chromium e gli hook di avvio sono conservati nell'APK; `classes5.dex` contiene gli helper `org.essenziale.runtime`.

- `SettingsExtras`: traduzioni, gestione del ciclo di vita delle impostazioni, selezione della cartella e gestione del risultato SAF.
- `SettingsHome`: composizione e raggruppamento delle preferenze native; conserva i relativi gestori di click. Tiene conto del contenitore `MultiColumnSettings`.
- `SettingsDownloads`: instradamento delle richieste `DownloadManager` verso le cartelle pubbliche supportate. Controlla il percorso canonico e il contenimento nella memoria condivisa primaria.
- `RobewareAdblock.java.in`: caricatore generato dai file in `background.js`, `content.js`, `popup.*`, `manifest.json`. All'avvio scrive l'estensione nello spazio privato dell'app e aggiunge gli argomenti Chromium necessari.
- `MergeSettings`: sostituisce le sole classi delle impostazioni e instrada `ExtraHomeSites.routeSystemDownload` al nuovo helper.
- `MergeBurnwalls`: sostituisce il solo caricatore integrato.

BurnWalls è un'estensione Manifest V3: `background.js` gestisce regole di rete e configurazione; `content.js` interviene sulle pagine; `popup.js` salva le preferenze nello storage locale dell'estensione. Richiede accesso ai siti HTTP/HTTPS per queste funzioni.

## Cartella Download su Android

Android 11 e successivi impediscono di selezionare la radice Download tramite `ACTION_OPEN_DOCUMENT_TREE`. Per questo Essenziale offre una scelta diretta **Download** e una seconda voce per scegliere altre cartelle. L'integrazione con DownloadManager supporta cartelle pubbliche della memoria primaria e loro sottocartelle; non qualsiasi destinazione arbitraria di un provider cloud o scheda esterna.

Riferimenti: [Storage Access Framework](https://developer.android.com/training/data-storage/shared/documents-files), [DownloadManager.Request](https://developer.android.com/reference/android/app/DownloadManager.Request).

## File di riferimento

`Reference-*.java.txt` contiene rappresentazioni Java recuperate dal DEX della base precedente al riordino delle impostazioni. Servono a documentare preferiti, schermata iniziale e apertura dei link, e non sono compilate dal build corrente. In particolare il vecchio metodo di download di `ExtraHomeSites` viene sostituito durante il merge.

`Reference-PatchV27.java.txt` conserva il patcher storico degli hook del browser. Non è il percorso di assemblaggio della v50. I simboli obfuscati (`n13`, `m0g`, `iu8` e altri) dipendono dalla specifica base: una nuova versione Chromium richiede un porting.

## Verifiche e limiti

La v53 include BurnWalls 73.0.5. Sul Pixel 9 Pro abbiamo verificato che il piè di pagina non copre più le immagini di due speciali né la legenda delle pagelle. Abbiamo verificato anche la lettura fino in fondo di due articoli. Per i capitoli interattivi abbiamo usato una pagina di prova. I due speciali reali hanno restituito solo immagini di anteprima.

Nella v52 BurnWalls 73.0.4 riconosce le anteprime statiche degli speciali Gplus. Conserva il modulo di accesso del sito e aggiunge collegamenti alla pagina originale dello stesso dominio. Sul Pixel 9 Pro il tocco sull'immagine ha generato una nuova navigazione e il pulsante Accedi ha aperto il modulo del sito. La risposta di prova era ancora un'anteprima con sessione non autenticata. La visualizzazione dei capitoli dopo l'accesso resta da verificare.

La v51 aggiorna i testi del modulo a Gplus e include BurnWalls 73.0.3. La build è stata assemblata e verificata; le prove sul dispositivo descritte sotto riguardano la v50, da cui deriva.

La v50 è stata firmata e installata su Pixel 9 Pro. Sono stati controllati avvio, raggruppamento delle impostazioni, assenza della voce Tema duplicata e resa dei testi italiani; la selezione del tema scuro nativo è stata verificata. La correzione Gplus è stata controllata su pagina reale, inclusi testo e footer.

La scelta diretta Download introdotta nella v50 richiede ancora una prova completa di download di un file nella cartella scelta. Le prove svolte non garantiscono la compatibilità con ogni dispositivo, sito o provider documentale.

Verifica aggiuntiva Gplus: il tocco su un collegamento nell'elenco apre correttamente la pagina dell'articolo. Alcune risposte del sito contengono però soltanto una preview, con `articleBody` vuoto; in uno speciale i capitoli sono disegnati in un'unica immagine senza collegamenti HTML. Il modulo non può ricostruire contenuti e collegamenti che il server non ha fornito. L'accesso completo a quei contenuti dipende dalla risposta del sito e dalla sessione di accesso.
