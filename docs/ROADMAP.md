# Development roadmap

## Stage 1 — repository foundation (complete)
- Android library module and public Java API
- Remote registry/config examples, SHA-256 helper, MT Manager integration notes

## Stage 2 — configuration engine (implemented; CI build verified; runtime QA pending)
- Resolve exact installed package name against a typed remote registry
- Reject malformed/duplicate entries and unsafe config paths
- Load per-app JSON and validate strict field types and URL policy
- Bound network timeouts and response size
- Cache valid configuration for offline startup for up to seven days
- Do not revive cached config for explicit registry disablement, identity mismatch, or invalid server data

## Stage 3 — popup UI (implemented; device QA pending)
- Native scrollable welcome popup with title/message and optional profile text
- Optional HTTPS social links
- Local “don't show again” preference
- Configurable repeat/dismissal behavior
- Main-thread-safe public popup entry point

## Stage 4 — identity and update metadata (implemented; device QA pending)
- Read package name and version code
- Read installed signing certificate SHA-256
- Evaluate latest/minimum version policy
- No automatic APK installation; host app owns update presentation and user action
- Trusted fingerprint provisioning and server-side enforcement remain future backend work

## Stage 5 — integration and CI (implemented; CI tests and artifacts verified)
- Sample host application and registry entry
- JSON Schema documents for registry and app config
- Unit tests for registry parsing, config validation, cache age, update policy, and SHA-256 helpers
- GitHub Actions workflow to test, build AAR/demo APK, and upload artifacts
- Use the authenticated GitHub source-archive API in CI because the repository uses SHA-256 Git objects
- CI unit tests, release AAR assembly, and sample APK assembly pass
- Physical-device validation and cross-API testing remain outstanding

## Stage 6 — release readiness (not complete)
- CI run succeeded; 48 unit-test methods passed
- Release AAR and sample debug APK generated and inspected
- Verify popup behavior, cache expiry/fallback, disabled registry, and update states on-device
- Confirm sample app's remote registry entry after the PR is merged to main
- Add release notes, version tags, and signed distribution only after validation

## Security boundary
SHA-256 certificate fingerprints identify signing certificates; they do not make a client tamper-proof. Public editable repository configuration is not a trust anchor. Do not store secrets or private signing keys here. Client-side update gates can be patched, so enforce critical service compatibility on a trusted backend.
