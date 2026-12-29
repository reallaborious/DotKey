# Dot Call 2.0 · on hold

> **Installation blocked on Android 9.** Google Play Protect blocked Dot Call 2.0 on the Galaxy XCover 4. Keep Play Protect enabled and leave this installer blocked. The archived APK and ZIP contain the same app. No replacement installer is needed.

## Calling with the original Dot Key

1. Keep the existing Dot Key 1.0 installed. In Samsung Settings → Advanced features → XCover key, assign your preferred press to **Dot Key**.
2. Unlock the phone, press the key and confirm your personal Dot appears. The XCover 4 owner verified the conversation opens. If the link ever stops working, select Dot in the official ChatGPT app.
3. Tap the **phone button** inside the Dot conversation and handle any microphone prompt yourself. [OpenAI’s guide](https://help.openai.com/en/articles/20001530-getting-started-with-your-dot) describes this step. The Dot texting number cannot receive voice calls.

No public Android intent or supported shortcut for immediately starting this personal Dot call was verified. The original launcher requires no Accessibility service. Its link opens the conversation, and ChatGPT controls the call.

## Why the companion is blocked

Dot Call 2.0 declares an Accessibility service to attempt a tap. The reported warning matches [Google’s guidance on sensitive access and internet downloads](https://developers.google.com/android/play-protect/warning-dev-guidance). Only Google can confirm the individual classification. The device blocked installation before any live call test. The service was tested with simulated screens only.

For developer review, follow the guidance above and use Google's appeal option if the classification appears incorrect after checking the policies. Include the warning screenshot with personal details removed, version 2.0, package `local.vlad.dotcall`, and APK SHA-256 `ad3d48126df419b4adf6a146ed45cba93c23da05dcc6f571b385e61b4386903b`. Explain the service and its activation clearly. No appeal has been submitted.

## Safety and limitations

Accessibility is a powerful Android permission that can expose screen content and allow actions. This app filters events to com.openai.chatgpt and only checks after a Dot Call launch. It inspects header labels in the active ChatGPT window, stores only your entered name locally, and has no network, phone, recording or microphone permissions. ChatGPT handles the audio. Other apps can invoke an exported launcher too. Enabling the service allows launches to start microphone use without a second confirmation. Disable it whenever that risk is unacceptable.

The app sends the same package-restricted https://chatgpt.com/dots link as Dot Key. On rejection it tries normal ChatGPT startup without arming the tap. After a successful handoff it requires a ChatGPT event, unlocked device, matching header name and one stable, enabled, recognizable call control near the top. It issues at most one accessibility click per launch, without coordinate gestures, prompt handling or retry. A matching header is a heuristic and cannot prove identity. Use a unique name, avoid navigating during the check and verify the result. If the layout, language, accessibility tree or name does not match, tap the phone icon yourself after the timeout. Never assume a call connected until ChatGPT shows it.

[OpenAI’s mobile guide](https://developers.openai.com/training/walkthroughs/dots/reach-your-dot) describes the phone button. No documented direct Android Dot call intent was identified. [Talk to Dot](https://github.com/looizao/talk-to-dot) targets navigation. The [Android link example](https://zenn.dev/0kdynnkw/articles/aa4e259e740ace?locale=en) opens Dot. This experimental UI action can break after ChatGPT updates.

## Archived build and verification notes

On Debian 13 install python3 curl unzip zip ca-certificates openjdk-21-jdk-headless aapt android-framework-res apksigner libsmali-java. Run bash build.sh from the root. It fetches the pinned Android 28 platform and R8, verifies checksums, compiles Java, runs tests, and creates build/DotCall.apk with a disposable test key. Rebuilds require uninstalling the previous Dot Call test package. No private keys are shipped.

The JVM tests run the actual configured Launch.onCreate and CallService with minimal simulated Android classes. They check link routing, English and Russian buttons, wrong name, other package, body button, end-call button, lock and fallback. GateTest separately covers ambiguity, stability, timeout and one-shot behavior. Tests never initiate a real call. Run bash test.sh to repeat APK checks. Live launch testing is on hold.

The included GitHub workflow is manual only and uploads a test artifact for seven days. No push trigger, store deployment or release. To opt in later, add push with branches [main] alongside workflow_dispatch under on. Keep it manual to avoid automatic CI usage.
