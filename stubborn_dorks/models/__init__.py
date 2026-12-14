from __future__ import annotations

from collections.abc import Mapping
from dataclasses import dataclass, field
from typing import Any


@dataclass(slots=True)
class APIResponse:
    data: Any = None
    status_code: int | None = None
    headers: dict[str, str] = field(default_factory=dict)
    raw: Any = None

    @classmethod
    def from_value(cls, value: Any) -> APIResponse:
        return cls(data=value, raw=value)


@dataclass(slots=True)
class Resource:
    """Flexible resource model preserving fields unknown to this SDK version."""

    id: str | None = None
    data: dict[str, Any] = field(default_factory=dict)

    @classmethod
    def from_dict(cls, value: Mapping[str, Any]) -> Resource:
        raw = dict(value)
        ident = raw.pop("id", raw.pop("uid", raw.pop("userId", None)))
        return cls(str(ident) if ident is not None else None, raw)

    def get(self, key: str, default: Any = None) -> Any:
        return self.data.get(key, default)


@dataclass(slots=True)
class Session(Resource):
    pass


@dataclass(slots=True)
class User(Resource):
    pass


@dataclass(slots=True)
class Account(Resource):
    pass


@dataclass(slots=True)
class Community(Resource):
    pass


@dataclass(slots=True)
class CommunityMember(Resource):
    pass


@dataclass(slots=True)
class Chat(Resource):
    pass


@dataclass(slots=True)
class Message(Resource):
    pass


@dataclass(slots=True)
class Wallet(Resource):
    pass


@dataclass(slots=True)
class Transaction(Resource):
    pass


@dataclass(slots=True)
class Lottery(Resource):
    pass


@dataclass(slots=True)
class Reward(Resource):
    pass


@dataclass(slots=True)
class Media(Resource):
    pass


__all__ = [
    "APIResponse",
    "Account",
    "Chat",
    "Community",
    "CommunityMember",
    "Lottery",
    "Media",
    "Message",
    "Resource",
    "Reward",
    "Session",
    "Transaction",
    "User",
    "Wallet",
]
