# Development roadmap

## Stage 1 — repository foundation (created)
- Android library module in Java
- Remote JSON configuration examples
- SHA-256 utility helpers
- MT Manager integration notes
- Main-thread callback delivery
- Internet permission declared by the library manifest

## Stage 2 — configuration engine
- Fetch the app registry
- Select the app entry by the installed package name
- Validate schema version and required fields
- Add bounded timeouts, response-size limits, and safe offline fallback
- Cache only what is needed for reliable startup

## Stage 3 — user interface
- Welcome/social popup with configurable profile and links
- Close versus “don't show again” behavior
- Accessible light/dark styling and responsive layouts

## Stage 4 — app identity and update policy
- Read installed signing-certificate SHA-256 using Android package APIs
- Compare against a trusted expected fingerprint
- Implement minimum/latest version policy
- Treat client-side checks as tamperable; enforce protected services server-side

## Stage 5 — integration and validation
- Build and test an AAR in a sample app
- Add app-specific integration adapters
- Only then evaluate DEX/Smali integration for APKs the owner is authorized to modify
- Test on multiple Android versions and devices

## Out of scope for a client-only guarantee
No local DEX, APK check, or non-dismissible screen can be made impossible to patch on a device controlled by the user. Do not store secrets in the public repository.
