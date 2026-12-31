# Arc

An Android reader: a Gemini news summary on Home, a Reader that saves articles for offline
reading, and Settings for theme, colours, fonts and AI.

## Builds and updates

GitHub Actions builds the R8-shrunk release APK on every push. Builds of `main` are signed with
a private release key from Actions secrets (`RELEASE_KEYSTORE_BASE64`, `RELEASE_KEYSTORE_PASSWORD`)
and published as a GitHub Release tagged `build-<run number>`, which is also the `versionCode`.
**Settings > App updates** checks the latest release, downloads the APK, opens Android's
installer and deletes the file on the next start (`util/AppUpdater.kt`). Without the secrets, as
on pull requests, the build falls back to the test key in `signing/` and nothing is published.
