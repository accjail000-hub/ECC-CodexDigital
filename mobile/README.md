# ECC CodexDigital Mobile

Android companion app for the ECC CodexDigital developer workspace.

## Current milestone

This is the first Android shell:
- Jetpack Compose UI in Spanish.
- Project dashboard placeholder.
- GitHub Actions workflow to build a debug APK.

It does **not** yet connect to GitHub, call an AI model, execute code, or build other projects. Those capabilities require a secure backend and explicit integrations.

## Build

The APK is built by GitHub Actions from `mobile/android`.

1. Open the repository's Actions tab.
2. Select **Build ECC CodexDigital Android APK**.
3. Run the workflow on `main`.
4. Download the `ecc-codexdigital-debug-apk` artifact from the completed run.
5. Install the APK on your Android device (allow installation from the browser/files app when prompted).

Never place GitHub personal access tokens, model API keys, or backend secrets inside the APK or repository. Later integrations must use a backend and least-privilege credentials.
