# Sticky Overlay - Come ottenere l'APK usando solo lo smartphone

Questo pacchetto contiene il codice dell'app. Per trasformarlo nel file installabile `.apk`, usa GitHub Actions.

## Parte 1 - Carica il progetto su GitHub

1. Dal telefono crea/accedi a un account GitHub.
2. Vai su GitHub e crea un nuovo repository chiamato `sticky-overlay`.
3. Scegli **Public** o **Private**.
4. Carica tutti i file e le cartelle contenuti in questo ZIP.
   - Importante: devono esserci anche la cartella `app`, il file `settings.gradle`, il file `build.gradle` e la cartella nascosta `.github`.

## Parte 2 - Avvia la compilazione APK

1. Apri il repository su GitHub.
2. Tocca la scheda **Actions**.
3. Scegli **Build Android APK**.
4. Tocca **Run workflow**.
5. Attendi che finisca con spunta verde.

## Parte 3 - Scarica l'APK

1. Entra nell'esecuzione completata.
2. Scorri fino ad **Artifacts**.
3. Scarica `StickyOverlay-debug-apk`.
4. Dentro troverai `app-debug.apk`.
5. Rinominalo, se vuoi, in `StickyOverlay.apk`.

## Parte 4 - Installa sul telefono

1. Apri il file `StickyOverlay.apk`.
2. Android potrebbe chiederti di consentire installazioni da browser/file manager: consenti.
3. Apri l'app.
4. Premi **Concedi permesso overlay**.
5. Attiva il permesso **Mostra sopra altre app**.
6. Torna nell'app e premi **Avvia post-it**.

## Nota importante

Questo APK è una versione test/debug. Va bene per provarla sul tuo telefono, ma per venderla sul Play Store servirà una versione firmata `release`, una scheda Play Console, icone, privacy policy e controlli sui permessi.
