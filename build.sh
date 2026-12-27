#!/usr/bin/env bash
# Build DebugUSBTile.apk senza Gradle (aapt2 + javac + d8 + zipalign + apksigner)
set -euo pipefail
cd "$(dirname "$0")"

SDK="${ANDROID_SDK:-/mnt/d/android-studio-sdk}"
BUILD_TOOLS="${BUILD_TOOLS:-$SDK/build-tools/35.0.1}"
PLATFORM_JAR="${PLATFORM_JAR:-$SDK/platforms/android-35/android.jar}"
JAVA_BIN="${JAVA_BIN:-/mnt/c/Program Files/Microsoft/jdk-17.0.14.7-hotspot/bin}"
KEYSTORE="${KEYSTORE:-adbtile.keystore}"
KS_PASS="${KS_PASS:-android}"
KEY_ALIAS="${KEY_ALIAS:-adbtile}"

wd() { wslpath -w "$1"; }

rm -rf build && mkdir -p build/classes build/dex build/gen

# 1. risorse
"$BUILD_TOOLS/aapt2.exe" compile --dir "$(wd res)" -o "$(wd build/compiled.zip)"
"$BUILD_TOOLS/aapt2.exe" link -o "$(wd build/unsigned.apk)" \
  --manifest "$(wd AndroidManifest.xml)" -I "$(wd "$PLATFORM_JAR")" \
  "$(wd build/compiled.zip)" --java "$(wd build/gen)"

# 2. java -> classi
cat > build/sources.txt <<EOF
$(wd build/gen/com/local/adbtile/R.java)
$(wd src/com/local/adbtile/AdbTileService.java)
$(wd src/com/local/adbtile/BootReceiver.java)
$(wd src/com/local/adbtile/RetryReceiver.java)
$(wd src/com/local/adbtile/MainActivity.java)
EOF
"$JAVA_BIN/javac.exe" -source 8 -target 8 -Xlint:-options \
  -bootclasspath "$(wd "$PLATFORM_JAR")" -d "$(wd build/classes)" \
  "@$(wd build/sources.txt)"
"$JAVA_BIN/jar.exe" cf "$(wd build/classes.jar)" -C "$(wd build/classes)" .

# 3. dex (d8.e' un .bat: lo invoco tramite un .bat temporaneo)
cat > build/d8.bat <<EOF
@"$(wd "$BUILD_TOOLS/d8.bat")" --min-api 24 --lib "$(wd "$PLATFORM_JAR")" --output "$(wd build/dex)" "$(wd build/classes.jar)"
EOF
cmd.exe /c "$(wd build/d8.bat)"

# 4. impacchetto
python3 - <<'PYEOF'
import zipfile, shutil
shutil.copy('build/unsigned.apk', 'build/app-unaligned.apk')
with zipfile.ZipFile('build/app-unaligned.apk', 'a') as z:
    z.write('build/dex/classes.dex', 'classes.dex')
PYEOF
"$BUILD_TOOLS/zipalign.exe" -f 4 "$(wd build/app-unaligned.apk)" "$(wd build/app-aligned.apk)"

# 5. firma
if [ ! -f "$KEYSTORE" ]; then
  "$JAVA_BIN/keytool.exe" -genkeypair -keystore "$(wd "$KEYSTORE")" \
    -storepass "$KS_PASS" -keypass "$KS_PASS" -alias "$KEY_ALIAS" \
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=adbtile"
fi
cat > build/sign.bat <<EOF
@"$(wd "$BUILD_TOOLS/apksigner.bat")" sign --ks "$(wd "$KEYSTORE")" --ks-pass "pass:$KS_PASS" --key-pass "pass:$KS_PASS" --v1-signing-enabled true --v2-signing-enabled true --out "$(wd DebugUSBTile.apk)" "$(wd build/app-aligned.apk)"
EOF
cmd.exe /c "$(wd build/sign.bat)"

echo "OK -> DebugUSBTile.apk"
