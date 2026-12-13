# Compilare le personalizzazioni

## Requisiti

- Docker con container Linux.
- APK base Essenziale [v52 dalla release precedente](https://github.com/XavierCastellanza/essenziale/releases/tag/v52).
- Per produrre un APK installabile: una propria chiave PKCS12 e un file locale contenente la password. Le chiavi dell'autore non sono pubblicate.

La build compila gli helper delle impostazioni e il caricatore BurnWalls; conserva il resto della base APK. Non compila Chromium da sorgente.

## Procedura

Nella radice del repository creare `input/`, copiarvi la base come `input/essenziale-v52.apk`, poi:

```sh
docker build -t essenziale-builder -f Dockerfile .
docker run --rm -v "${PWD}:/workspace" essenziale-builder \
  python3 build.py --base input/essenziale-v52.apk --base-version 52 --version 53
```

Questo genera `dist/Essenziale-v53-unsigned.apk` e `dist/Essenziale-v53-aligned.apk`. Il secondo è allineato, ma non ancora firmato/installabile.

Esempio con firma, dopo aver collocato i propri file in `input/`:

```sh
docker run --rm -v "${PWD}:/workspace" essenziale-builder \
  python3 build.py --base input/essenziale-v52.apk --base-version 52 --version 53 \
  --keystore input/signing.p12 --alias essenziale --ks-pass-file input/signing-password.txt
```

L'output firmato è `dist/Essenziale-v53.apk`, accompagnato dal checksum SHA-256. `apksigner verify` viene eseguito automaticamente. Lo script non crea chiavi e non reinstalla l'app sul telefono.

In PowerShell eseguire i comandi su una riga, omettendo le continuazioni `\`; il mount `"${PWD}:/workspace"` è utilizzabile anche in PowerShell.

## Modificare BurnWalls

Modificare i file in `background.js`, `content.js`, `popup.*`, `manifest.json`. La build genera automaticamente il Java contenente i cinque asset, lo compila e aggiorna sia il caricatore sia `assets/robeware/` nell'APK. Non modificare manualmente stringhe base64.

## Vincoli della base

Lo script verifica le classi attese durante il merge e preserva tutti i file APK non modificati. Il manifest binario viene aggiornato senza ricostruire risorse: numero della versione base e di quella di destinazione devono avere lo stesso numero di cifre (per esempio 50 e 51). Per passare da 99 a 100 occorre un aggiornamento dello string pool del manifest.

La base deve essere la build Essenziale indicata, non Chrome o un APK Android arbitrario. I nomi obfuscati e i simboli delle risorse dipendono dalla base.
