# MT Manager APK patch kit

This kit adds Universal App Manager to an APK you own or are explicitly authorized to modify. It uses an Android ContentProvider as an automatic startup hook, so no launcher-Activity Smali edit is required.

## Files in the kit

- `classes.dex`: compiled UAM library classes. It has no third-party runtime library dependency; it uses Android framework APIs.
- `AndroidManifest-provider-snippet.xml`: permission and provider entries to merge into the target APK's manifest.

## Before patching

1. Keep an untouched backup of the original APK.
2. Confirm you have permission to modify and redistribute this APK.
3. Record the exact application ID/package name from the target APK manifest.
4. Make sure the package is registered in `config/apps.json` and its `configPath` points to a valid JSON configuration on the configured HTTPS endpoint.
5. Do not set a signing-certificate pin until you have the SHA-256 fingerprint for the certificate that will sign the modified APK.

## MT Manager integration

1. Open the target APK in MT Manager and inspect its manifest.
2. Add the supplied `classes.dex` to the APK root. If `classes.dex` already exists, use the next unused sequential name (`classes2.dex`, then `classes3.dex`, etc.). Do not overwrite the target app's existing DEX.
3. In the manifest editor, add the INTERNET permission if it is not already present.
4. Inside the existing `<application>` element, add the provider declaration from `AndroidManifest-provider-snippet.xml`. Replace `YOUR.PACKAGE.NAME` with the exact package/application ID. The authority must be unique in that APK.
5. Rebuild the APK and sign it with a key you control. Do not remove or replace the original app's signing identity unless you understand the consequences.
6. Install and test the modified APK. Check first launch, popup display, close/opt-out behavior, offline startup, and Android-version compatibility.

## Important signing limitation

Rebuilding an APK changes its signature unless you possess the original signing key. Android will normally refuse an update over an installed copy signed with a different key; signature-dependent services may also stop working. Do not uninstall the original app or overwrite its data just to force an install. Test with a separate package copy or a test device where possible.

## How automatic startup works

The manifest provider runs when Android creates the app process. It fetches the package-specific remote config on a background executor and waits until an Activity is resumed before attempting to show the popup. It attempts at most once per process, and remote-config failure does not block app startup.

The first resumed Activity may be a splash or intermediary screen in some apps. If that is unsuitable, this generic automatic hook is not the right integration for that app; use an app-specific Activity hook instead.

## Limits

- This is not a universal guarantee for every APK. Apps with custom process layouts, restrictive packaging, unusual lifecycle behavior, or anti-tamper/signature checks may need an app-specific adapter.
- The remote registry must contain the exact package name. The sample registry entry is only for the sample app.
- Physical-device testing is still required. A successful DEX build does not prove compatibility with every target APK.
