# Remote configuration

The SDK reads `config/apps.json`, matches the exact installed package name, and loads the matching `configPath`.

- Register an app with a unique `id`, exact `packageName`, `enabled=true`, and a `configPath` under `config/`.
- Never store API keys, passwords, or private signing material in this public repository.
- Schema version is 1. Responses are limited to 256 KiB, validated, and cached per package for offline startup.
- Social links must use valid HTTPS URLs with a hostname; embedded URL credentials and plain HTTP are rejected.
- Keep social-link labels at 40 characters or fewer and provide no more than 10 links.
- A public editable fingerprint is not a trust anchor. Client-side checks can be patched; enforce protected services server-side.
