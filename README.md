# Zero Panel

Standalone Android training simulator. It does not connect to or modify Standoff 2.

## Build an APK using GitHub Actions (phone-friendly)

1. Create a new empty repository on GitHub.
2. Upload the contents of this folder to the repository (the `.github/workflows/android.yml` file must be included).
3. Open the repository's **Actions** tab.
4. Select **Build Zero Panel APK** and tap **Run workflow**. A push to `main` also starts a build.
5. Wait for the run to finish successfully.
6. Open the completed run, scroll to **Artifacts**, and download `ZeroPanel-debug-apk`.
7. Extract the artifact ZIP. It contains `app-debug.apk`.
8. Open the APK on your Android 13 phone and follow Android's install prompt.

This workflow builds a debug APK. It is suitable for testing and is not a Play Store release.
