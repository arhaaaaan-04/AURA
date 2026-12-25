# AURA Service — backend foundation

This is a deliberately small, provider-independent FastAPI service for the AURA pilot.

## What exists

- `GET /health`: service liveness endpoint.
- `POST /v1/chat`: validated chat contract that returns HTTP 503 with a clear error until an AI provider adapter is implemented.
- Input length limits and rejection of unexpected request fields.
- Explicit CORS origin allowlist.
- No conversation persistence and no secrets in source control.

## Local development

Requires Python 3.11 or newer.

```bash
cd backend
python -m venv .venv
# Windows:
.venv\Scripts\activate
# macOS/Linux:
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload
```

Open `http://127.0.0.1:8000/docs` for the local API docs and `http://127.0.0.1:8000/health` for the health check.

Run tests:

```bash
pytest
```

## Before any public deployment

This is **not production-ready yet**. Before exposing it to the internet, implement and review:

1. Authentication and device/user authorization.
2. Per-user and per-device rate limits and abuse controls.
3. A real provider adapter with server-side secrets only.
4. Request timeouts, retry policy, output limits and safe error handling.
5. TLS, secure secret management, monitoring and cost limits.
6. Privacy notice, consent and data-retention decisions.

Do not put provider API keys in the Android app, Git repository, logs or client-side configuration.

## Provider integration boundary

Keep provider-specific code behind a small adapter interface. Select the first provider only after comparing current pricing, quotas, data handling and availability for the pilot. The Android app should call AURA's service contract, not a provider SDK directly.
