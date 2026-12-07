# Sample Android host app
The `:sample` module is a minimal integration example. Its application ID is `com.itsabu.uam.sample`, registered in `config/apps.json` and mapped to `config/sample.json`.

Build with:
```bash
gradle :sample:assembleDebug
```

The demo calls `UniversalAppManager.initialize()`, then shows the remote welcome popup from the callback. It does not auto-install updates or request package installation permissions.
