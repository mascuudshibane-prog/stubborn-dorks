"""LotteryClient facade. Instances are exposed on ``Client.lottery``."""

from ..client import _Lottery as LotteryClient

__all__ = ["LotteryClient"]
