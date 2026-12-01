from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)


def test_health_is_public():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "ok"


def test_repository_endpoint_requires_bearer(monkeypatch):
    # Set a configured test key so the request reaches the auth check.
    # An unset backend key correctly returns 503 (configuration unavailable).
    monkeypatch.setattr("app.main.APP_ACCESS_KEY", "test-secret")
    response = client.get("/api/repos")
    assert response.status_code == 401


def test_repository_endpoint_rejects_wrong_key(monkeypatch):
    monkeypatch.setattr("app.main.APP_ACCESS_KEY", "test-secret")
    response = client.get("/api/repos", headers={"Authorization": "Bearer wrong"})
    assert response.status_code == 401



def test_dashboard_serves_codexdigital_web_interface():
    response = client.get("/")
    assert response.status_code == 200
    assert "CodexDigital-Perú" in response.text
    assert "Mis proyectos" in response.text


def test_dashboard_alias_serves_same_interface():
    response = client.get("/dashboard")
    assert response.status_code == 200
    assert response.headers["content-type"].startswith("text/html")
