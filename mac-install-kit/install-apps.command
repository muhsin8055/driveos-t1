#!/bin/bash
# Install every APK in the apps/ folder onto the Jetour T1 via ADB.
cd "$(dirname "$0")"
if ! command -v adb >/dev/null 2>&1; then
  echo "adb not found. Install with: brew install android-platform-tools"
  read -p "Press Enter to close"; exit 1
fi
echo "Waiting for car... (ADB mode ON, cable plugged in)"
adb wait-for-device
shopt -s nullglob
apks=(apps/*.apk)
if [ ${#apks[@]} -eq 0 ]; then echo "No APKs in apps/ folder."; read -p "Press Enter"; exit 1; fi
for apk in "${apks[@]}"; do
  echo "Installing $apk ..."
  adb install -r "$apk" || echo "FAILED: $apk"
done
if [ -d apps/facebook ]; then
  echo "Installing Facebook (bundle) ..."
  adb install-multiple -r apps/facebook/*.apk || echo "FAILED: Facebook"
fi
echo "Done. Open DriveOS app drawer to see the apps."
read -p "Press Enter to close"
