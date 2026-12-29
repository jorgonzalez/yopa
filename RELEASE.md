# Releasing yopa

Checklist for each release. The version lives in `app/build.gradle.kts` (`versionCode`,
`versionName`), and the notes in `CHANGELOG.md`.

1. Bump `versionCode` and `versionName`, and move the `[Unreleased]` notes into a new
   `[x.y.z] - date` section in `CHANGELOG.md`.
2. Check `README.md` and `IMAGE-LICENSES.md` match the app (commands, install steps, and
   every image file with its credit). Then run `python3 tools/make_credits.py` to update
   the Credits screen text (`app/src/main/assets/credits.txt`).
3. Run the checks:
   ```sh
   ./gradlew testDebugUnitTest lintDebug
   ./gradlew assembleRelease
   ```
   The release APK is `app/build/outputs/apk/release/app-release.apk`. It is signed only if
   `local.properties` points to the signing properties (see the README).
4. Verify the signature: `apksigner verify --print-certs app-release.apk`.
5. Check the Credits screen (Options) lists every CC BY, CC BY-SA and CC BY-NC-SA credit.
6. Open a release PR, get it reviewed and merged on GitHub, then tag `vX.Y.Z` on `main`.
7. Create the GitHub release for the tag and attach `app-release.apk`. Write the notes
   from the CHANGELOG entry.

Never commit or attach the signing key, its properties file, or `local.properties`.
