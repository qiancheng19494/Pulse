#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/.."
export JAVA_HOME="${JAVA_HOME:-/Applications/Android Studio.app/Contents/jbr/Contents/Home}"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
BT="$SDK/build-tools/${BUILD_TOOLS:-36.0.0}"
JAR="$SDK/platforms/${PLATFORM:-android-37.0}/android.jar"
mkdir -p build
for brand in galaxy oppo; do
 d=$(mktemp -d build/wrist.XXXXXXXX)
 mkdir -p "$d"/{classes,dex}
 sed "s/BRAND/$brand/g" watch/AndroidManifest.xml >"$d/AndroidManifest.xml"
 "$BT/aapt2" compile app/src/main/res/drawable/pulse.xml -o "$d/"
 "$BT/aapt2" link --manifest "$d/AndroidManifest.xml" --min-sdk-version 26 --target-sdk-version 34 --version-code 4 --version-name 10.0.0-beta1 -o "$d/app.apk" -I "$JAR" "$d"/*.flat
 javac --release 8 -Xlint:-options -encoding UTF-8 -cp "$JAR" -d "$d/classes" app/src/main/java/fit/pulse/SetLink.java watch/common/*.java watch/"$brand"/*.java
 "$BT/d8" --lib "$JAR" --min-api 26 --output "$d/dex" "$d"/classes/fit/pulse/*.class "$d"/classes/fit/pulse/wrist/*.class
 (cd "$d/dex";zip -q ../app.apk classes.dex)
 "$BT/zipalign" -f 4 "$d/app.apk" "$d/aligned.apk"
 apk="build/Pulse-$brand-10.0.0.apk"
 "$BT/apksigner" sign --ks "${PULSE_KEY:-.signing/pulse.p12}" --ks-pass "file:${PULSE_PASS_FILE:-.signing/pass}" --out "$apk" "$d/aligned.apk"
 "$BT/apksigner" verify --verbose "$apk"
done
