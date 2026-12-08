# Release readiness checklist

- [x] CI unit tests pass (48 unit-test methods)
- [x] Release AAR builds successfully
- [x] Sample debug APK builds successfully
- [x] AAR contains public API and merged INTERNET permission
- [ ] Sample app loads its package-specific remote config after the PR is merged to main
- [ ] First-launch popup displays and scrolls correctly
- [ ] “Don't show again” persists after process restart
- [ ] Disabled/unregistered registry entry blocks cached popup config
- [ ] Signing-certificate mismatch blocks remote and cached config when pinning is configured
- [ ] Offline startup uses a previously cached valid config only within seven days
- [ ] Expired cache, invalid JSON/schema, unsafe URLs, and oversized responses are rejected
- [ ] Update policy handles disabled/current/available/minimum-required states
- [ ] Update URL accepts valid HTTPS only
- [ ] Certificate fingerprint matches Android signing certificate output
- [ ] Test on API 23, API 28, API 33+, and a current Samsung device
- [ ] No secrets, signing keys, or credentials are committed
- [ ] Device validation and release notes are complete
