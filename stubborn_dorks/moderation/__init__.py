"""ModerationClient facade. Instances are exposed on ``Client.moderation``."""

from ..client import _Moderation as ModerationClient

__all__ = ["ModerationClient"]
