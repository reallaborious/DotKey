#!/bin/bash
# Run after installation with one unlocked USB-debugging phone attached.
set -eu
adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -p local.vlad.dotkey
echo 'Check the phone for your existing Dot and known messages. Launch success alone cannot confirm that.'
