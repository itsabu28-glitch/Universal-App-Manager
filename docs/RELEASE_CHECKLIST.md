# Release readiness checklist

- [ ] CI unit tests pass
- [ ] Release AAR builds successfully
- [ ] Sample debug APK builds successfully
- [ ] AAR contains public API and merged INTERNET permission
- [ ] Sample app loads its package-specific remote config after the PR is merged to main
- [ ] First-launch popup displays correctly
- [ ] “Don't show again” persists after process restart
- [ ] Disabled registry entry blocks cached popup config
- [ ] Signing-certificate mismatch blocks remote and cached config when pinning is configured
- [ ] Offline startup uses a previously cached valid config
- [ ] Invalid JSON/schema and oversized responses are rejected
- [ ] Update policy handles disabled/current/available/minimum-required states
- [ ] Update URL accepts valid HTTPS only
- [ ] Certificate fingerprint matches Android signing certificate output
- [ ] Test on API 23, API 28, API 33+, and a current Samsung device
- [ ] No secrets, signing keys, or credentials are committed
- [ ] Device validation and release notes are complete
