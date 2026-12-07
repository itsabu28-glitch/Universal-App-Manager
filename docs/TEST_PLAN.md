# Test plan

## Automated unit tests
- Exact package registry match; unknown, disabled, duplicate, malformed, and unsafe-path entries
- Invalid signing fingerprint format
- Remote configuration strict schema and field types
- HTTPS-only URLs, embedded-credential rejection, link count/label bounds
- Update policy disabled/current/available/minimum-required states and invalid values
- Offline cache accepts a valid timestamp up to seven days and rejects missing, future, or expired timestamps
- Invalid remote config is classified as permanent and cannot trigger stale-cache fallback
- SHA-256 known vector, case-insensitive digest match, null/malformed/mismatched digest rejection

## Android integration/device tests
- Build the AAR and sample APK with the documented Gradle/SDK versions
- Verify the merged INTERNET permission and public API in the AAR
- Launch sample after merging registry entry to main
- Confirm popup renders, scrolls, opens only HTTPS links, and dismisses correctly
- Confirm opt-out persists across process restart
- Confirm disabled/unregistered package and certificate mismatch do not use stale cache
- Confirm offline fallback works only within the seven-day cache window
- Confirm update metadata does not silently download or install APKs
- Test API 23, API 28, API 33+, and a current Samsung device; include airplane mode and process restart
