from __future__ import annotations

from collections.abc import Mapping
from dataclasses import dataclass
from typing import Any

import httpx

from .config import ClientConfig
from .endpoints import ROUTE_CANDIDATES
from .exceptions import ConfigurationError, UnsupportedOperationError
from .network import SyncTransport


@dataclass(frozen=True, slots=True)
class EndpointSpec:
    method: str
    path: str


class _Operations:
    def __init__(self, client: Client, namespace: str):
        self._client, self._namespace = client, namespace

    def call(
        self,
        operation: str,
        *,
        params: Mapping[str, Any] | None = None,
        data: Any = None,
        auth: bool = True,
    ) -> Any:
        return self._client.operation(
            f"{self._namespace}.{operation}", params=params, data=data, auth=auth
        )


class _Auth(_Operations):
    def __init__(self, c):
        super().__init__(c, "auth")

    def login(self, payload: Mapping[str, Any]) -> Any:
        result = self.call("login", data=dict(payload), auth=False)
        field = self._client.config.session_field
        if isinstance(result, dict) and result.get(field):
            self._client.set_session(str(result[field]))
        return result

    def restore_session(self, session_id: str) -> None:
        self._client.set_session(session_id)

    def logout(self) -> Any:
        result = self.call("logout", data={}, auth=True)
        self._client.clear_session()
        return result

    def is_authenticated(self) -> bool:
        return self._client.authenticated


class _Account(_Operations):
    def __init__(self, c):
        super().__init__(c, "account")

    def get(self, **kwargs):
        return self.call("get", **kwargs)

    def update(self, data: Mapping[str, Any], **kwargs):
        return self.call("update", data=data, **kwargs)


class _Community(_Operations):
    def __init__(self, c):
        super().__init__(c, "community")

    def search(self, query: str, **kwargs):
        return self.call("search", params={"q": query}, **kwargs)

    def joined(self, **kwargs):
        return self.call("joined", **kwargs)

    def get_info(self, community_id: str, **kwargs):
        return self.call("get_info", params={"communityId": community_id}, **kwargs)

    def join(self, community_id: str, data: Mapping[str, Any] | None = None, **kwargs):
        return self.call("join", params={"communityId": community_id}, data=data, **kwargs)

    def leave(self, community_id: str, data: Mapping[str, Any] | None = None, **kwargs):
        return self.call("leave", params={"communityId": community_id}, data=data, **kwargs)

    def subclient(self, community_id: str) -> SubClient:
        return SubClient(self._client, community_id)


class _Chat(_Operations):
    def __init__(self, c):
        super().__init__(c, "chat")

    def start_chat(self, data: Mapping[str, Any], **kwargs):
        return self.call("start_chat", data=data, **kwargs)

    def send_message(self, chat_id: str, data: Mapping[str, Any], **kwargs):
        return self.call("send_message", params={"chatId": chat_id}, data=data, **kwargs)

    def get_messages(self, chat_id: str, **kwargs):
        return self.call("get_messages", params={"chatId": chat_id}, **kwargs)

    def conversations(self, **kwargs):
        return self.call("conversations", **kwargs)


class _Wallet(_Operations):
    def __init__(self, c):
        super().__init__(c, "wallet")

    def get_info(self, **kwargs):
        return self.call("get_info", **kwargs)

    def get_history(self, **kwargs):
        return self.call("get_history", **kwargs)


class _Lottery(_Operations):
    def __init__(self, c):
        super().__init__(c, "lottery")

    def get_status(self, **kwargs):
        return self.call("get_status", **kwargs)

    def get_info(self, **kwargs):
        return self.call("get_info", **kwargs)

    def get_history(self, **kwargs):
        return self.call("get_history", **kwargs)

    def get_rewards(self, **kwargs):
        return self.call("get_rewards", **kwargs)

    def participate(self, data: Mapping[str, Any], *, confirm: bool = False, **kwargs):
        if not confirm:
            raise ValueError(
                "Lottery participation may change account state; pass confirm=True after checking the action"
            )
        return self.call("participate", data=data, **kwargs)


class _Users(_Operations):
    def __init__(self, c):
        super().__init__(c, "users")

    def search(self, query: str, **kwargs):
        return self.call("search", params={"q": query}, **kwargs)

    def get_profile(self, user_id: str, **kwargs):
        return self.call("get_profile", params={"userId": user_id}, **kwargs)


class _Media(_Operations):
    def __init__(self, c):
        super().__init__(c, "media")

    def call_upload(self, data: Any, **kwargs):
        return self.call("upload", data=data, **kwargs)


class _Moderation(_Operations):
    def __init__(self, c):
        super().__init__(c, "moderation")

    def report(self, data: Mapping[str, Any], **kwargs):
        return self.call("report", data=data, **kwargs)


class SubClient:
    """Community-scoped facade; every action needs a configured operation contract."""

    def __init__(self, client: Client, community_id: str):
        self.client, self.community_id = client, str(community_id)

    def check_in(self, data: Mapping[str, Any] | None = None, **kwargs):
        return self.client.operation(
            "community.check_in", params={"communityId": self.community_id}, data=data, **kwargs
        )

    def checkin_history(self, **kwargs):
        return self.client.operation(
            "community.checkin_history", params={"communityId": self.community_id}, **kwargs
        )

    def repair_check_in(self, data: Mapping[str, Any], *, confirm: bool = False, **kwargs):
        if not confirm:
            raise ValueError("Check-in repair may consume account resources; pass confirm=True")
        return self.client.operation(
            "community.repair_check_in",
            params={"communityId": self.community_id},
            data=data,
            **kwargs,
        )


class Client:
    """Synchronous Stubborn SDK.

    Routes discovered in the APK are not automatically executed. Configure each
    operation's HTTP method/path from an authorized protocol trace first.
    """

    def __init__(
        self,
        api_url: str | None = None,
        timeout: float = 30,
        *,
        config: ClientConfig | None = None,
        transport: httpx.BaseTransport | None = None,
    ):
        self.config = config or ClientConfig(
            api_url=api_url or ClientConfig().api_url, timeout=timeout
        )
        if api_url and config:
            raise ConfigurationError("Pass api_url or config, not both")
        headers = {"User-Agent": self.config.user_agent, **dict(self.config.default_headers)}
        self._transport = SyncTransport(
            self.config.api_url,
            self.config.timeout,
            self.config.verify_ssl,
            headers,
            self.config.max_get_retries,
            transport,
        )
        self._session: str | None = None
        self._endpoints: dict[str, EndpointSpec] = {}
        self.auth, self.account, self.community = _Auth(self), _Account(self), _Community(self)
        self.chat, self.wallet, self.lottery = _Chat(self), _Wallet(self), _Lottery(self)
        self.users, self.media, self.moderation = _Users(self), _Media(self), _Moderation(self)

    @property
    def authenticated(self) -> bool:
        return bool(self._session)

    @property
    def session_id(self) -> str | None:
        return self._session

    def set_session(self, session_id: str) -> None:
        if not session_id or not isinstance(session_id, str):
            raise ValueError("session_id must be a non-empty string")
        self._session = session_id

    def clear_session(self) -> None:
        self._session = None

    def configure_endpoint(self, operation: str, *, method: str, path: str) -> None:
        method = method.upper()
        if method not in {"GET", "POST", "PUT", "PATCH", "DELETE"}:
            raise ValueError("Unsupported HTTP method")
        if not path.startswith("/") or path.startswith("//"):
            raise ValueError("path must start with one slash")
        self._endpoints[operation] = EndpointSpec(method, path)

    def operation(self, name: str, *, params=None, data=None, auth: bool = True) -> Any:
        spec = self._endpoints.get(name)
        if spec is None:
            raise UnsupportedOperationError(
                f"Operation '{name}' has no verified endpoint contract. Configure it with configure_endpoint()."
            )
        return self.request(spec.method, spec.path, params=params, data=data, auth=auth)

    def request(
        self, method: str, path: str, *, params=None, data=None, auth: bool = True, headers=None
    ) -> Any:
        hdr = dict(headers or {})
        if auth and self._session:
            if not self.config.session_header:
                raise ConfigurationError(
                    "A session exists but session_header is unset; configure the verified auth header first"
                )
            hdr[self.config.session_header] = f"{self.config.session_prefix}{self._session}"
        return self._transport.request(method, path, params=params, json_data=data, headers=hdr)

    def route_candidates(self) -> dict[str, str]:
        return {k: v.path for k, v in ROUTE_CANDIDATES.items()}

    def close(self) -> None:
        self._transport.close()

    def __enter__(self):
        return self

    def __exit__(self, *_):
        self.close()
