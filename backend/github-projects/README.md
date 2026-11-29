# CodexDigital GitHub Projects API (Phase 1)

FastAPI service for read-only repository listing from the configured GitHub owner.
The GitHub credential is stored server-side only.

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
   - `APP_ACCESS_KEY`: long random secret for controlled prototype testing.
   - `GITHUB_TOKEN`: fine-grained token for `accjail000-hub`, with **Metadata: Read-only**.
   - `GITHUB_OWNER=accjail000-hub`.
5. Deploy and test `/health`; then call `/api/repos` with the bearer key.

## Security / readiness

- Never put either secret in Android source, APK resources, GitHub commits, or screenshots.
- Prefer fine-grained, read-only tokens; never use a broad classic PAT if avoidable.
- Endpoint is read-only: no commits, pushes, merges, or workflow dispatch.
- Before distributing the APK, replace the prototype shared bearer key with per-user
  authentication (GitHub OAuth/device flow plus server-managed sessions). A shared
  key embedded in a public APK is not secure.
- Automated tests cover health and auth rejection. Run with `pytest`.
