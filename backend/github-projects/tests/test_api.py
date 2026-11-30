from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)


def test_health_is_public():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "ok"


def test_repository_endpoint_requires_bearer():
    response = client.get("/api/repos")
    assert response.status_code == 401


def test_repository_endpoint_rejects_wrong_key(monkeypatch):
    monkeypatch.setattr("app.main.APP_ACCESS_KEY", "test-secret")
    response = client.get("/api/repos", headers={"Authorization": "Bearer wrong"})
    assert response.status_code == 401
