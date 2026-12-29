# Dot Key for Android 9 and later

## Dot Call 2.0 · optional companion

[Download installer ZIP](https://raw.githubusercontent.com/reallaborious/DotKey/main/downloads/DotCall-install.zip) · [Direct APK](https://raw.githubusercontent.com/reallaborious/DotKey/main/downloads/DotCall.apk) · [Setup and source](DotCall/) · [Standalone source ZIP](https://raw.githubusercontent.com/reallaborious/DotKey/main/downloads/DotCall-source.zip)

Open the ZIP in Samsung My Files, extract it, and tap DotCall.apk. Keep the original Dot Key for silent launches. Dot Call uses optional Accessibility access to try one tap on the phone icon when your chosen Dot name matches. This grants broad screen access and can activate ChatGPT’s microphone when launched. Automatic calling still needs phone testing. The companion workflow under DotCall/.github is inactive in this repository. The root workflow builds Dot Key only.

## Dot Key 1.0 · open without calling

**[Download Dot Key 1.0 test APK](https://raw.githubusercontent.com/reallaborious/DotKey/main/downloads/DotKey.apk)** · [SHA-256](downloads/SHA256SUMS)

A personal test launcher for the Samsung Galaxy XCover 4 SM-G390F. No permissions, account data, private APIs, background services or accessibility controls. Requires the [official ChatGPT app](https://play.google.com/store/apps/details?id=com.openai.chatgpt) installed in the same Android profile, signed into the correct account with Dot available.

## Try without installing anything

In ChatGPT, open your Dot and look in its profile or app settings for an option to open ChatGPT directly into Dot. If available, enable it. Try opening ChatGPT both after closing it and from another conversation. If both work, assign ChatGPT itself to the key. Long-press the ChatGPT icon to check for a Dot shortcut on your version. If offered, try dragging it to Home.

[OpenAI's update](https://community.openai.com/t/dots-received-another-round-of-updates/1405896) describes opening directly into Dot. The [mobile guide](https://help.openai.com/en/articles/20001530-getting-started-with-your-dot) documents the Dot tab or Dots sidebar and excludes mobile web. I could not verify a universal pinned shortcut or supported per-conversation Android link. [Talk to Dot](https://github.com/looizao/talk-to-dot) uses accessibility automation. [Key Mapper](https://f-droid.org/packages/io.github.sds100.keymapper/) can send intents but XCover key support is uncertain. Samsung already maps apps.

## What this APK tries

The launcher sends ACTION_VIEW for https://chatgpt.com/dots exclusively to com.openai.chatgpt in a new task, following a [published Android test](https://zenn.dev/0kdynnkw/articles/aa4e259e740ace?locale=en). This is an experimental route. ChatGPT selects the destination. No thread ID is supplied. If Android rejects the intent, the launcher tries ChatGPT's regular launch intent. If unavailable, a message appears. If ChatGPT accepts the link but shows Home, a different chat or a picker, select your Dot manually. Dot Key cannot inspect the screen or detect that outcome. It never asks a browser to handle the URL or requests a call.

## Install and check

1. First confirm that the existing Dot opens manually in ChatGPT. Check a known prior message.
2. Open the supplied APK from My Files. If prompted, allow installation from that source temporarily and turn it off afterwards. Keep Play Protect enabled. No Android permissions are needed by Dot Key.
3. Remove ChatGPT from Recents, then tap Dot Key in Apps. Confirm the same Dot name and previous message. Repeat after leaving an ordinary ChatGPT chat via Home. A generic screen is a failed direct launch.
4. Open Settings → Advanced features → XCover key, choose the short or long press and select Dot Key. Test both scenarios again on the unlocked phone. Labels can vary. [Samsung manual](https://www.three.ie/web/uploads/PSPDF/Samsung_Galaxy_XCover4.pdf#page=108). For a Home icon, long-press Dot Key in Apps and drag it to Home.
5. Optional with ADB already set up, run bash phone-test.sh for the launcher entry. To isolate the link, run this separately.

    adb shell am start -W -a android.intent.action.VIEW -d https://chatgpt.com/dots -p com.openai.chatgpt

To undo, restore the prior key mapping and uninstall Dot Key. ChatGPT and its data are separate.

## Local build

On Debian 13 (trixie), install zip openjdk-21-jre-headless aapt android-framework-res apksigner libsmali-java with apt. Run bash build.sh from the project root. The only activity is written directly in smali. The script assembles Dalvik bytecode, packages resources and signs build/DotKey.apk with a fresh disposable test key. Uninstall an older Dot Key before installing another build because the signature changes. No signing key is distributed.

Run bash test.sh to repeat the API 28 signature, manifest, launcher and disassembled code checks. These static tests cannot establish what ChatGPT displays. No live Android test was possible in the build environment.

## Optional GitHub workflow

The workflow only runs manually from Actions → Dot Key APK → Run workflow after it reaches the default branch. It builds, runs the static checks and retains a test APK artifact for seven days. It has read-only contents permission and no release or store deployment. The hosted workflow has not been run.

To enable automatic builds later when you want to spend CI minutes, add the following lines under the existing on key at the same indentation as workflow_dispatch.

    push:
      branches: [main]

Change main if needed. Leave the workflow unchanged for manual use only.
