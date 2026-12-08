# Universal App Manager

Android library for remotely configured welcome/social popups, per-package JSON configuration, installed-app identity, and update-policy evaluation.

## Modules
- `:core`: Android library (minSdk 23, compileSdk 35)
- `:sample`: host application demonstrating asynchronous SDK initialization and popup rendering

## Features
- Exact Android application-ID lookup in a typed remote registry; duplicate and malformed registrations are rejected
- Strict JSON schema/type checks, HTTPS-only external URLs, bounded 256 KiB responses, and bounded HTTP timeouts
- Per-package offline cache, accepted only for transient/network failures and only for up to 7 days after successful refresh
- No stale-cache fallback for registry disablement/unregistration, certificate mismatch, redirects, HTTP client errors, oversized responses, or malformed configuration
- Optional current APK signing-certificate SHA-256 pinning
- Native scrollable welcome popup with optional profile text and social links
- Persistent “don't show again” preference and configurable dismissal behavior
- Package name, version code, and signing-certificate fingerprint reader
- Update-policy evaluation for disabled/current/available/minimum-required states; no silent APK download/install
- MT Manager APK patch kit with a standalone DEX and automatic ContentProvider startup hook

## Quick start (source project)

The library manifest contributes the `INTERNET` permission. Add the built AAR to your Android app and call the SDK after the Activity's content is ready:

```java
UniversalAppManager.initialize(this, new UniversalAppManager.ConfigCallback() {
    @Override public void onLoaded(org.json.JSONObject config) {
        UniversalAppManager.showWelcomeIfNeeded(MyActivity.this, config);
        UpdatePolicy.Result update =
                UpdatePolicy.evaluate(config, BuildConfig.VERSION_CODE);
        // The host app decides how to present an available update.
    }

    @Override public void onError(Exception error) {
        // Keep normal app startup available when remote configuration is unavailable.
    }
});
```

For APK-only integration using MT Manager, see [MT Manager patch kit](docs/MT_MANAGER_PATCH_KIT.md). The CI workflow creates `uam-mt-manager-patch-kit.zip` containing `classes.dex`, the manifest snippet, and instructions.

## Build

Requires JDK 17, Android SDK platform 35/build tools 35.0.0, and Gradle 8.9:

```bash
gradle :core:testDebugUnitTest
gradle :core:assembleRelease :sample:assembleDebug
```

GitHub Actions runs unit tests, assembles the release AAR and sample APK, converts the library classes to a standalone DEX patch, and uploads the artifacts.

See `docs/CONFIGURATION.md`, `docs/UPDATE_POLICY.md`, `docs/SAMPLE_APP.md`, and `docs/MT_MANAGER_INTEGRATION.md`.

## Security and compatibility boundaries

SHA-256 fingerprints identify signing certificates; they do not make a client tamper-proof. Public repository configuration is not a secret store or an unchangeable trust anchor. Do not commit API keys, passwords, or private signing material.

Rebuilding a target APK changes its signature unless the original signing key is available. Android may refuse installation over the original app signed by a different key. The automatic provider hook is generic but not guaranteed to be suitable for every app; the first resumed Activity may be a splash/intermediary screen. Physical-device testing is required before release.
