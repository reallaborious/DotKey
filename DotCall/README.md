# Dot Call 2.0 · experimental companion to Dot Key

Android 9 or later. Installs as local.vlad.dotcall beside Dot Key. Keep the old launcher for opening your Dot silently. Only the earlier launch into Dot has been confirmed by the XCover 4 owner. Automatic calling still needs a phone test.

## Setup on Samsung Galaxy XCover 4

1. In the official ChatGPT app, open your personal Dot. Note its exact visible header name. Try the phone icon manually in a private place. Review ChatGPT’s microphone prompt yourself, then end the call. If manual calls are unavailable, this app cannot enable them.
2. Open DotCall.apk in My Files. If needed, allow installs from that source temporarily, then disable that setting again. Keep Play Protect on.
3. Launch **Dot Call**, enter the unique visible name, then choose **Save name and open Accessibility**. In Settings → Accessibility → Installed services (or Installed apps), read the warning and enable **Dot Call** only if comfortable. If you decline, use **Open Dot without calling** or your original Dot Key.
4. Return Home and tap Dot Call once with the phone unlocked in portrait. Wait up to eight seconds. Check that your own Dot appears and the call actually starts. Complete any ChatGPT prompts manually. End the call in ChatGPT. Repeat from another chat and after removing ChatGPT from Recents.
5. If successful, choose Settings → Advanced features → XCover key → long press → **Dot Call**. Test the physical key again. You can keep Dot Key on short press. Avoid accidental launches.
6. To stop automation, disable Dot Call in Accessibility. To edit the name, launch it with the service disabled. To remove it, restore the prior key assignment and uninstall Dot Call.

## Safety and limitations

Accessibility is a powerful Android permission that can expose screen content and allow actions. This app filters events to com.openai.chatgpt and only checks after a Dot Call launch. It inspects header labels in the active ChatGPT window, stores only your entered name locally, and has no network, phone, recording or microphone permissions. ChatGPT handles the audio. Other apps can invoke an exported launcher too. Enabling the service allows launches to start microphone use without a second confirmation. Disable it whenever that risk is unacceptable.

The app sends the same package-restricted https://chatgpt.com/dots link as Dot Key. On rejection it tries normal ChatGPT startup without arming the tap. After a successful handoff it requires a ChatGPT event, unlocked device, matching header name and one stable, enabled, recognizable call control near the top. It issues at most one accessibility click per launch, without coordinate gestures, prompt handling or retry. A matching header is a heuristic and cannot prove identity. Use a unique name, avoid navigating during the check and verify the result. If the layout, language, accessibility tree or name does not match, tap the phone icon yourself after the timeout. Never assume a call connected until ChatGPT shows it.

[OpenAI’s mobile guide](https://developers.openai.com/training/walkthroughs/dots/reach-your-dot) describes the phone button. No documented direct Android Dot call intent was identified. [Talk to Dot](https://github.com/looizao/talk-to-dot) targets navigation. The [Android link example](https://zenn.dev/0kdynnkw/articles/aa4e259e740ace?locale=en) opens Dot. This experimental UI action can break after ChatGPT updates.

## Build and verify

On Debian 13 install python3 curl unzip zip ca-certificates openjdk-21-jdk-headless aapt android-framework-res apksigner libsmali-java. Run bash build.sh from the root. It fetches the pinned Android 28 platform and R8, verifies checksums, compiles Java, runs tests, and creates build/DotCall.apk with a disposable test key. Rebuilds require uninstalling the previous Dot Call test package. No private keys are shipped.

The JVM tests run the actual configured Launch.onCreate and CallService with minimal simulated Android classes. They check link routing, English and Russian buttons, wrong name, other package, body button, end-call button, lock and fallback. GateTest separately covers ambiguity, stability, timeout and one-shot behavior. Tests never initiate a real call. Run bash test.sh to repeat APK checks. With one authorized unlocked phone, after setup, bash phone-test.sh invokes the launcher and **may start a live call**. Check it visually. Physical key behavior requires the actual key test.

The included GitHub workflow is manual only and uploads a test artifact for seven days. No push trigger, store deployment or release. To opt in later, add push with branches [main] alongside workflow_dispatch under on. Keep it manual to avoid automatic CI usage.
