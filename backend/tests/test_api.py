from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)


def test_health_is_available():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "ok"
    assert response.json()["service"] == "aura-service"


def test_chat_is_explicitly_unavailable_until_provider_setup():
    response = client.post("/v1/chat", json={"message": "Hello AURA"})
    assert response.status_code == 503
    assert response.json()["detail"]["code"] == "AI_PROVIDER_NOT_CONFIGURED"


def test_chat_rejects_blank_message():
    response = client.post("/v1/chat", json={"message": "   "})
    assert response.status_code == 422


def test_chat_rejects_unknown_fields():
    response = client.post(
        "/v1/chat",
        json={"message": "Hello", "store_history": True},
    )
    assert response.status_code == 422
