# MT Manager integration notes

## Important: a DEX file does not run just because it is copied into an APK

Android must load the classes through the app's class loader and some application code must call the library entry point. A universal Smali patch cannot be guaranteed because apps differ in launcher activities, lifecycle, multidex layout, obfuscation, Android API level, and dependencies.

## Recommended workflow

1. Build and test the `:core` Android library as an AAR in a small sample host app.
2. Confirm the popup/config behavior and network permission in that sample.
3. For apps whose source project you control, add the AAR as a normal Gradle dependency and call the public entry point from the launcher Activity after `super.onCreate()`.
4. For APK-only apps, inspect the manifest and launcher Activity first. Make a backup and test only on an app you own or are authorized to modify.
5. Integrate the compiled classes/resources and the entry-point call using an app-specific adapter. Do not assume copying a `classesN.dex` alone is sufficient.
6. Rebuild and sign the modified APK with a key you control. This changes the signing identity; apps that depend on the original signature may stop working.
7. Test installation, first launch, offline behavior, Android version compatibility, and update flow.

## Host app call (source project)

The host app needs the INTERNET permission in its manifest:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

Call the library from the host Activity after `super.onCreate()`:

```java
UniversalAppManager.initialize(this, new UniversalAppManager.ConfigCallback() {
    @Override
    public void onLoaded(org.json.JSONObject config) {
        // Next stage: pass validated config to the popup UI.
    }

    @Override
    public void onError(Exception error) {
        // Continue normal app startup; show a non-blocking offline state if needed.
    }
});
```

## Current implementation scope

The current core fetches the default JSON and stores the “don't show again” preference. It does not yet render the popup, resolve per-package registry entries, verify the installed signing certificate, or enforce update policy. Those are separate implementation stages.
