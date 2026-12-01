from fastapi.testclient import TestClient
import httpx

from app import main


client = TestClient(main.app)


def auth_headers():
    return {"Authorization": "Bearer test-backend-key"}


def valid_task():
    return {
        "title": "Implementar integración",
        "project": "CodexDigital",
        "description": "Conectar el planificador con el proveedor de IA y validar su respuesta.",
        "acceptance_criteria": "Debe mostrar el plan y no escribir en GitHub.",
    }


def test_provider_status_never_exposes_key(monkeypatch):
    monkeypatch.setattr(main, "APP_ACCESS_KEY", "test-backend-key")
    monkeypatch.setattr(main, "AI_API_KEY", "super-secret-provider-key")
    monkeypatch.setattr(main, "AI_MODEL", "model-for-test")
    response = client.get("/api/provider/status", headers=auth_headers())
    assert response.status_code == 200
    assert response.json()["configured"] is True
    assert "super-secret-provider-key" not in response.text


def test_provider_status_requires_backend_auth(monkeypatch):
    monkeypatch.setattr(main, "APP_ACCESS_KEY", "test-backend-key")
    response = client.get("/api/provider/status")
    assert response.status_code == 401


def test_ai_route_returns_plan_without_repository_writes(monkeypatch):
    monkeypatch.setattr(main, "APP_ACCESS_KEY", "test-backend-key")
    monkeypatch.setattr(main, "AI_API_KEY", "provider-secret")
    monkeypatch.setattr(main, "AI_MODEL", "model-for-test")

    class FakeAsyncClient:
        def __init__(self, *args, **kwargs):
            pass

        async def __aenter__(self):
            return self

        async def __aexit__(self, *args):
            return False

        async def post(self, url, headers, json):
            assert url.endswith("/responses")
            assert headers["Authorization"] == "Bearer provider-secret"
            assert json["store"] is False
            request = httpx.Request("POST", url)
            return httpx.Response(
                200,
                json={"output_text": "1. Revisar el módulo\\n2. Añadir pruebas"},
                request=request,
            )

    monkeypatch.setattr(main.httpx, "AsyncClient", FakeAsyncClient)
    response = client.post("/api/tasks/run", headers=auth_headers(), json=valid_task())
    assert response.status_code == 200
    assert response.json()["status"] == "planned"
    assert response.json()["writes_performed"] == "false"
    assert "Añadir pruebas" in response.json()["plan"]


def test_ai_route_explains_missing_provider_configuration(monkeypatch):
    monkeypatch.setattr(main, "APP_ACCESS_KEY", "test-backend-key")
    monkeypatch.setattr(main, "AI_API_KEY", "")
    monkeypatch.setattr(main, "AI_MODEL", "")
    response = client.post("/api/tasks/run", headers=auth_headers(), json=valid_task())
    assert response.status_code == 503
    assert "AI_API_KEY" in response.json()["detail"]


def test_ai_route_maps_provider_auth_failure_without_leaking_secret(monkeypatch):
    monkeypatch.setattr(main, "APP_ACCESS_KEY", "test-backend-key")
    monkeypatch.setattr(main, "AI_API_KEY", "provider-secret")
    monkeypatch.setattr(main, "AI_MODEL", "model-for-test")

    class FakeAsyncClient:
        def __init__(self, *args, **kwargs):
            pass

        async def __aenter__(self):
            return self

        async def __aexit__(self, *args):
            return False

        async def post(self, url, headers, json):
            request = httpx.Request("POST", url)
            return httpx.Response(401, text="invalid key", request=request)

    monkeypatch.setattr(main.httpx, "AsyncClient", FakeAsyncClient)
    response = client.post("/api/tasks/run", headers=auth_headers(), json=valid_task())
    assert response.status_code == 502
    assert "provider-secret" not in response.text
