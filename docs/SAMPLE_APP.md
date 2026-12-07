# Sample Android host app

The `:sample` module is a minimal integration example. Its application ID is `com.itsabu.uam.sample`, registered in `config/apps.json` and mapped to `config/sample.json`.

Build with:
```bash
gradle :sample:assembleDebug
```

The demo calls `UniversalAppManager.initialize()`, then shows the remote welcome popup from the callback. The popup can render the profile display name and description, the configured message, and enabled HTTPS social links. Its scroll container supports longer content.

The “Don't show this again” choice is saved when the dialog is dismissed. The remote `showAgainAfterClose=false` policy is also applied for every dismissal route (Close button, Back, or outside tap), not just the positive button.

The demo does not auto-install updates or request package installation permissions. Update policy evaluation returns metadata only; the host app owns its update UX and installation flow.

The sample's registry entry is fetched from the repository's `main` branch. It will only be available through the configured production URL after the feature is merged to `main`.
