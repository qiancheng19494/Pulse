#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
node tests/reload42.cjs
node tests/auth92.cjs
node tests/beta100.cjs
python3 -B server/test_api.py
python3 -B server/test_upgrade.py
python3 -B server/test_six.py
python3 -B server/test_mail.py
python3 -B tests/download.py
JDK="${JAVA_HOME:-/Applications/Android Studio.app/Contents/jbr/Contents/Home}"
if [[ -x "$JDK/bin/javac" ]]; then export PATH="$JDK/bin:$PATH"; fi
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT
javac -d "$classes" app/src/main/java/fit/pulse/RestCommand.java tests/RestCommandTest.java
java -ea -cp "$classes" fit.pulse.RestCommandTest

javac -d "$classes" watch/common/SetCode.java tests/SetCodeTest.java
java -ea -cp "$classes" SetCodeTest > "$classes/codes.txt"
PULSE_WRIST_FIXTURES="$classes/codes.txt" node tests/run.cjs
