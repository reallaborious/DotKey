#!/bin/bash
set -euo pipefail
export CLASSPATH="${CLASSPATH:-/usr/share/java/*}"
mkdir -p build
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
aapt package -f -M AndroidManifest.xml -S res -I "${FRAMEWORK:-/usr/share/android-framework-res/framework-res.apk}" -F "$tmp/base.apk"
java org.jf.smali.Main assemble --api 28 src -o "$tmp/classes.dex"
(cd "$tmp" && zip -q base.apk classes.dex)
export PASS=$(od -An -N24 -tx1 /dev/urandom | tr -d ' \n')
keytool -genkeypair -alias test -keystore "$tmp/test.p12" -storepass:env PASS -keyalg RSA -keysize 2048 -validity 3650 -dname "CN=Dot Key local test"
java com.android.apksigner.ApkSignerTool sign --ks "$tmp/test.p12" --ks-pass env:PASS --out build/DotKey.apk "$tmp/base.apk"
bash test.sh
