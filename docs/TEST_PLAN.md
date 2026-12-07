# Test plan
- Unknown package and disabled registry entries do not load a popup.
- Unsupported schema, malformed fields, unsafe URLs, and oversized responses are rejected.
- Cached valid configuration loads when offline.
- Popup visibility and the opt-out checkbox persist correctly.
- Social links open only HTTP(S) URLs.
- AppIdentity returns package name, version code, and a 64-character SHA-256 certificate fingerprint.
- Build and test API 23, 28, 33+, plus a current Samsung device; include airplane mode and process restart.
