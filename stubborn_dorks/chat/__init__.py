"""ChatClient facade. Instances are exposed on ``Client.chat``."""

from ..client import _Chat as ChatClient

__all__ = ["ChatClient"]
