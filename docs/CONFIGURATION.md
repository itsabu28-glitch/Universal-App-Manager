# Remote configuration

The SDK reads `config/apps.json`, matches the exact installed package name, and loads the matching `configPath`.

- Register an app with a unique `id`, exact `packageName`, `enabled=true`, and a `configPath` under `config/`.
- The optional `expectedSigningCertificateSha256` field can pin the currently installed APK signing certificate. Use exactly 64 hexadecimal SHA-256 characters; leave it empty to disable this optional check.
- On Android 9+, pinning uses the current APK signer, not an older certificate in the signing-rotation history. The current schema supports exactly one signer; apps with multiple simultaneous signers are rejected when pinning is enabled.
- A configured certificate mismatch blocks remote and cached configuration. This client-side check raises the bar but is not a tamper-proof trust anchor.
- Never store API keys, passwords, or private signing material in this public repository.
- Schema version is 1. Responses are limited to 256 KiB, use bounded network timeouts, and valid configurations are cached per package for offline startup.
- Popup title is limited to 120 characters and message to 2,000 characters.
- Social links are limited to 10; labels are limited to 40 characters. URLs must be valid HTTPS URLs with a hostname and no embedded credentials.
- Optional profile display name and description are limited to 80 and 500 characters. `avatarUrl` is accepted as reserved metadata but is not currently rendered by the native popup.
- When update policy is enabled, version codes must be non-negative, minimum must not exceed latest, and a valid HTTPS download URL is required.
- A public editable fingerprint is not a trust anchor. Client-side checks can be patched; enforce protected services server-side.
