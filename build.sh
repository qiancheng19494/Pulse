#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
export JAVA_HOME="${JAVA_HOME:-/Applications/Android Studio.app/Contents/jbr/Contents/Home}"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
BT="$SDK/build-tools/${BUILD_TOOLS:-36.0.0}"
JAR="$SDK/platforms/${PLATFORM:-android-37.0}/android.jar"
SRC=app/src/main
mkdir -p build
OUT=$(mktemp -d build/tmp.XXXXXXXX)
mkdir -p "$OUT"/{dex,classes}
sed 's/<manifest /<manifest package="fit.pulse" /' "$SRC/AndroidManifest.xml" > "$OUT/AndroidManifest.xml"
"$BT/aapt2" compile --dir "$SRC/res" -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/app.apk" -I "$JAR" --manifest "$OUT/AndroidManifest.xml" --min-sdk-version 26 --target-sdk-version 34 --version-code 33 --version-name 10.0.0-beta1 -A "$SRC/assets" "$OUT/res.zip"
javac -encoding UTF-8 -Xlint:-options --release 8 -cp "$JAR" -d "$OUT/classes" "$SRC/java/fit/pulse/"*.java
KOTLIN="${KOTLIN_HOME:-/Applications/Android Studio.app/Contents/plugins/Kotlin/kotlinc}"
"$KOTLIN/bin/kotlinc" app/src/compact/java/fit/pulse/*.kt -classpath "$JAR:$OUT/classes" -language-version 2.2 -jvm-target 1.8 -Xno-param-assertions -Xno-call-assertions -Xno-receiver-assertions -d "$OUT/classes"
if javap -c -classpath "$OUT/classes" fit.pulse.RestScreen fit.pulse.SetScreen | grep -q 'kotlin/'; then echo 'Unexpected Kotlin runtime dependency'; exit 1; fi
"$BT/d8" --lib "$JAR" --min-api 26 --output "$OUT/dex" "$OUT/classes/fit/pulse/"*.class
(cd "$OUT/dex"; zip -q ../app.apk classes.dex)
"$BT/zipalign" -f 4 "$OUT/app.apk" "$OUT/aligned.apk"
KEY="${PULSE_KEY:-.signing/pulse.p12}"
PASSFILE="${PULSE_PASS_FILE:-.signing/pass}"
if [ ! -s "$KEY" ] || [ ! -s "$PASSFILE" ]; then
 echo "Set PULSE_KEY and PULSE_PASS_FILE to your signing keystore and password file." >&2
 exit 1
fi
"$BT/apksigner" sign --ks "$KEY" --ks-pass "file:$PASSFILE" --out build/Pulse.apk "$OUT/aligned.apk"
"$BT/apksigner" verify --verbose build/Pulse.apk
"$BT/aapt2" dump badging build/Pulse.apk | head -15
