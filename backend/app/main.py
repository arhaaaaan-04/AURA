from __future__ import annotations

import os
from typing import Literal

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, ConfigDict, Field

APP_VERSION = "0.1.0"
MAX_INPUT_CHARS = int(os.getenv("AURA_MAX_INPUT_CHARS", "4000"))
ALLOWED_ORIGINS = [
    origin.strip()
    for origin in os.getenv("AURA_ALLOWED_ORIGINS", "http://localhost:3000").split(",")
    if origin.strip()
]

app = FastAPI(
    title="AURA Service",
    version=APP_VERSION,
    description="Provider-independent API foundation for AURA. AI is disabled until configured.",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=ALLOWED_ORIGINS,
    allow_credentials=False,
    allow_methods=["GET", "POST"],
    allow_headers=["Content-Type", "Authorization"],
)


class ChatRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")
    message: str = Field(min_length=1, max_length=MAX_INPUT_CHARS)
    response_mode: Literal["voice", "text"] = "voice"


class ChatResponse(BaseModel):
    status: Literal["not_configured"]
    message: str


@app.get("/health")
async def health() -> dict[str, str]:
    """Liveness check. Does not expose secrets or provider configuration."""
    return {"status": "ok", "service": "aura-service", "version": APP_VERSION}


@app.post("/v1/chat", response_model=ChatResponse)
async def chat(request: ChatRequest) -> ChatResponse:
    """Stable chat contract; deliberately unavailable until a provider is configured."""
    if not request.message.strip():
        raise HTTPException(status_code=422, detail="Message cannot be blank.")
    raise HTTPException(
        status_code=503,
        detail={
            "code": "AI_PROVIDER_NOT_CONFIGURED",
            "message": "AURA's AI service is not connected yet.",
        },
    )
