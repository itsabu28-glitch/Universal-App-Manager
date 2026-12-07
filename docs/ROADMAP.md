# Development roadmap

## Stage 1 — repository foundation (complete)
- Android library module and public Java API
- Remote registry/config examples, SHA-256 helper, MT Manager integration notes

## Stage 2 — configuration engine (implemented; validation pending)
- Resolve exact installed package name against remote registry
- Load per-app JSON path and validate schema
- Bound network timeouts and response size
- Cache valid configuration for offline fallback
- Respect explicit registry disable/unregister decisions rather than reviving cached config
- Optionally pin registered package signing-certificate fingerprints

## Stage 3 — popup UI (implemented; device QA pending)
- Native welcome popup with title/message
- Optional HTTPS social links
- Local “don't show again” preference
- Configurable repeat behavior

## Stage 4 — identity and update metadata (initial implementation)
- Read package name and version code
- Read installed signing certificate SHA-256
- Evaluate latest/minimum version policy
- Trusted fingerprint provisioning and server-side enforcement remain future backend work

## Stage 5 — integration and CI (implemented; build validation pending)
- Sample host application and registry entry
- Unit tests for config validation and update policy
- GitHub Actions workflow to test, build AAR/demo APK, and upload artifacts
- Verify the workflow on the repository's SHA-256 Git object format
- Validate on a physical Android device and across API levels

## Stage 6 — release readiness (not complete)
- Resolve remaining CI/compiler/test failures
- Inspect generated AAR and demo APK
- Verify popup behavior, cache fallback, disabled registry, and update states on-device
- Add release notes, version tags, and signed distribution only after validation

## Security boundary
SHA-256 certificate fingerprints identify signing certificates; they do not make a client tamper-proof. Public editable repository configuration is not a trust anchor. Do not store secrets or private signing keys here. Client-side update gates can be patched, so enforce critical service compatibility on a trusted backend.
