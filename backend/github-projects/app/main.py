import hmac
import os
from typing import Any

import httpx
from fastapi import Depends, FastAPI, Header, HTTPException, Query
from fastapi.middleware.cors import CORSMiddleware

APP_ACCESS_KEY = os.getenv("APP_ACCESS_KEY", "")
GITHUB_TOKEN = os.getenv("GITHUB_TOKEN", "")
GITHUB_OWNER = os.getenv("GITHUB_OWNER", "accjail000-hub")
GITHUB_API = "https://api.github.com"

app = FastAPI(title="CodexDigital GitHub Projects API", version="0.1.0")

# Android native requests generally have no browser Origin. Restrict web origins
# when a web dashboard is added; authentication is enforced independently.
app.add_middleware(
    CORSMiddleware,
    allow_origins=os.getenv("CORS_ORIGINS", "https://github.com").split(","),
    allow_credentials=False,
    allow_methods=["GET"],
    allow_headers=["Authorization", "Content-Type"],
)


def require_app_key(authorization: str | None = Header(default=None)) -> None:
    if not APP_ACCESS_KEY:
        raise HTTPException(status_code=503, detail="Backend access key is not configured")
    scheme, _, supplied = (authorization or "").partition(" ")
    if scheme.lower() != "bearer" or not supplied or not hmac.compare_digest(supplied, APP_ACCESS_KEY):
        raise HTTPException(status_code=401, detail="Unauthorized")


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "ok", "service": "codexdigital-github-projects"}


@app.get("/api/repos", dependencies=[Depends(require_app_key)])
async def list_repositories(
    page: int = Query(default=1, ge=1, le=10),
    per_page: int = Query(default=30, ge=1, le=100),
) -> dict[str, Any]:
    if not GITHUB_TOKEN:
        raise HTTPException(status_code=503, detail="GitHub token is not configured on the server")

    headers = {
        "Accept": "application/vnd.github+json",
        "Authorization": f"Bearer {GITHUB_TOKEN}",
        "X-GitHub-Api-Version": "2022-11-28",
    }
    params = {"per_page": per_page, "page": page, "sort": "updated"}
    async with httpx.AsyncClient(timeout=20.0) as client:
        response = await client.get(
            f"{GITHUB_API}/users/{GITHUB_OWNER}/repos",
            headers=headers,
            params={**params, "type": "owner"},
        )
        if response.status_code == 404:
            # Accounts may be organizations; use the owner-scoped endpoint.
            response = await client.get(
                f"{GITHUB_API}/orgs/{GITHUB_OWNER}/repos",
                headers=headers,
                params={**params, "type": "all"},
            )
        if response.status_code == 401:
            raise HTTPException(status_code=502, detail="GitHub server token is invalid or expired")
        if response.status_code == 403:
            raise HTTPException(status_code=502, detail="GitHub denied access; check token permissions or rate limit")
        if not response.is_success:
            raise HTTPException(status_code=502, detail="GitHub repository query failed")

    repos = response.json()
    return {
        "owner": GITHUB_OWNER,
        "page": page,
        "per_page": per_page,
        "repositories": [
            {
                "id": item["id"],
                "name": item["name"],
                "full_name": item["full_name"],
                "private": item["private"],
                "description": item.get("description"),
                "default_branch": item.get("default_branch"),
                "updated_at": item.get("updated_at"),
                "html_url": item["html_url"],
            }
            for item in repos
        ],
    }
