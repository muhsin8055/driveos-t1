# DriveOS T1 — Android launcher for Muhsin's Jetour T1

Custom home-screen launcher for an Android car head unit. Dark luxury +
champagne gold, Poppins typography, Jetour T1 centre stage.
Package: `com.musifolio.driveost1` · v1.0 · min Android 8.0 (API 26) ·
target Android 15 (API 35) · APK ≈ 1.2 MB, no third-party libraries,
lightweight for low-RAM head units.

![Home preview](preview-home.png)
*Preview render of the home layout (not a device screenshot).*

## Install on the car stereo

1. Copy **DriveOS-T1.apk** to a USB stick (or send it to the unit any way
   you normally install APKs).
2. Plug the USB into the head unit, open the file manager, tap the APK.
3. If Android asks, allow **Install unknown apps** for the file manager,
   then install.
4. Press the **Home** button. Android asks which launcher to use —
   choose **DriveOS T1** and tap **Always**.
   (Or: Settings → Apps → Default apps → Home app → DriveOS T1.
   Inside DriveOS: Settings → Home app opens that screen directly.)
5. To go back to the stock launcher any time: Settings → Apps →
   Default apps → Home app → pick the original. Nothing is replaced or
   deleted; DriveOS T1 uninstalls like any app.

## What's inside (v1)

- **Home screen** — live clock/date, Riyadh label, Jetour T1 hero image,
  left Navigation card (tap → Google Maps / any maps app, centred on
  Riyadh), right Now Playing card, travel-dua card, bottom dock:
  Phone · Maps · Music · Car Care · Apps · Settings. Landscape,
  fullscreen immersive, Back does nothing on home (launcher behaviour).
- **Music card** — play/pause/next/previous work via media keys.
  Track title/artist + true play state appear after you grant
  notification access (DriveOS Settings → Music access → enable
  "DriveOS T1 media"). Tap the album art to open Spotify / YouTube
  Music / your music app.
- **Travel dua** — Arabic text on the card; play button speaks the dua
  with Arabic text-to-speech. Needs an Arabic TTS voice installed on
  the unit (system Settings → Language → Text-to-speech). If missing,
  the app says so instead of failing silently. Optional
  "dua on start" toggle in DriveOS Settings (off by default).
- **App drawer** — grid of all installed launchable apps, tap to open.
- **Car Care** — Oil Change, Tyre Rotation/Check, General Service
  reminders: pick a due date + optional odometer km; shows days left /
  overdue in colour. Stored locally on the unit only.
- **Settings** — dua-on-start toggle, accent colour (Gold / Teal /
  Violet), shortcuts to default-home, music access, Android settings.

## Permissions

None requested at install. The app declares no dangerous permissions.
Optional notification access (only if you enable it) is used solely to
read the currently playing track from the active media session; the
listener service reads no notifications and nothing leaves the unit.
No internet, no accounts, no tracking.

## Known limits (v1)

- Weather is a static "Riyadh · Clear" label — no live weather API yet.
- Navigation card is artwork + tap-to-open Maps; no embedded live map
  or turn-by-turn inside the launcher.
- Car image is a pre-rendered picture (by design — smooth on 1 GB RAM
  units), not a rotating 3D model. Colour is the concept's silver;
  send a photo of your T1 to swap in your exact car/colour/plate.
- Dua voice quality depends on the unit's Arabic TTS voice.
- Debug-signed APK (standard for personal sideloading). Not Play Store
  signed; updates must be signed with the same key in this folder
  (`debug.keystore`) to install over the top.
- Not yet tested on your actual head unit — first install is the test.
  If anything looks off (screen size/aspect), send a photo and it gets
  adjusted.

## Build from source

Gradle project included (`settings.gradle`, `build.gradle`, AGP 9.1.1).
In this VM the Gradle daemon could not run, so the shipped APK was built
with the SDK command-line tools instead — same result:

```sh
./build-manual.sh   # aapt2 → javac → d8 → zipalign → apksigner
```

Requires JDK 17 + Android SDK (platform 35, build-tools 35).
