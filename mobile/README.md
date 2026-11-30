# ECC CodexDigital Mobile + Web

Android companion and responsive web workspace for CodexDigital-Perú.

## Milestone 0.5.0

- Spanish responsive web dashboard served by the existing FastAPI Render service at `/` and `/dashboard`.
- Home, GitHub repositories, session-only task planner, Review & Security status, Creative Studio references, and connection health.
- Read-only repository listing through the secured backend.
- Android Compose home screen links directly to the full web workspace.
- Android version 0.5.0 (versionCode 4).
- GitHub Actions compiles a debug APK and publishes it as a prerelease asset rather than an Actions artifact.

## Build / install

1. Open GitHub Actions → **Build ECC CodexDigital Android APK**.
2. Wait for the run to finish and open its GitHub prerelease.
3. Download the APK asset and install it on Android.

## Current boundaries

The web task planner stores tasks only in the current page session; it does not call an AI model. Review & Security is a UI/approval placeholder and does not run scans or write to GitHub. Creative Studio links point to upstream repositories and do not launch their models. Integrate these capabilities later through a secure backend.

Never embed GitHub tokens, model API keys, or backend secrets in the APK.
