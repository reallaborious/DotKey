#!/bin/bash
set -euo pipefail
export CLASSPATH="${CLASSPATH:-/usr/share/java/*}"
mkdir -p build
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
aapt package -f -M AndroidManifest.xml -S res -I "${FRAMEWORK:-/usr/share/android-framework-res/framework-res.apk}" -F "$tmp/base.apk"
bash deps.sh
tools=${TOOLS:-build}
javac --release 8 -cp "$tools/android.jar" -d "$tmp/classes" src/*.java
javac --release 8 -cp "$tmp/classes" -d "$tmp/tests" tests/GateTest.java
java -ea -cp "$tmp/classes:$tmp/tests" local.vlad.dotcall.GateTest
python3 tests/sim.py "$tmp/fakes"
javac --release 8 -cp "$tmp/classes" -d "$tmp/tests" $(find "$tmp/fakes" -name "*.java") tests/LaunchTest.java
java -ea -cp "$tmp/tests:$tmp/classes" local.vlad.dotcall.LaunchTest
java -cp "$tools/r8.jar" com.android.tools.r8.D8 --min-api 28 --lib "$tools/android.jar" --output "$tmp" "$tmp"/classes/local/vlad/dotcall/*.class
(cd "$tmp" && zip -q base.apk classes.dex)
export PASS=$(od -An -N24 -tx1 /dev/urandom | tr -d ' \n')
keytool -genkeypair -alias test -keystore "$tmp/test.p12" -storepass:env PASS -keyalg RSA -keysize 2048 -validity 3650 -dname "CN=Dot Call local test"
java com.android.apksigner.ApkSignerTool sign --ks "$tmp/test.p12" --ks-pass env:PASS --out build/DotCall.apk "$tmp/base.apk"
bash test.sh
