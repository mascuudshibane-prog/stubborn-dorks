"""Blog operations backed by explicitly configured Stubborn request contracts."""
from __future__ import annotations
from typing import Any, Mapping

class BlogAPI:
    def __init__(self, client): self._client = client
    def feed(self, *, params=None, **kwargs): return self._client.operation("blog.feed", params=params, **kwargs)
    def get(self, blog_id: str, *, params=None, **kwargs):
        return self._client.operation("blog.get", params={**(params or {}), "blogId": blog_id}, **kwargs)
    def create(self, payload: Mapping[str, Any], **kwargs):
        """Create a blog post. Configure blog.create from a verified request trace first."""
        return self._client.operation("blog.create", data=dict(payload), **kwargs)
    def edit(self, blog_id: str, payload: Mapping[str, Any], **kwargs):
        return self._client.operation("blog.edit", params={"blogId": blog_id}, data=dict(payload), **kwargs)
    def delete(self, blog_id: str, *, confirm: bool = False, **kwargs):
        if not confirm: raise ValueError("Deleting a blog is destructive; pass confirm=True")
        return self._client.operation("blog.delete", params={"blogId": blog_id}, **kwargs)
    def comments(self, blog_id: str, *, params=None, **kwargs):
        return self._client.operation("blog.comments", params={**(params or {}), "blogId": blog_id}, **kwargs)
    def comment(self, blog_id: str, payload: Mapping[str, Any], **kwargs):
        return self._client.operation("blog.comment", params={"blogId": blog_id}, data=dict(payload), **kwargs)
    def vote(self, blog_id: str, payload: Mapping[str, Any], *, confirm: bool = False, **kwargs):
        if not confirm: raise ValueError("Voting changes account state; pass confirm=True")
        return self._client.operation("blog.vote", params={"blogId": blog_id}, data=dict(payload), **kwargs)
