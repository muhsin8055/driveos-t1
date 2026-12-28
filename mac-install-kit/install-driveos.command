#!/bin/bash
# DriveOS T1 — install from Mac over USB (ADB)
# Double-click this file in Finder. It waits for the car, installs
# DriveOS-T1.apk, launches it, and tries to set it as the home app.
set -u
cd "$(dirname "$0")"

PKG="com.musifolio.driveost1"
ACT="com.musifolio.driveost1/.MainActivity"
APK="DriveOS-T1.apk"

echo "==============================================="
echo " DriveOS T1 — Mac install kit"
echo "==============================================="
echo

# --- Find adb ---
ADB=""
for c in "$(command -v adb 2>/dev/null)" \
         "$HOME/Library/Android/sdk/platform-tools/adb" \
         "/opt/homebrew/bin/adb" "/usr/local/bin/adb"; do
  if [ -n "$c" ] && [ -x "$c" ]; then ADB="$c"; break; fi
done

if [ -z "$ADB" ]; then
  echo "adb was not found on this Mac."
  if command -v brew >/dev/null 2>&1; then
    echo "Installing Android platform-tools with Homebrew..."
    brew install --cask android-platform-tools
    ADB="$(command -v adb 2>/dev/null || echo /opt/homebrew/bin/adb)"
  fi
fi

if [ -z "$ADB" ] || [ ! -x "$ADB" ]; then
  echo
  echo "Please install adb first, then run this again:"
  echo "  brew install --cask android-platform-tools"
  echo "  (or install Android Studio, which includes it)"
  read -r -p "Press Enter to close..."
  exit 1
fi
echo "Using adb: $ADB"
echo

if [ ! -f "$APK" ]; then
  echo "ERROR: $APK is missing next to this script."
  read -r -p "Press Enter to close..."
  exit 1
fi

cat <<'STEPS'
In the car, before continuing:
  1. Plug the USB-A to USB-A DATA cable between the car and this Mac
     (plug it in BEFORE turning ADB on).
  2. Open the Phone app on the head unit and dial:  *#20241130#
  3. Open the encryption menu (Chinese: encryption settings),
     enter today's date as YYYYMMDD (e.g. 20261224).
  4. Turn ON the ADB toggle.
  5. If the car asks "Allow USB debugging?", accept it.

Waiting for the car to appear over USB... (Ctrl+C to stop)
STEPS
echo

"$ADB" start-server >/dev/null 2>&1
"$ADB" wait-for-device

echo "Car detected:"
"$ADB" devices
echo
echo "Head unit info:"
"$ADB" shell getprop ro.product.model
"$ADB" shell getprop ro.build.version.release
"$ADB" shell getprop ro.build.display.id
echo

echo "Installing DriveOS T1..."
if "$ADB" install -r "$APK"; then
  echo "Install: OK"
else
  echo "Install failed. Note the error above and send it to Sheru bhai."
  read -r -p "Press Enter to close..."
  exit 1
fi

echo
echo "Launching DriveOS T1 on the car screen..."
"$ADB" shell am start -n "$ACT" >/dev/null 2>&1 && echo "Launch sent." || echo "Launch command failed - open DriveOS from the car if it appears."

echo
echo "Trying to set DriveOS as the default home app..."
if "$ADB" shell cmd package set-home-activity "$ACT" 2>/dev/null; then
  echo "Home app set (if the car accepted it)."
else
  echo "Could not set home automatically."
  echo "On the car: press Home and choose DriveOS T1 -> Always,"
  echo "or Settings -> Apps -> Default apps -> Home app -> DriveOS T1."
fi

echo
echo "Done. Check the car screen - DriveOS should be showing."
echo "To undo later: run uninstall-driveos.command in this folder."
read -r -p "Press Enter to close..."
