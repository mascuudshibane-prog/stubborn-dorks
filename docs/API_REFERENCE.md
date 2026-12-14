# API Reference

This reference documents the SDK that is implemented in this repository. Route strings discovered by static APK analysis are candidates, not verified HTTP contracts.

## Clients

### `Client`

`stubborn_dorks.Client`

```python
Client(api_url=None, timeout=30, *, config=None, transport=None)
```

- `api_url`: HTTPS API base URL.
- `timeout`: request timeout in seconds.
- `config`: optional `ClientConfig`.
- `transport`: optional `httpx.BaseTransport`.
- `close()`: closes the HTTP client.
- `route_candidates()`: returns candidate path strings.
- `subclient(community_id)`: creates a community-scoped `SubClient`.

### `AsyncClient`

`stubborn_dorks.AsyncClient`

```python
AsyncClient(api_url=None, timeout=30, *, config=None, transport=None)
```

- `aclose()`: closes the async HTTP client.
- `subclient(community_id)`: creates an `AsyncSubClient`.
- Supports `async with AsyncClient()`.

## Configuration

`ClientConfig` provides:

| Field | Default | Purpose |
|---|---|---|
| `api_url` | `https://service.stubbornn.app` | HTTPS base URL |
| `timeout` | `30.0` | Request timeout |
| `verify_ssl` | `True` | TLS verification |
| `max_get_retries` | `1` | Retry count for GET only |
| `default_headers` | `{}` | Headers for every request |
| `session_header` | `None` | Header carrying a configured session |
| `session_prefix` | `""` | Optional session value prefix |
| `session_field` | `"sid"` | Session field read from login responses |
| `user_agent` | `Stubborn-Dorks/1.0.0` | Default user agent |

## Endpoint Registration

```python
client.configure_endpoint("operation.name", method="GET", path="/verified/path")
```

Supported methods: `GET`, `POST`, `PUT`, `PATCH`, and `DELETE`.

Paths must begin with one slash. Operations remain unconfigured until registered. Mutations are never retried.

## Authentication and Sessions

`client.auth.login(payload)` sends the supplied payload to the configured `auth.login` endpoint with `auth=False`. If the response contains `config.session_field`, the value is stored in memory.

`client.auth.restore_session(session_id)`, `client.set_session(session_id)`, `client.clear_session()`, and `client.auth.logout()` manage the session.

The exact authentication header and login payload must be obtained from an authorized protocol trace.

## Operation Facades

| Facade | Implemented methods |
|---|---|
| `auth` | `login`, `logout`, `restore_session`, `is_authenticated` |
| `account` | `get`, `update` |
| `community` | `search`, `joined`, `get_info`, `join`, `leave`, `subclient` |
| `chat` | `start_chat`, `send_message`, `get_messages`, `conversations` |
| `wallet` | `get_info`, `get_history` |
| `lottery` | `get_status`, `get_info`, `get_history`, `get_rewards`, `participate` |
| `users` | `search`, `get_profile` |
| `media` | `call_upload` |
| `moderation` | `report` |

Every facade method invokes an operation name that must be registered first.

## Request Parameters

Facade methods add the following verified SDK-level parameter conventions:

| Method | SDK parameter behavior |
|---|---|
| `community.search(query)` | Sends `q=query` |
| `community.get_info(community_id)` | Sends `communityId` |
| `community.join/leave(community_id)` | Sends `communityId` |
| `chat.send_message(chat_id, data)` | Sends `chatId` and JSON data |
| `chat.get_messages(chat_id)` | Sends `chatId` |
| `users.search(query)` | Sends `q=query` |
| `users.get_profile(user_id)` | Sends `userId` |

These are SDK argument conventions, not claims that the service contract uses those names.

## Community Subclient

`SubClient.check_in()`, `checkin_history()`, `repair_check_in()` add `communityId` to their operation.

`repair_check_in(data, confirm=True)` and lottery `participate(..., confirm=True)` require explicit confirmation.

## Transport

The transport:

- retries GET requests up to `max_get_retries + 1` attempts;
- retries transport failures and status 429, 502, 503, and 504;
- never retries mutations;
- honors `Retry-After` with bounded delays;
- decodes JSON or returns a raw-text payload;
- raises typed exceptions for HTTP failures.

## WebSocket

`stubborn_dorks.websocket.WebSocketClient` is an optional generic transport. `WEBSOCKETS_AVAILABLE` reports whether the dependency is importable.

The SDK does not establish the Stubborn WebSocket event protocol or handshake.

## SQLite Cache

`SQLiteCache(path)` supports `set`, `get`, `delete`, and `close`.

- JSON values are stored only.
- Values have positive TTLs.
- Expired values are removed.
- Session IDs and passwords should not be stored.

## Models

Dataclasses provide flexible data containers and preserve unknown fields in `Resource.data`.

## Route Status

For the complete candidate list, use `ROUTE_CANDIDATES` or the [endpoint catalog](./USING_APK_ROUTE_CATALOG.md).

No candidate has a verified HTTP method or response contract unless separately documented in endpoint verification evidence.
