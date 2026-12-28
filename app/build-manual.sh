#!/bin/bash
# Manual APK build (no Gradle daemon needed). Requires JDK17 + Android SDK.
set -e
cd "$(dirname "$0")"
export JAVA_HOME="${JAVA_HOME:-$HOME/workspace/tools/jdk17}"; export PATH="$JAVA_HOME/bin:$PATH"
SDK="${ANDROID_HOME:-$HOME/workspace/tools/android-sdk}"
BT="$SDK/build-tools/35.0.0"
AJAR="$SDK/platforms/android-35/android.jar"
OUT=build/manual
rm -rf "$OUT"; mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex"
echo "== aapt2 compile =="
"$BT/aapt2" compile --dir src/main/res -o "$OUT/res.zip"
echo "== aapt2 link =="
"$BT/aapt2" link -I "$AJAR" --manifest src/main/AndroidManifest.xml \
  --java "$OUT/gen" --rename-manifest-package com.musifolio.driveost1 --min-sdk-version 26 --target-sdk-version 35 \
  --version-code 1 --version-name 1.0 \
  -o "$OUT/unsigned.apk" "$OUT/res.zip"
echo "== javac =="
find src/main/java "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 17 -target 17 -cp "$AJAR" -d "$OUT/classes" @"$OUT/sources.txt"
echo "== d8 =="
"$BT/d8" --lib "$AJAR" --min-api 26 --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')
echo "== package =="
cp "$OUT/unsigned.apk" "$OUT/with-dex.apk"
(cd "$OUT/dex" && zip -q ../with-dex.apk classes.dex)
"$BT/zipalign" -f 4 "$OUT/with-dex.apk" "$OUT/aligned.apk"
if [ ! -f debug.keystore ]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -keystore debug.keystore -storepass android \
    -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=Musifolio,C=SA" >/dev/null 2>&1
fi
"$BT/apksigner" sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android \
  --out DriveOS-T1.apk "$OUT/aligned.apk"
"$BT/apksigner" verify --verbose DriveOS-T1.apk | head -5
ls -la DriveOS-T1.apk
