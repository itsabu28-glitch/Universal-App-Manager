# Universal App Manager MT Manager patch kit

The Android library can now be integrated into APK-only apps with a provider-based startup hook. See [MT Manager patch kit instructions](docs/MT_MANAGER_PATCH_KIT.md).

The CI workflow builds a standalone `classes.dex` patch kit from the release AAR and packages it with the manifest snippet and instructions. This avoids manually translating the AAR into Smali. The target APK still needs its own package-specific registry entry, manifest provider declaration, rebuild, and signing.
