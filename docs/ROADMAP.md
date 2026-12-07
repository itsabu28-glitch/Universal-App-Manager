# Development roadmap
## Stage 1 — repository foundation (complete)
- Android library module and Java public API skeleton
- Remote JSON examples, SHA-256 helper, MT Manager notes

## Stage 2 — configuration engine (implemented; device validation pending)
- Fetch app registry and match exact installed package name
- Resolve per-app config path and validate schema
- Bounded HTTP timeouts and response size
- Per-package offline cache

## Stage 3 — popup UI (implemented; visual/device QA pending)
- Native welcome/social popup
- Local “don't show again” choice
- Configurable title, message, enabled links

## Stage 4 — app identity (initial implementation)
- Read package name and version code
- Read signing certificate SHA-256
- Trusted fingerprint provisioning and update policy still require a defined secure backend

## Stage 5 — integration and validation (not complete)
- Build AAR and test in a sample host app
- Test Android API levels and offline/network failure cases
- Add app-specific adapters only for apps the owner is authorized to modify
- Evaluate DEX/Smali integration only after stable AAR validation

## Security boundary
No local DEX/APK check or client-side mandatory screen can be guaranteed unpatchable on a device controlled by the user. Do not store secrets in this public repository.
