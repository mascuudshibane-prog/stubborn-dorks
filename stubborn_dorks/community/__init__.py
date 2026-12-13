"""CommunityClient facade. Instances are exposed on ``Client.community``."""

from ..client import _Community as CommunityClient

__all__ = ["CommunityClient"]
