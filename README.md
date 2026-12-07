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
- Optional current APK signing-certificate SHA-256 pinning; unsupported multiple-current-signer pinning is rejected
- Native scrollable welcome popup with optional profile text and social links
- Persistent “don't show again” preference and configurable dismissal behavior
- Package name, version code, and signing-certificate fingerprint reader
- Update-policy evaluation for disabled/current/available/minimum-required states; no silent APK download or installation
- Sample host app, JSON examples, JSON Schema files, integration docs, and 48 unit-test cases

## Quick start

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

Network work runs on a background executor; callbacks are delivered on the main thread. The popup helper is safe to call from any thread and posts UI work to the main thread. A null context is reported through `onError` when a callback is supplied. Do not block app startup while waiting for optional remote configuration.

## Build

Requires JDK 17, Android SDK platform 35/build tools 35.0.0, and Gradle 8.9:

```bash
gradle :core:testDebugUnitTest
gradle :core:assembleRelease :sample:assembleDebug
```

The GitHub Actions workflow runs unit tests, assembles the release AAR and sample debug APK, and uploads both artifacts. Use the workflow's **Run workflow** action for a manual validation run when an automation integration does not trigger a push event; manual dispatch requires the workflow to exist on the repository's default branch.

The sample registry entry is fetched from the repository's `main` branch and becomes available after this feature is merged there.

See `docs/CONFIGURATION.md`, `docs/UPDATE_POLICY.md`, `docs/SAMPLE_APP.md`, and `docs/MT_MANAGER_INTEGRATION.md`.

## Security boundary

SHA-256 fingerprints identify signing certificates; they do not make a client tamper-proof. Public repository configuration is not a secret store or an unchangeable trust anchor. Do not commit passwords, API keys, or private signing material. A client-side update gate can be patched; enforce critical service compatibility on a trusted backend.

## Validation status

The source, tests, and Android workflow are prepared. A successful CI run and physical-device QA are still required before release. The current environment has no Gradle installation or Android SDK, so it cannot produce a verified AAR/APK locally.
