# Dot Key signing and Android 9 verification

Both published APKs passed apksigner verification specifically for API 28 using APK Signature Scheme v3. Both use self-signed RSA 2048-bit X.509 test certificates. These are public certificate SHA-256 fingerprints. The separate [file checksums](downloads/SHA256SUMS) identify the exact APK bytes.

| APK | Certificate subject | Public certificate SHA-256 |
|---|---|---|
| Dot Key 1.0 | CN=Dot Key local test | `07c9bd95c841907ca6bc6dd9c215e74fcaa9bc524709575a88c10a3169e8e3ed` |
| Dot Call 2.0 | CN=Dot Call local test | `32ce938a8cca4993978ceb1110d842d00e7da28bddf335fc44507b7d3ba7cafe` |

Each test build made a new disposable key and removed it on exit. No matching private keys are available for updates. A valid signature verifies integrity and signing identity. Play Protect can still block an app because of its capabilities. Leave Dot Call blocked. This guide covers only the original Dot Key launcher.

## Verify without changing anything

From the repository root on Debian 13 with apksigner installed, run the following.

```bash
for app in DotKey DotCall; do
  apksigner verify --min-sdk-version 28 --max-sdk-version 28 --verbose --print-certs "downloads/$app.apk"
done
```

## Optional permanent signing for future Dot Key releases

Keep the existing working APK unless you intend to maintain your own builds. On your own trusted computer, use Debian 13 with the dependencies in the root README plus zipalign and openjdk-21-jdk-headless. Work from the repository root. Never send keys or passwords to chat, GitHub, or CI.

**Once only**, if you do not already have your own release key, create one outside the checkout. Choose a strong unique password at the prompts. Certificate details are public. Keep an encrypted offline backup of the keystore and store its password separately.

```bash
umask 077
mkdir -p "$HOME/.dotkey-signing"
keytool -genkeypair -keystore "$HOME/.dotkey-signing/release.p12" -storetype PKCS12 \
  -alias dotkey -keyalg RSA -keysize 3072 -validity 10950 -dname "CN=Dot Key Release"
```

**For each release**, raise android:versionCode in the root AndroidManifest.xml above the prior value and set versionName. Keep package local.vlad.dotkey. Use this local Bash block instead of build.sh, which always makes a disposable test key. It builds from source, aligns before signing and verifies the result. Use your existing keystore path and alias if different.

```bash
(
  set -euo pipefail
  umask 077
  mkdir -p build
  work=$(mktemp -d)
  out=build/DotKey-release.apk
  aapt package -f -M AndroidManifest.xml -S res \
    -I /usr/share/android-framework-res/framework-res.apk -F "$work/base.apk"
  java -cp '/usr/share/java/*' org.jf.smali.Main assemble --api 28 src -o "$work/classes.dex"
  (cd "$work" && zip -q base.apk classes.dex)
  zipalign 4 "$work/base.apk" "$work/aligned.apk"
  apksigner sign --ks "$HOME/.dotkey-signing/release.p12" --ks-key-alias dotkey \
    --out "$out" "$work/aligned.apk"
  apksigner verify --min-sdk-version 28 --verbose --print-certs "$out"
  sha256sum "$out"
)
```

Record the new public SHA-256 certificate fingerprint and compare it on every future release. Never edit the APK after signing. The first change from the published test certificate requires uninstalling only Dot Key, installing your new APK and checking the XCover key mapping again. Do not uninstall ChatGPT. Future in-place updates require the same app ID, a compatible signature and a higher version code. Losing the permanent key prevents ordinary updates.

References — [Android app signing](https://developer.android.com/studio/publish/app-signing), [apksigner](https://developer.android.com/tools/apksigner), [zipalign](https://developer.android.com/tools/zipalign).
