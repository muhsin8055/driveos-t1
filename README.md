# DriveOS T1

Custom Android launcher for the **Jetour T1** head unit (TOUR OS 2.0, Snapdragon 8155).
Built so ADB-installed apps (which don't appear in the stock Jetour menu) have a proper home screen.

![DriveOS home](docs/preview-home-green.png)

## Design
- Option A "Green minimal" (owner-approved 2026-12-28): near-black background, green `#56DE8A`, Poppins, flat, no gradients/shadows.
- Home: clock/date/weather top bar, Navigation card, car centre with travel dua, Now Playing card, bottom dock.
- Dock includes a one-tap **"Jetour Home"** button that opens the stock Jetour launcher; the car's house/Home button returns to DriveOS.
- Screens: Home (`MainActivity`), App drawer (`AppDrawerActivity`), Car Care (`CarCareActivity`), Settings (`SettingsActivity`), shared UI helpers in `Ui.java`, media listener service for Now Playing.

## Status (2026-12-28)
- Launcher APK builds and is signed (v2/v3 verified). **Not yet installed in the car** — blocked on cable (see below).
- Owner's car: grey 2025 Jetour T1 Luxury AWD, green interior, GCC spec.
- Wanted apps: Instagram, TikTok, Facebook (standalone, no Google services needed) first; YouTube / YouTube Music / Play Store later via microG/GBox (head unit has no Google services from factory). Facebook was skipped for the first install session.

## Enabling ADB on the T1 (verified in-car 2026-12-28)
1. Plug the USB cable in **before** enabling ADB.
2. Car screen Phone app, dial `*#20241130#*` (note the final `*` — without it the phone treats it as an MMI code).
3. Scroll to **加密设置** (above CPAA) → tap **进入加密设置**.
4. Password = today's date `YYYYMMDD` → **确认** (Confirm).
5. Turn **ADB模式** ON (single toggle, top right).
6. Every unplug/reconnect requires toggling ADB OFF then ON again.
- Engineering menu is Chinese-only on this car (Language menu has no other option). CPAA menu: CP=CarPlay, AA=Android Auto, HICAR=Huawei HiCar. Don't touch AVM标定数据 (360° calibration), CAN测试, 升级, 仪表参数.
- **WiFi ADB does not work**: car on phone hotspot (ping OK) but port 5555 timed out — ADB is USB-only on this firmware.

## Cable — important lesson
- The T1 needs a **USB-A to USB-A male-to-male data cable** into the car's top data port (USB-symbol icon; bottom port has a video/media icon, the other panel's USB-A/Type-C are charging-only).
- USB-A→USB-C and USB-C→USB-C cables were both tried 2026-12-28: Mac detected nothing. A-to-C direction does not work for head-unit ADB.
- For a MacBook (USB-C only): A-A cable + USB-C hub/adapter with a USB-A port on the Mac side.

## Build
- `app/build-manual.sh` builds the APK manually (aapt2/d8/apksigner) without a full Gradle sync; `app/build.gradle` also present.
- Package: `com.musifolio.driveost1`.

## Install (Mac)
See `mac-install-kit/`:
- `install-driveos.command` — waits for the car over USB, installs DriveOS, launches it, tries to set it as home app. If stock home still shows: press Home → DriveOS T1 → Always.
- `install-apps.command` — installs every APK in `mac-install-kit/apps/` (Facebook bundle goes in `apps/facebook/` as extracted split APKs, installed with `install-multiple`). Third-party APKs are **not** in this repo; download arm64-v8a builds from APKMirror.
- `uninstall-driveos.command` — removes DriveOS.
- macOS Gatekeeper will block the `.command` files first time: System Settings → Privacy & Security → Open Anyway.

## Open questions / next steps
1. Get A-A cable + USB-C hub, complete first install, verify Jetour Home switching.
2. Check via ADB whether a DVR/recorder app exists (mirror USB port is officially "Car Recorder USB Port", but GCC-spec dash-cam recording is often disabled; untested).
3. Instagram/TikTok install + login test; then microG route for YouTube/YT Music.
4. Car centre image: owner wants his exact grey T1 (front view, green interior, transparent background) — colour/originality still being refined, parked.
5. Wiper maintenance mode / accessory mode hidden features unverified on this trim.

## Notes
- No secrets in this repo. Debug keystore and built APKs are gitignored; generate your own keystore for local builds.
- Jetour system updates may remove ADB-installed apps.
