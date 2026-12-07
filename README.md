# Universal App Manager

Reusable Android library for displaying a configurable app information popup, loading remote JSON configuration, and checking app identity/integrity.

## Project status

**Stage 1 — foundation created.** This repository currently contains the configuration contract, Android library skeleton, and integration notes. It is not yet a finished APK/DEX and has not been tested inside a host app.

## Repository layout

- `config/` — remote JSON configuration and app registry
- `core/` — reusable Android library (Java)
- `docs/` — architecture and MT Manager integration notes

## First implementation goals

1. Fetch the app registry and configuration from GitHub Raw over HTTPS.
2. Match the installed app using its package name.
3. Display a configurable welcome/social popup.
4. Persist the user's “don't show again” choice locally.
5. Add APK/signing-certificate integrity checks.
6. Add update policy and a mandatory update screen for supported app integrations.
7. Build and test an AAR first; prepare a DEX integration path only after the library is stable.

## Important limitations

- A local APK/DEX cannot be made impossible to modify. A determined person controlling the device can patch local checks.
- A mandatory screen can be enforced reliably only for features/services controlled by a server, not by trusting client-side code alone.
- Telegram membership checks require a properly configured bot with access to the relevant chat. YouTube subscription status requires an authorized Google/YouTube API flow; opening a channel URL is not proof of subscription.
- A remote configuration change can update existing fields without rebuilding the library. New configuration features may require a library update.
- The app must declare the Android `INTERNET` permission. Network requests must run off the main thread.

## Build

Open this repository in Android Studio and build the `core` Android library module. The Android Gradle Plugin version is declared in the root build file.

See [MT Manager integration](docs/MT_MANAGER_INTEGRATION.md) before modifying an APK.
