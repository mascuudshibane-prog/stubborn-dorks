"""WalletClient facade. Instances are exposed on ``Client.wallet``."""

from ..client import _Wallet as WalletClient

__all__ = ["WalletClient"]
