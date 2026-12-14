from __future__ import annotations

from typing import Any


class StubbornDorksError(Exception):
    """Base exception for the SDK."""


class ConfigurationError(StubbornDorksError):
    """Invalid client or endpoint configuration."""


class UnsupportedOperationError(StubbornDorksError):
    """Raised when an operation has no verified/configured request contract."""


class AuthenticationError(StubbornDorksError):
    """Authentication failed or credentials were rejected."""


class InvalidSessionError(AuthenticationError):
    """The supplied session was rejected or expired."""


class NetworkError(StubbornDorksError):
    """A transport-level error occurred."""


class APIError(StubbornDorksError):
    """An HTTP API response indicated failure."""

    def __init__(
        self,
        status_code: int,
        message: str,
        payload: Any = None,
        headers: dict[str, str] | None = None,
    ):
        self.status_code = status_code
        self.payload = payload
        self.headers = headers or {}
        super().__init__(f"Stubborn API HTTP {status_code}: {message}")


class RateLimitError(APIError):
    """The API returned HTTP 429."""


class ValidationError(StubbornDorksError):
    """Local input validation failed."""


class WebSocketError(StubbornDorksError):
    """WebSocket transport or protocol error."""


class LotteryError(StubbornDorksError):
    """Lottery-related SDK error."""
