# Debug USB Tile

Piccola app Android (senza root) con una **tile nel pannello rapido** per attivare/disattivare il Debug USB, più un receiver che **riattiva il Debug USB al boot**.

Nata per un Redmi Note 8T (Xiaomi, MIUI 12.5 / Android 11) dove MIUI spegne il Debug USB a ogni riavvio.

## Cosa fa

- **Tile "Debug USB"** (Quick Settings): un tap accende/spegne `Settings.Global.ADB_ENABLED`. Va usata con schermo acceso e sbloccato.
- **BootReceiver**: su `BOOT_COMPLETED` imposta `adb_enabled=1` e riprova dopo 20s e 60s (`RetryReceiver` via `AlarmManager`) per contrastare il reset di MIUI durante il boot.
- **MainActivity**: mostra stato corrente e permesso, pulsante toggle e apertura pannello rapido.

## Requisiti

- Android 7.0+ (minSdk 24), testato su Android 11 / MIUI 12.5.
- Permesso `android.permission.WRITE_SECURE_SETTINGS` concesso via ADB (su MIUI serve attivare prima **Opzioni sviluppatore → Debug USB (impostazioni di sicurezza)**).
- Per compilare: Android SDK (build-tools 35.x, platform android-35) e JDK 17.

## Compilazione

Senza Gradle, con gli strumenti SDK (vedi `build.sh`, adattare `SDK`/`JAVA_BIN` se serve):

```bash
./build.sh
# produce DebugUSBTile.apk
```

## Installazione

```bash
adb install -r DebugUSBTile.apk
adb shell pm grant com.local.adbtile android.permission.WRITE_SECURE_SETTINGS
adb shell cmd statusbar add-tile com.local.adbtile/.AdbTileService
```

Su MIUI abilitare anche l'**avvio automatico** dell'app (impostazioni app → Avvio automatico) se il ripristino al boot non parte.

## Uso

- Pannello rapido → tile **Debug USB** (schermo sbloccato) per accendere/spegnere.
- Dopo un riavvio, il debug viene riattivato automaticamente entro ~1 minuto; in alternativa aprire l'app e premere il pulsante.

## Note

- Il permesso `WRITE_SECURE_SETTINGS` può essere concesso solo da ADB (o root): va rifatto dopo una disinstallazione.
- `adb reboot` funziona normalmente quando il device è online; se il debug è spento il device appare come MTP (`18d1:4ee1`) e ADB non è disponibile.
- Attenzione: con Debug USB attivo e chiavi ADB autorizzate, un PC autorizzato può controllare il dispositivo.
