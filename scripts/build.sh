#!/usr/bin/env bash
# Builds a debug-signed APK without Gradle, using the Debian/Ubuntu packages:
#   apt install default-jdk aapt dalvik-exchange zipalign apksigner android-sdk-platform-23
# Output: build/cli/retro-frame.apk
set -euo pipefail
cd "$(dirname "$0")/.."

JAR=${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}
SRC=app/src/main
OUT=build/cli
rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/classes"

# app/build.gradle is the single source of truth for package and version.
value() { sed -n "s/^ *$1 '\{0,1\}\([^' ]*\)'\{0,1\}.*/\1/p" app/build.gradle | head -1; }
sed "s/<manifest /<manifest package=\"$(value applicationId)\" android:versionCode=\"$(value versionCode)\" android:versionName=\"$(value versionName)\" /; s/ *android:exported=\"true\"//" \
    "$SRC/AndroidManifest.xml" > "$OUT/AndroidManifest.xml"
sed -i "s/<application/<uses-sdk android:minSdkVersion=\"$(value minSdk)\" android:targetSdkVersion=\"$(value targetSdk)\"\/>\n    <application/" \
    "$OUT/AndroidManifest.xml"

aapt package -f -m -M "$OUT/AndroidManifest.xml" -S "$SRC/res" -I "$JAR" -J "$OUT/gen" -F "$OUT/unsigned.apk"
javac -nowarn -source 8 -target 8 -bootclasspath "$JAR" -d "$OUT/classes" \
    $(find "$SRC/java" "$OUT/gen" -name '*.java')
dalvik-exchange --dex --output="$OUT/classes.dex" "$OUT/classes"
(cd "$OUT" && aapt add unsigned.apk classes.dex > /dev/null)
zipalign -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

# Local debug key; it is ignored by git and must never be committed.
KEY=${KEYSTORE:-debug.keystore}
PASS=${KEYSTORE_PASSWORD:-android}
[ -f "$KEY" ] || keytool -genkeypair -keystore "$KEY" -storepass "$PASS" -keypass "$PASS" \
    -alias debug -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Debug"
apksigner sign --ks "$KEY" --ks-pass "pass:$PASS" --out "$OUT/retro-frame.apk" "$OUT/aligned.apk"
apksigner verify "$OUT/retro-frame.apk"
echo "Built $OUT/retro-frame.apk"
