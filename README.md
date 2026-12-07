# Universal App Manager
Reusable Android library for displaying a configurable app information popup, loading remote JSON configuration, and reading app identity/integrity metadata.

## Current implementation
- Java Android library module (`:core`), minSdk 23 / compileSdk 35
- Remote app registry lookup by exact installed package name
- Per-app JSON configuration with schema validation, response-size limits, HTTPS transport, and per-package offline cache
- Native welcome/social popup with a local “don't show again” preference
- Installed package version and signing-certificate SHA-256 fingerprint reader
- MT Manager integration guidance and test plan

## Quick integration
Add the AAR to the host app and declare:
```xml
<uses-permission android:name="android.permission.INTERNET" />
```
After the Activity is created:
```java
UniversalAppManager.initialize(this, new UniversalAppManager.ConfigCallback() {
    @Override public void onLoaded(org.json.JSONObject config) {
        UniversalAppManager.showWelcomeIfNeeded(MyActivity.this, config);
    }
    @Override public void onError(Exception error) {
        // Continue app startup; configuration may be unavailable on first launch.
    }
});
```

## Remote app registration
Edit `config/apps.json`: set the exact `packageName`, `enabled: true`, and a JSON `configPath` under `config/`. Never publish secrets or private signing keys in this repository.

## Security boundaries
SHA-256 fingerprints identify signing certificates; they do not by themselves make a client tamper-proof. Expected fingerprints must come from a trusted channel. A public editable config is not a trust anchor. Client-side update gates can be patched, so enforce access to protected services server-side.

## Build
Open in Android Studio and build the `:core` Android library module. See `docs/MT_MANAGER_INTEGRATION.md`, `docs/CONFIGURATION.md`, and `docs/TEST_PLAN.md`.
