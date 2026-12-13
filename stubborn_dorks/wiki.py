"""Wiki facade. Wiki routes are not present in the scanned APK route strings.

All wiki operations are deliberately user-configured; this module does not invent
Stubborn endpoints or claim that Amino-compatible paths are supported.
"""
from __future__ import annotations
from typing import Any, Mapping

class WikiAPI:
    def __init__(self, client): self._client = client
    def list(self, *, params=None, **kwargs): return self._client.operation("wiki.list", params=params, **kwargs)
    def get(self, wiki_id: str, **kwargs): return self._client.operation("wiki.get", params={"wikiId": wiki_id}, **kwargs)
    def create(self, payload: Mapping[str, Any], **kwargs): return self._client.operation("wiki.create", data=dict(payload), **kwargs)
    def edit(self, wiki_id: str, payload: Mapping[str, Any], **kwargs):
        return self._client.operation("wiki.edit", params={"wikiId": wiki_id}, data=dict(payload), **kwargs)
    def submit(self, payload: Mapping[str, Any], **kwargs): return self._client.operation("wiki.submit", data=dict(payload), **kwargs)
