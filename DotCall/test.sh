#!/bin/bash
set -euo pipefail
export CLASSPATH="${CLASSPATH:-/usr/share/java/*}"
apk=build/DotCall.apk
java com.android.apksigner.ApkSignerTool verify --min-sdk-version 28 --verbose --print-certs "$apk"
info=$(aapt dump badging "$apk")
grep -F "sdkVersion:'28'" <<<"$info"
grep -F "launchable-activity: name='local.vlad.dotcall.Launch'" <<<"$info"
if grep -q 'uses-permission' <<<"$info"; then exit 1; fi
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
java org.jf.baksmali.Main disassemble --api 28 "$apk" -o "$tmp"
file="$tmp/local/vlad/dotcall/Launch.smali"
for token in 'https://chatgpt.com/dots' 'android.intent.action.VIEW' 'setPackage('  'onCreate(' 'com.openai.chatgpt' 'getLaunchIntentForPackage(' 'startActivity(' 'Toast;->show(' 'finish('; do grep -Fq "$token" "$file"; done
grep -Fq "performAction(" "$tmp/local/vlad/dotcall/CallService.smali"
aapt dump xmltree "$apk" res/xml/service.xml | grep -F com.openai.chatgpt
sha256sum "$apk"
