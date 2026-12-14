from __future__ import annotations

from collections.abc import Mapping
from typing import Any

import httpx

from .client import EndpointSpec
from .config import ClientConfig
from .endpoints import ROUTE_CANDIDATES
from .exceptions import ConfigurationError, UnsupportedOperationError
from .network import AsyncTransport


class _AsyncGroup:
    def __init__(self, client: AsyncClient, namespace: str):
        self.client, self.namespace = client, namespace

    async def call(self, operation: str, *, params=None, data=None, auth=True):
        return await self.client.operation(
            f"{self.namespace}.{operation}", params=params, data=data, auth=auth
        )

    def __getattr__(self, operation: str):
        async def invoke(*args, **kwargs):
            confirm = kwargs.pop("confirm", None)
            if operation in {"participate", "repair_check_in"} and confirm is not True:
                raise ValueError(f"{operation} changes account state; pass confirm=True")
            params = kwargs.pop("params", None)
            data = kwargs.pop("data", None)
            if operation == "search":
                query = args[0] if args else kwargs.pop("query", None)
                if query is None:
                    raise TypeError("search() requires a query")
                params = {**(params or {}), "q": query}
            elif operation == "get_info":
                community_id = args[0] if args else kwargs.pop("community_id", None)
                if community_id is None:
                    raise TypeError("get_info() requires community_id")
                params = {**(params or {}), "communityId": community_id}
            elif operation == "get_profile":
                user_id = args[0] if args else kwargs.pop("user_id", None)
                if user_id is None:
                    raise TypeError("get_profile() requires user_id")
                params = {**(params or {}), "userId": user_id}
            elif operation in {"join", "leave"}:
                community_id = args[0] if args else kwargs.pop("community_id", None)
                if community_id is None:
                    raise TypeError(f"{operation}() requires community_id")
                params = {**(params or {}), "communityId": community_id}
                if len(args) > 1 and data is None:
                    data = args[1]
            elif operation == "get_messages":
                chat_id = args[0] if args else kwargs.pop("chat_id", None)
                if chat_id is None:
                    raise TypeError("get_messages() requires chat_id")
                params = {**(params or {}), "chatId": chat_id}
            elif operation == "send_message":
                chat_id = args[0] if args else kwargs.pop("chat_id", None)
                if chat_id is None:
                    raise TypeError("send_message() requires chat_id")
                params = {**(params or {}), "chatId": chat_id}
                if len(args) > 1 and data is None:
                    data = args[1]
            elif args and data is None:
                data = args[0]
            auth = kwargs.pop("auth", True)
            if kwargs:
                raise TypeError(f"Unexpected arguments: {', '.join(kwargs)}")
            return await self.call(operation, params=params, data=data, auth=auth)

        return invoke


class _AsyncAuth(_AsyncGroup):
    def __init__(self, c):
        super().__init__(c, "auth")

    async def login(self, payload: Mapping[str, Any]):
        result = await self.call("login", data=dict(payload), auth=False)
        field = self.client.config.session_field
        if isinstance(result, dict) and result.get(field):
            self.client.set_session(str(result[field]))
        return result

    def restore_session(self, session_id: str):
        self.client.set_session(session_id)

    async def logout(self):
        result = await self.call("logout", data={}, auth=True)
        self.client.clear_session()
        return result

    def is_authenticated(self):
        return self.client.authenticated


class AsyncClient:
    """Native async SDK with the same endpoint configuration as Client."""

    def __init__(
        self,
        api_url: str | None = None,
        timeout: float = 30,
        *,
        config: ClientConfig | None = None,
        transport: httpx.AsyncBaseTransport | None = None,
    ):
        self.config = config or ClientConfig(
            api_url=api_url or ClientConfig().api_url, timeout=timeout
        )
        if api_url and config:
            raise ConfigurationError("Pass api_url or config, not both")
        headers = {"User-Agent": self.config.user_agent, **dict(self.config.default_headers)}
        self._transport = AsyncTransport(
            self.config.api_url,
            self.config.timeout,
            self.config.verify_ssl,
            headers,
            self.config.max_get_retries,
            transport,
        )
        self._session: str | None = None
        self._endpoints: dict[str, EndpointSpec] = {}
        self.auth = _AsyncAuth(self)
        self.account = _AsyncGroup(self, "account")
        self.community = _AsyncGroup(self, "community")
        self.chat = _AsyncGroup(self, "chat")
        self.wallet = _AsyncGroup(self, "wallet")
        self.lottery = _AsyncGroup(self, "lottery")
        self.users = _AsyncGroup(self, "users")
        self.media = _AsyncGroup(self, "media")
        self.moderation = _AsyncGroup(self, "moderation")

    @property
    def authenticated(self):
        return bool(self._session)

    def set_session(self, session_id: str):
        if not session_id:
            raise ValueError("session_id must not be empty")
        self._session = session_id

    def clear_session(self):
        self._session = None

    def configure_endpoint(self, operation: str, *, method: str, path: str):
        method = method.upper()
        if method not in {"GET", "POST", "PUT", "PATCH", "DELETE"}:
            raise ValueError("Unsupported HTTP method")
        if not path.startswith("/") or path.startswith("//"):
            raise ValueError("path must start with one slash")
        self._endpoints[operation] = EndpointSpec(method, path)

    async def operation(self, name: str, *, params=None, data=None, auth=True):
        spec = self._endpoints.get(name)
        if spec is None:
            raise UnsupportedOperationError(
                f"Operation '{name}' has no verified endpoint contract. Configure it with configure_endpoint()."
            )
        return await self.request(spec.method, spec.path, params=params, data=data, auth=auth)

    async def request(self, method, path, *, params=None, data=None, auth=True, headers=None):
        hdr = dict(headers or {})
        if auth and self._session:
            if not self.config.session_header:
                raise ConfigurationError("session_header is not configured")
            hdr[self.config.session_header] = f"{self.config.session_prefix}{self._session}"
        return await self._transport.request(
            method, path, params=params, json_data=data, headers=hdr
        )

    def route_candidates(self):
        return {k: v.path for k, v in ROUTE_CANDIDATES.items()}

    def subclient(self, community_id: str):
        return AsyncSubClient(self, community_id)

    async def aclose(self):
        await self._transport.aclose()

    async def __aenter__(self):
        return self

    async def __aexit__(self, *_):
        await self.aclose()


class AsyncSubClient:
    """Async community-scoped operations; contracts must be configured first."""

    def __init__(self, client: AsyncClient, community_id: str):
        self.client, self.community_id = client, str(community_id)

    async def check_in(self, data=None):
        return await self.client.operation(
            "community.check_in", params={"communityId": self.community_id}, data=data
        )

    async def checkin_history(self):
        return await self.client.operation(
            "community.checkin_history", params={"communityId": self.community_id}
        )

    async def repair_check_in(self, data, *, confirm: bool = False):
        if not confirm:
            raise ValueError("Check-in repair may consume account resources; pass confirm=True")
        return await self.client.operation(
            "community.repair_check_in", params={"communityId": self.community_id}, data=data
        )
