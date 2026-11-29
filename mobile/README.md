# ECC CodexDigital Mobile

Android companion app for the CodexDigital-Perú engineering workspace.

## Current milestone: 0.3.0

- Spanish Jetpack Compose dashboard with CodexDigital-Perú branding.
- Interactive module overview: GitHub projects, AI Tasks, Review & Security, and Video Studio.
- Each module displays its implementation status and the next engineering step.
- GitHub Actions builds a debug APK and publishes it as a GitHub prerelease asset (not an Actions artifact) to avoid the exhausted artifact-storage quota.

## Current limitation

This milestone is an interactive mobile shell and roadmap. It does **not** yet authenticate with GitHub, call an AI model, execute repository changes, or run video engines. Those integrations must be implemented and tested through a secure backend.

## Build and install

1. Open the repository's Actions tab.
2. Select **Build ECC CodexDigital Android APK** and run it on `main` or the feature branch.
3. Open the resulting GitHub prerelease and download the debug APK asset.
4. Install it on Android, allowing installation from the browser/files app when prompted.

## Security rules for upcoming integrations

- Never embed GitHub tokens, OAuth client secrets, model API keys, or backend private keys in the APK or repository.
- Use a backend (planned: FastAPI on Render) and least-privilege GitHub App permissions.
- Review/security must present diffs and findings; require explicit user approval before any write or merge.
- Keep video engines isolated behind server-side adapters and validate their licenses, dependencies, and resource needs before deployment.
