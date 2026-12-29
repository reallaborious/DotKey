#!/bin/bash
set -eu
cd "${TOOLS:-build}"
if [ ! -f platform.zip ]; then curl -fsSL https://dl.google.com/android/repository/platform-28_r06.zip -o platform.zip; fi
if [ ! -f r8.jar ]; then curl -fsSL https://storage.googleapis.com/r8-releases/raw/8.3.37/r8.jar -o r8.jar; fi
echo '8452dbbf9668a428abb243c4f02a943b7aa83af3cca627629a15c4c09f28e7bd  platform.zip
900dfbc649519969fc5a4c7520d6b7355338e565fa1249874e0190b8d61b1199  r8.jar' | sha256sum -c -
unzip -p platform.zip android-9/android.jar > android.jar
