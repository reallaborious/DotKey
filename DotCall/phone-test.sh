#!/bin/bash
# Run after installation with one unlocked USB-debugging phone attached.
set -eu
adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -p local.vlad.dotcall
echo 'Check the phone for the expected Dot call. This can activate the microphone. Launch success alone cannot confirm that.'
