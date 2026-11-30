from fastapi.testclient import TestClient

from app import main


client = TestClient(main.app)


def test_task_runner_requires_backend_key(monkeypatch):
    monkeypatch.setattr(main, "APP_ACCESS_KEY", "test-secret")
    response = client.post(
        "/api/tasks/run",
        json={"title": "Tarea técnica", "description": "Implementar y validar una función"},
    )
    assert response.status_code == 401


def test_task_runner_requires_ai_provider_config(monkeypatch):
    monkeypatch.setattr(main, "APP_ACCESS_KEY", "test-secret")
    monkeypatch.setattr(main, "AI_API_KEY", "")
    monkeypatch.setattr(main, "AI_MODEL", "")
    response = client.post(
        "/api/tasks/run",
        headers={"Authorization": "Bearer test-secret"},
        json={"title": "Tarea técnica", "description": "Implementar y validar una función"},
    )
    assert response.status_code == 503
    assert "AI_API_KEY" in response.json()["detail"]


def test_task_runner_rejects_overlong_description(monkeypatch):
    monkeypatch.setattr(main, "APP_ACCESS_KEY", "test-secret")
    response = client.post(
        "/api/tasks/run",
        headers={"Authorization": "Bearer test-secret"},
        json={"title": "Tarea técnica", "description": "x" * 8001},
    )
    assert response.status_code == 422
