#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
TOOLS="$HOME/workspace/tools/android-build"
export JAVA_HOME="$TOOLS/jdk"
export PATH="$JAVA_HOME/bin:$PATH"
BT="$TOOLS/sdk/build-tools/android-14"
ANDROID_JAR="$TOOLS/sdk/platforms/android-34/android.jar"
OUT="build"
rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex" "$OUT/apk/lib/arm64-v8a" "$OUT/apk/lib/armeabi-v7a"

# Library WireGuard resmi (Apache-2.0) dari AAR
mkdir -p "$OUT/tunnel"
unzip -oq app/libs/tunnel.aar -d "$OUT/tunnel"
cp "$OUT/tunnel/jni/arm64-v8a/"*.so "$OUT/apk/lib/arm64-v8a/"
cp "$OUT/tunnel/jni/armeabi-v7a/"*.so "$OUT/apk/lib/armeabi-v7a/"

# Library AndroidX WebKit (Apache-2.0) untuk profil WebView dinamis tanpa batas
for aar in webkit-1.12.1 annotation-experimental-1.4.1 core-1.1.0; do
  mkdir -p "$OUT/$aar"
  unzip -oq "app/libs/$aar.aar" -d "$OUT/$aar"
done

# Resources + manifest
"$BT/aapt2" compile --dir app/src/main/res -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/base.apk" -I "$ANDROID_JAR" \
  --manifest app/src/main/AndroidManifest.xml \
  --java "$OUT/gen" "$OUT/res.zip"

# Compile Java
find app/src/main/java "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 17 -target 17 \
  -cp "$ANDROID_JAR:$OUT/tunnel/classes.jar:app/libs/annotation.jar:$OUT/webkit-1.12.1/classes.jar:$OUT/annotation-experimental-1.4.1/classes.jar:$OUT/core-1.1.0/classes.jar" \
  -d "$OUT/classes" @"$OUT/sources.txt"

# Dex
"$BT/d8" --lib "$ANDROID_JAR" --min-api 28 --output "$OUT/dex" \
  $(find "$OUT/classes" -name '*.class') "$OUT/tunnel/classes.jar" app/libs/annotation.jar "$OUT/webkit-1.12.1/classes.jar" "$OUT/annotation-experimental-1.4.1/classes.jar" "$OUT/core-1.1.0/classes.jar"

# Gabung APK
cp "$OUT/base.apk" "$OUT/unsigned.apk"
cd "$OUT/dex" && zip -q ../unsigned.apk classes.dex && cd ../..
cd "$OUT/apk" && zip -q -r ../unsigned.apk lib && cd ../..
"$BT/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

# Keystore privat (password acak disimpan lokal, tidak ditampilkan)
mkdir -p private
chmod 700 private
if [ ! -f private/release.keystore ]; then
  PASS=$(head -c 32 /dev/urandom | base64 | tr -d '\n')
  printf '%s' "$PASS" > private/keystore-password.txt
  chmod 600 private/keystore-password.txt
  "$JAVA_HOME/bin/keytool" -genkeypair -keystore private/release.keystore \
    -alias bran -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$PASS" -keypass "$PASS" \
    -dname "CN=Bran SatuAkun, O=Bran, C=ID" >/dev/null 2>&1
fi
PASS=$(cat private/keystore-password.txt)
mkdir -p "$HOME/workspace/your_files"
"$BT/apksigner" sign --ks private/release.keystore \
  --ks-pass "pass:$PASS" --key-pass "pass:$PASS" \
  --out "$HOME/workspace/your_files/bran-satuakun-v37.apk" "$OUT/aligned.apk"
echo "BUILD OK"
ls -lh "$HOME/workspace/your_files/bran-satuakun-v37.apk"
sha256sum "$HOME/workspace/your_files/bran-satuakun-v37.apk"
