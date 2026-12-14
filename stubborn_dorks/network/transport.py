from __future__ import annotations

import time
from collections.abc import Mapping
from typing import Any

import httpx

from ..exceptions import (
    APIError,
    InvalidSessionError,
    NetworkError,
    RateLimitError,
)

_RETRYABLE = {429, 502, 503, 504}


class SyncTransport:
    """HTTPX sync transport; only retries GET requests, never mutations."""

    def __init__(
        self,
        base_url: str,
        timeout: float = 30,
        verify: bool = True,
        headers: Mapping[str, str] | None = None,
        max_get_retries: int = 1,
        transport: httpx.BaseTransport | None = None,
    ):
        self.base_url = base_url.rstrip("/")
        self.max_get_retries = max_get_retries
        self.http = httpx.Client(
            base_url=self.base_url,
            timeout=timeout,
            verify=verify,
            headers=dict(headers or {}),
            transport=transport,
        )

    def request(
        self,
        method: str,
        path: str,
        *,
        params: Mapping[str, Any] | None = None,
        json_data: Any = None,
        headers: Mapping[str, str] | None = None,
    ) -> Any:
        method = method.upper()
        if not path.startswith("/") or path.startswith("//"):
            raise ValueError("path must be an absolute API path beginning with one slash")
        attempts = self.max_get_retries + 1 if method == "GET" else 1
        for attempt in range(attempts):
            try:
                response = self.http.request(
                    method, path, params=params, json=json_data, headers=headers
                )
            except httpx.TimeoutException as exc:
                if attempt + 1 < attempts:
                    time.sleep(min(0.25 * (2**attempt), 2))
                    continue
                raise NetworkError("Request timed out") from exc
            except httpx.HTTPError as exc:
                if attempt + 1 < attempts:
                    time.sleep(min(0.25 * (2**attempt), 2))
                    continue
                raise NetworkError(f"HTTP transport failed: {type(exc).__name__}") from exc
            if response.status_code in _RETRYABLE and attempt + 1 < attempts:
                try:
                    delay = min(
                        float(response.headers.get("Retry-After", 0.25 * (2**attempt))), 2.0
                    )
                except ValueError:
                    delay = min(0.25 * (2**attempt), 2.0)
                time.sleep(max(0, delay))
                continue
            return _decode(response)
        raise NetworkError("Request failed after retries")

    def close(self) -> None:
        self.http.close()


def _decode(response: httpx.Response) -> Any:
    try:
        payload = response.json() if response.content else {}
    except ValueError:
        payload = {"raw": response.text}
    if response.is_success:
        return payload
    message = (
        payload.get("message", payload.get("error", response.reason_phrase))
        if isinstance(payload, dict)
        else response.reason_phrase
    )
    if response.status_code in (401, 403):
        raise InvalidSessionError(str(message))
    if response.status_code == 429:
        raise RateLimitError(response.status_code, str(message), payload, dict(response.headers))
    raise APIError(response.status_code, str(message), payload, dict(response.headers))


class AsyncTransport:
    """Native async HTTPX transport with safe GET-only retries."""

    def __init__(
        self,
        base_url: str,
        timeout: float = 30,
        verify: bool = True,
        headers: Mapping[str, str] | None = None,
        max_get_retries: int = 1,
        transport: httpx.AsyncBaseTransport | None = None,
    ):
        self.base_url = base_url.rstrip("/")
        self.max_get_retries = max_get_retries
        self.http = httpx.AsyncClient(
            base_url=self.base_url,
            timeout=timeout,
            verify=verify,
            headers=dict(headers or {}),
            transport=transport,
        )

    async def request(
        self,
        method: str,
        path: str,
        *,
        params: Mapping[str, Any] | None = None,
        json_data: Any = None,
        headers: Mapping[str, str] | None = None,
    ) -> Any:
        import asyncio

        method = method.upper()
        if not path.startswith("/") or path.startswith("//"):
            raise ValueError("path must be an absolute API path beginning with one slash")
        attempts = self.max_get_retries + 1 if method == "GET" else 1
        for attempt in range(attempts):
            try:
                response = await self.http.request(
                    method, path, params=params, json=json_data, headers=headers
                )
            except httpx.TimeoutException as exc:
                if attempt + 1 < attempts:
                    await asyncio.sleep(min(0.25 * 2**attempt, 2))
                    continue
                raise NetworkError("Request timed out") from exc
            except httpx.HTTPError as exc:
                if attempt + 1 < attempts:
                    await asyncio.sleep(min(0.25 * 2**attempt, 2))
                    continue
                raise NetworkError(f"HTTP transport failed: {type(exc).__name__}") from exc
            if response.status_code in _RETRYABLE and attempt + 1 < attempts:
                try:
                    delay = min(float(response.headers.get("Retry-After", 0.25 * 2**attempt)), 2)
                except ValueError:
                    delay = 0.25
                await asyncio.sleep(max(0, delay))
                continue
            return _decode(response)
        raise NetworkError("Request failed after retries")

    async def aclose(self) -> None:
        await self.http.aclose()
