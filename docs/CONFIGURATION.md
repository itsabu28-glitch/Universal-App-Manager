# Remote configuration

The SDK reads `config/apps.json`, matches the exact installed Android application ID, and loads the matching `configPath`. It never selects a config by display name or partial package match.

## Registry format

The registry uses schema version 1. See `config/apps.schema.json` for the JSON Schema.

Example entry:

```json
{
  "id": "my-android-app",
  "packageName": "com.example.myapp",
  "enabled": true,
  "configPath": "config/myapp.json",
  "expectedSigningCertificateSha256": ""
}
```

- `id` must be a unique identifier (1–64 letters, digits, dots, underscores, or hyphens; it starts with a letter or digit).
- `packageName` must be a valid Android application ID with at least two dot-separated segments; each segment starts with a letter.
- `enabled` must be a JSON boolean. A disabled or missing entry blocks configuration loading.
- `configPath` must point to a JSON file below `config/`; traversal segments are rejected.
- Registry IDs and package names must be unique.
- `expectedSigningCertificateSha256` is optional. When non-empty, it must contain exactly 64 hexadecimal characters and match the currently installed APK signing certificate.

## App configuration

The configuration uses schema version 1. See `config/config-v1.schema.json` and `config/sample.json`.

- Root `enabled` disables all SDK-managed behavior when false.
- `popup.title` is limited to 120 characters; `popup.message` is limited to 2,000 characters.
- Popup flags are JSON booleans: `enabled`, `showOnFirstLaunch`, `showAgainAfterClose`, and `allowDontShowAgain`.
- Optional profile display name and description are limited to 80 and 500 characters. `avatarUrl` is accepted as reserved metadata but is not currently rendered by the native popup.
- Social links are limited to 10; labels are limited to 40 characters. Enabled links require valid HTTPS URLs with a hostname and no embedded credentials.
- When update policy is enabled, version codes must be non-negative, minimum must not exceed latest, and a valid HTTPS download URL is required. The SDK evaluates metadata only; it does not silently download or install APKs.

## Network and cache behavior

- Requests use HTTPS, bounded connect/read timeouts, and a 256 KiB response limit.
- Valid configuration is cached per package after successful validation.
- Offline cache is accepted for at most 7 days after its last successful refresh.
- Cache fallback is limited to transient/network failures, including HTTP 408, 425, 429, and server errors (5xx).
- Registry disablement or missing registration, certificate mismatch, malformed registry/config JSON, schema/type validation failures, redirects, oversized responses, and other HTTP client errors never fall back to stale cache.

## Signing and trust boundary

On Android 9+, pinning uses the current APK signer, not an older certificate in the signing-rotation history. The current registry schema supports one current signer; apps with multiple simultaneous signers are rejected when pinning is enabled.

A configured certificate mismatch blocks remote and cached configuration. This client-side check raises the bar but is not a tamper-proof trust anchor. Public repository configuration is not a secret store or an unchangeable trust anchor. Never store API keys, passwords, or private signing material in this public repository. Enforce protected services on a trusted backend.
