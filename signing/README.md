# Test signing key

`test.keystore` signs debug builds, and release builds made without the private release key
(pull requests and local builds). It is a throwaway key with a public password (`android`), so
**never** ship an APK signed with it.

Builds of `main` are signed with the private release key, which lives only in two GitHub Actions
secrets: `RELEASE_KEYSTORE_BASE64` (the PKCS12 keystore, base64, key alias `release`) and
`RELEASE_KEYSTORE_PASSWORD`. CI publishes each of those builds as a GitHub Release tagged
`build-<run number>`, and Settings > App updates in the app installs the newest one.
