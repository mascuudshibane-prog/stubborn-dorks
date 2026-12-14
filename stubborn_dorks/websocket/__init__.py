from __future__ import annotations

from typing import Any

from ..exceptions import WebSocketError


class WebSocketClient:
    """Optional WebSocket wrapper. Supply the URL and auth headers yourself.

    APK strings reveal a WebSocket host, but not the message envelope, handshake
    authentication, heartbeat, or reconnect protocol. This class intentionally
    does not guess those details.
    """

    def __init__(self, url: str, *, headers: dict[str, str] | None = None):
        if not url.startswith("wss://"):
            raise ValueError("WebSocket URL must use wss://")
        self.url, self.headers, self._connection = url, headers or {}, None

    async def connect(self):
        try:
            import websockets
        except ImportError as exc:
            raise WebSocketError("Install stubborn-dorks[websocket]") from exc
        try:
            self._connection = await websockets.connect(self.url, additional_headers=self.headers)
        except TypeError:
            self._connection = await websockets.connect(self.url, extra_headers=self.headers)
        except Exception as exc:
            raise WebSocketError(f"WebSocket connection failed: {type(exc).__name__}") from exc
        return self

    async def send(self, message: str | bytes):
        if self._connection is None:
            raise WebSocketError("Connect before sending")
        await self._connection.send(message)

    async def recv(self) -> Any:
        if self._connection is None:
            raise WebSocketError("Connect before receiving")
        return await self._connection.recv()

    async def close(self):
        if self._connection is not None:
            await self._connection.close()
            self._connection = None
