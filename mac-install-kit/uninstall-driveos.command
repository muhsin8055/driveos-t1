#!/bin/bash
# DriveOS T1 — uninstall from the car over USB (ADB)
set -u
cd "$(dirname "$0")"
PKG="com.musifolio.driveost1"

ADB=""
for c in "$(command -v adb 2>/dev/null)" \
         "$HOME/Library/Android/sdk/platform-tools/adb" \
         "/opt/homebrew/bin/adb" "/usr/local/bin/adb"; do
  if [ -n "$c" ] && [ -x "$c" ]; then ADB="$c"; break; fi
done
if [ -z "$ADB" ]; then
  echo "adb not found. Install: brew install --cask android-platform-tools"
  read -r -p "Press Enter to close..."
  exit 1
fi

echo "Plug the USB cable in, enable ADB in the car (dial *#20241130#,"
echo "date password YYYYMMDD, ADB toggle on), then wait..."
"$ADB" start-server >/dev/null 2>&1
"$ADB" wait-for-device
echo "Car detected. Uninstalling DriveOS T1..."
"$ADB" uninstall "$PKG"
echo
echo "If DriveOS was the home app, press Home in the car and pick the"
echo "original launcher. Nothing else on the car was changed."
read -r -p "Press Enter to close..."
