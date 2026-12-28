# DriveOS T1 — Mac install kit

Install your DriveOS launcher onto the Jetour T1 head unit from your Mac,
over USB. No Garage Tool bundle, no paid advanced mode, nothing else
installed on the car.

## You need

- MacBook (Chrome not needed for this route)
- **USB-A to USB-C data cable (A in car, C in Mac)** — data, not charging-only. This is the
  number one reason connections fail.
- This folder unzipped on the Mac (keep the files together)

## Steps

1. Sit in the car, head unit on. Plug the USB cable between the car
   (data USB port) and the Mac **before** enabling ADB.
2. On the head unit, open the **Phone** app and dial `*#20241130#*`.
   A hidden menu opens (Chinese).
3. Open the encryption menu （加密设置， above the CPAA option), tap to
   enter, and type **today's date as YYYYMMDD** — e.g. `20261224`.
   The password follows the head unit's date, so if the car date is
   wrong, use the car's date.
4. Turn **ON** the ADB toggle (ADB模式）.
5. On the Mac, double-click **install-driveos.command**.
   - First run may need adb: the script installs it via Homebrew if
     available, otherwise it tells you the one command to run.
   - If macOS blocks the script: right-click it → Open → Open.
6. If the car asks **"Allow USB debugging?"**, accept.
7. The script installs DriveOS, launches it, and tries to set it as
   the home app. If the car still shows the stock home, press **Home**
   and choose **DriveOS T1 → Always** (or Settings → Apps → Default
   apps → Home app).

Note: installed apps do not appear in the T1's official menu — that is
normal. DriveOS is the launcher, so once it is home, its app drawer
shows everything installed.

## If it won't connect

- Cable first: try another USB-A↔USB-A data cable and another port.
- Turn ADB off and back on **with the cable already plugged in**.
  Every unplug/reconnect needs ADB toggled off → on again.
- Check the date password matches the head unit's displayed date.
- Send Sheru bhai a photo of the car screen + the script output.

## Undo

Double-click **uninstall-driveos.command** with the car connected the
same way. Then press Home in the car and pick the original launcher.
DriveOS changes nothing else; no flashing, no root.

## Honest notes

- The T1 ADB method is corroborated by two independent sources
  (Garage Tool's T1 page, flagged as new/forum-sourced, and a Qatar
  T1 launcher guide for the international version), but firmware and
  market differences are possible. Your Saudi-spec car is the test.
- Third-party app installation can affect warranty terms — your call.
- DriveOS v1 limits: static weather label, Maps opens externally,
  silver concept car image, dua voice depends on the unit's Arabic TTS.
