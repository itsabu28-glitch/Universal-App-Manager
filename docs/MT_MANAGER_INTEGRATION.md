# MT Manager integration notes

There are two supported integration routes:

1. **APK-only / MT Manager:** use the generated [MT Manager patch kit](MT_MANAGER_PATCH_KIT.md). It contains a standalone `classes.dex` with an automatic ContentProvider startup hook, plus the exact manifest declaration.
2. **Source project:** add the AAR as a dependency and call the SDK from the host Activity after `super.onCreate()` and after the Activity content is ready.

## Why the DEX needs a startup hook

Android does not execute a DEX file merely because it is present in an APK. The APK must register a component or call code from an existing component. UAM now provides `AutoInitProvider`, which is registered in the manifest and initializes the configuration engine automatically. It waits for a resumed Activity before attempting to show the popup, so no launcher-Activity Smali edit is required for the standard path.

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

## Validation status

The CI workflow tests the library, builds the AAR and sample APK, and builds the MT Manager DEX patch kit. Physical-device validation and target-APK compatibility checks are still required.
