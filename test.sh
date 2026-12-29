#!/bin/bash
set -euo pipefail
export CLASSPATH="${CLASSPATH:-/usr/share/java/*}"
apk=build/DotKey.apk
java com.android.apksigner.ApkSignerTool verify --min-sdk-version 28 --verbose --print-certs "$apk"
info=$(aapt dump badging "$apk")
grep -F "sdkVersion:'28'" <<<"$info"
grep -F "launchable-activity: name='local.vlad.dotkey.Launch'" <<<"$info"
if grep -q 'uses-permission' <<<"$info"; then exit 1; fi
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
java org.jf.baksmali.Main disassemble --api 28 "$apk" -o "$tmp"
file="$tmp/local/vlad/dotkey/Launch.smali"
for token in 'https://chatgpt.com/dots' 'android.intent.action.VIEW' 'setPackage('  'onCreate(' 'com.openai.chatgpt' 'getLaunchIntentForPackage(' 'if-eqz' 'startActivity(' 'Toast;->show(' 'finish('; do grep -Fq "$token" "$file"; done
sha256sum "$apk"
