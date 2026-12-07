# Sample Android host app

The `:sample` module is a minimal integration example. Its application ID is `com.itsabu.uam.sample`, registered in `config/apps.json` and mapped to `config/sample.json`.

Build with:

```bash
gradle :sample:assembleDebug
```

The demo calls `UniversalAppManager.initialize()`, then shows the remote welcome popup from the callback. The popup can render the profile display name and description, configured message, and enabled HTTPS social links. Its scroll container supports longer content.

The “Don't show this again” choice is saved when the dialog is dismissed. The remote `showAgainAfterClose=false` policy is also applied for every dismissal route (Close button, Back, or outside tap).

The demo does not auto-install updates or request package installation permissions. Update policy evaluation returns metadata only; the host app owns its update UX and installation flow.

The registry and app-config JSON Schema files are `config/apps.schema.json` and `config/config-v1.schema.json`. The schema checks structural/type/length constraints; the SDK additionally enforces semantic rules such as `minimumVersionCode <= latestVersionCode` and strict URL parsing.

The sample's registry entry is fetched from the repository's `main` branch. It becomes available through the configured production URL only after the feature is merged to `main`.
