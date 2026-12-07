# MT Manager integration notes

## Important: DEX is not self-starting
Android loads classes through an app class loader, and application code must call the SDK entry point. A universal Smali patch cannot be guaranteed: launcher activities, lifecycle, multidex layout, obfuscation, API levels, and dependencies differ between apps.

## Recommended workflow
1. Build and test `:core` as an AAR using the included `:sample` host app.
2. Confirm popup/config behavior and merged INTERNET permission in the sample.
3. For apps whose source you control, add the AAR as a Gradle dependency and call the API from the launcher Activity after `super.onCreate()`.
4. For APK-only apps, inspect the manifest and entry point first. Make a backup and only modify apps you own or are authorized to modify.
5. Integrate the compiled classes/resources and an app-specific entry-point call. Copying a DEX alone does not make code execute.
6. Rebuild and sign with a key you control. Re-signing changes the signing identity and can break signature-dependent integrations.
7. Test installation, first launch, offline behavior, API compatibility, and update metadata.

## Source integration
Add the permission if it is not already merged from the library manifest:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

Call after the Activity's content is ready:

```java
UniversalAppManager.initialize(this, new UniversalAppManager.ConfigCallback() {
    @Override public void onLoaded(org.json.JSONObject config) {
        UniversalAppManager.showWelcomeIfNeeded(MyActivity.this, config);
        UpdatePolicy.Result update = UpdatePolicy.evaluate(config, BuildConfig.VERSION_CODE);
        // The host app decides how to present an available update.
    }
    @Override public void onError(Exception error) {
        // Continue normal startup; do not block the app on remote config.
    }
});
```

## Current scope
Implemented: package registry lookup, schema validation, bounded remote JSON, offline cache, native popup, opt-out preference, package/version/certificate identity, update metadata evaluation, demo app, and unit tests. CI and physical-device validation remain necessary before release.
