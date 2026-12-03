from fastapi.testclient import TestClient

from app.main import app


def test_health():

    with TestClient(app) as client:

        response = client.get("/api/v1/health")

        assert response.status_code == 200

        data = response.json()

        assert data["status"] == "UP"

        assert data["service"] == "PassJava AI Service"