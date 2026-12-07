# Universal App Manager
Android library for configurable welcome/social popups, remote per-package JSON configuration, app identity metadata, and update-policy evaluation.

## Modules
- `:core`: Android library (minSdk 23, compileSdk 35)
- `:sample`: minimal host application demonstrating SDK initialization and popup rendering

## Implemented
- Exact package-name registry lookup
- Schema validation, bounded HTTP response size, HTTPS transport, per-package offline cache
- Native welcome popup and persistent “don't show again” choice
- Package name, version code, and signing certificate SHA-256 fingerprint reader
- Update-policy evaluation (metadata only; no silent APK installation)
- Unit tests and CI workflow that tests, builds the AAR/demo APK, and uploads artifacts

## Quick start
Add the AAR to your Android app and ensure INTERNET permission is present. From an Activity:

```java
UniversalAppManager.initialize(this, new UniversalAppManager.ConfigCallback() {
    @Override public void onLoaded(org.json.JSONObject config) {
        UniversalAppManager.showWelcomeIfNeeded(MyActivity.this, config);
        UpdatePolicy.Result result = UpdatePolicy.evaluate(config, BuildConfig.VERSION_CODE);
    }
    @Override public void onError(Exception error) {
        // Keep normal app startup available when remote configuration is unavailable.
    }
});
```

## Build
```bash
gradle :core:testDebugUnitTest
gradle :core:assembleRelease :sample:assembleDebug
```
See `docs/CONFIGURATION.md`, `docs/UPDATE_POLICY.md`, `docs/SAMPLE_APP.md`, and `docs/MT_MANAGER_INTEGRATION.md`.

## Security
SHA-256 fingerprints identify signing certificates; they do not make a client tamper-proof. Public repository configuration is not a secret store or trust anchor. Do not commit passwords, API keys, or private signing material. A client-side update gate can be patched; enforce critical service compatibility on the backend.
