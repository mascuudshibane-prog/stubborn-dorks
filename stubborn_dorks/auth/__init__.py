"""AuthClient facade. Instances are exposed on ``Client.auth``."""

from ..client import _Auth as AuthClient

__all__ = ["AuthClient"]
