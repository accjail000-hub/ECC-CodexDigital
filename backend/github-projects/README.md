# CodexDigital GitHub Projects API (Phase 1)

Minimal FastAPI service to return repositories from the configured GitHub owner.
The GitHub token is held server-side only.

## Endpoints

- `GET /health` — public deployment health check.
- `GET /api/repos?page=1&per_page=30` — repository list. Requires
  `Authorization: Bearer <APP_ACCESS_KEY>`.

## Deploy to Render

1. Create a **New Web Service** from this repository.
2. Set Root Directory to `backend/github-projects`.
3. Runtime: Python; Build: `pip install -r requirements.txt`; Start:
   `uvicorn app.main:app --host 0.0.0.0 --port $PORT`.
4. Add environment variables in Render (never commit real values):
   - `APP_ACCESS_KEY`: long random secret for the app-to-backend request.
   - `GITHUB_TOKEN`: fine-grained GitHub token scoped to this owner/repository set,
     with **Metadata: Read-only** and **Contents: Read-only** only if file previews
     are added later. For listing repositories, Metadata read is sufficient.
   - `GITHUB_OWNER=accjail000-hub`.
5. Deploy and test `/health`; then call `/api/repos` with the bearer key.

## Security boundary

- Never put `GITHUB_TOKEN` or `APP_ACCESS_KEY` in Android source, APK resources,
  GitHub commits, or screenshots.
- Do not use a broad classic PAT if a fine-grained token can be used.
- This endpoint is read-only: no commit, push, merge, or workflow dispatch.
- Before wiring the Android client, add an authenticated user/session mechanism
  rather than distributing one shared app key in a public APK. The shared bearer
  key is only suitable for a controlled prototype/private test.
