# Update policy
`UpdatePolicy.evaluate(config, installedVersionCode)` returns one of:
- `DISABLED`: remote update policy is off
- `CURRENT`: installed version meets the latest version code
- `UPDATE_AVAILABLE`: a newer version exists, but current version is above the minimum
- `MINIMUM_VERSION_REQUIRED`: installed version is below the configured minimum

The SDK only evaluates metadata. The host app chooses how to present an update and how to obtain it. Download links must use HTTPS. Do not silently download or install APKs. Android installation requires explicit user action and platform permission. A client-side mandatory-update screen is not tamper-proof; enforce critical service compatibility on the backend.
