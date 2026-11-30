# CodexDigital GitHub Projects API + Web Workspace

FastAPI service with the CodexDigital-Perú browser dashboard and a read-only GitHub repository API.

## Web interface

- `GET /` and `GET /dashboard` — responsive Spanish workspace (dashboard, repositories, task planner, review/security status, Creative Studio references, and connection status).
- `GET /health` — public deployment health check.
- `GET /api/repos?page=1&per_page=30` — repository list. Requires `Authorization: Bearer <APP_ACCESS_KEY>`.
- `GET /api/provider/status` — reports whether OpenAI is configured, without returning secrets; requires the backend bearer key.\n- `POST /api/tasks/run` — calls the OpenAI Responses API to generate a Spanish engineering plan. Requires the same bearer key and provider environment variables; validates bounded input and performs no repository writes.

The web dashboard is served by this same FastAPI service, so it uses same-origin requests. It does not store the prototype access key in localStorage or sessionStorage; the key remains in the current page memory and is cleared when the page is closed/refreshed.

## Deploy to Render

Keep the existing Render service connected to `main`; do not create a duplicate service.

- Root Directory: `backend/github-projects`
- Runtime: Python
- Build: `pip install -r requirements.txt`
- Start: `uvicorn app.main:app --host 0.0.0.0 --port $PORT`
- Health check: `/health`

Required Render environment variables (never commit real values):

- `APP_ACCESS_KEY`: random secret for controlled prototype testing.
- `GITHUB_TOKEN`: fine-grained read-only token for `accjail000-hub`, Metadata: Read-only.
- `GITHUB_OWNER=accjail000-hub`
- `AI_API_KEY`: API key for an OpenAI-compatible chat-completions provider (server-side only).
- `AI_API_BASE_URL`: provider API root, default `https://api.openai.com/v1`.
- `AI_MODEL`: provider model identifier.

## Validation

Run `pytest` from this directory. Tests cover health, dashboard routes, bearer authentication, provider configuration, request validation, and the AI route using a mocked provider response.

## Security / production readiness

- Never embed GitHub tokens, OAuth secrets, model API keys, or backend private keys in the APK or repository.
- Task drafts remain local to the browser session. The AI plan action sends the task to the authenticated backend; the provider key remains in Render. AI output is advisory and does not alter repositories, create commits, or run commands.
- Review/security is an interface placeholder until a verified review service is connected; it does not apply changes.
- The shared bearer key is prototype-only. Before public distribution, implement per-user OAuth/device authorization and server-managed sessions.
- Creative Studio repository links are references, not hosted model engines. Evaluate licenses, compute and isolation before integrating model execution.
