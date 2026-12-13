"""MediaClient facade. Instances are exposed on ``Client.media``."""

from ..client import _Media as MediaClient

__all__ = ["MediaClient"]
