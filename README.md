# Universal App Manager

Android library for configurable welcome/social popups, remote per-package JSON configuration, app identity metadata, and update-policy evaluation.

## Modules
- `:core`: Android library (minSdk 23, compileSdk 35)
- `:sample`: minimal host application demonstrating asynchronous SDK initialization and popup rendering

## Implemented
- Exact package-name registry lookup
- Schema validation, bounded HTTP response size, HTTPS-only links, and per-package offline cache
- Cached configuration is used only for transient/network failures; registry disablement, certificate mismatch, invalid JSON, invalid schema, and client errors do not fall back to stale cache
- Optional signing-certificate SHA-256 pinning
- Native scrollable welcome popup and persistent “don't show again” choice
- Package name, version code, and signing certificate SHA-256 fingerprint reader
- Update-policy evaluation (metadata only; no silent APK download or installation)
- Unit tests for configuration validation, update policy, and SHA-256 helpers

## Quick start

The library manifest contributes the `INTERNET` permission. Add the built AAR to your Android app and call the SDK from an Activity after its content is ready:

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

Network work runs on a background executor; callbacks are delivered on the main thread. A null context is reported through `onError` on the main thread when a callback is supplied. Do not block app startup while waiting for optional remote configuration.

## Build

Requires JDK 17, Android SDK platform 35/build tools 35.0.0, and Gradle 8.9:

```bash
gradle :core:testDebugUnitTest
gradle :core:assembleRelease :sample:assembleDebug
```

The sample's registry entry becomes available from the configured `main` branch after this feature is merged there. Until then, the sample cannot load that remote entry from the production URL.

See `docs/CONFIGURATION.md`, `docs/UPDATE_POLICY.md`, `docs/SAMPLE_APP.md`, and `docs/MT_MANAGER_INTEGRATION.md`.

## Security boundary

SHA-256 fingerprints identify signing certificates; they do not make a client tamper-proof. Public repository configuration is not a secret store or an unchangeable trust anchor. Do not commit passwords, API keys, or private signing material. A client-side update gate can be patched; enforce critical service compatibility on a trusted backend.

## Validation status

The Android build workflow is configured, but its recent GitHub Actions runs have failed before exposing any jobs. A successful CI build and physical-device QA are still required before release.
