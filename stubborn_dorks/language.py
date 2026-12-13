"""Language preferences and pluggable message translation helpers."""
from __future__ import annotations
import inspect
from typing import Any, Callable

class LanguageAPI:
    def __init__(self, client): self._client = client
    def supported(self, **kwargs): return self._client.operation("language.supported", **kwargs)
    def get_settings(self, **kwargs): return self._client.operation("language.get_settings", **kwargs)
    def update_settings(self, payload: dict[str, Any], **kwargs):
        return self._client.operation("language.update_settings", data=payload, **kwargs)
    @staticmethod
    def translate(text: str, target: str, translator: Callable[..., Any], *, source: str | None = None):
        """Translate text through a caller-supplied provider; no hidden service is used."""
        result = translator(text, target=target, source=source)
        if inspect.isawaitable(result): raise TypeError("Use await LanguageAPI.translate_async() with an async translator")
        return result
    @staticmethod
    async def translate_async(text: str, target: str, translator: Callable[..., Any], *, source: str | None = None):
        result = translator(text, target=target, source=source)
        return await result if inspect.isawaitable(result) else result
