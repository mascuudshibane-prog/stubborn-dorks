# STUBBORN DORKS

**A Powerful, Configurable Python SDK for the Stubborn Service API**

Version `1.0.0` · Python `>=3.10` · MIT License

[![PyPI version](https://img.shields.io/pypi/v/stubborn-dorks.svg)](https://pypi.org/project/stubborn-dorks/)
[![Python versions](https://img.shields.io/pypi/pyversions/stubborn-dorks.svg)](https://pypi.org/project/stubborn-dorks/)
[![PyPI monthly downloads](https://img.shields.io/pypi/dm/stubborn-dorks.svg)](https://pypi.org/project/stubborn-dorks/)
[![Tests](https://github.com/mascuudshibane-prog/stubborn-dorks/actions/workflows/tests.yml/badge.svg)](https://github.com/mascuudshibane-prog/stubborn-dorks/actions/workflows/tests.yml)
[![PyPI publishing](https://github.com/mascuudshibane-prog/stubborn-dorks/actions/workflows/publish-to-pypi.yml/badge.svg)](https://github.com/mascuudshibane-prog/stubborn-dorks/actions/workflows/publish-to-pypi.yml)
[![License](https://img.shields.io/github/license/mascuudshibane-prog/stubborn-dorks.svg)](./LICENSE)

[![Telegram Updates](https://img.shields.io/badge/Telegram-Updates-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/Altdorks)
[![GitHub Repository](https://img.shields.io/badge/GitHub-Repository-B91C1C?style=for-the-badge&logo=github&logoColor=white)](https://github.com/mascuudshibane-prog/stubborn-dorks)
[![Latest Release](https://img.shields.io/badge/Latest-Release-991B1B?style=for-the-badge&logo=github&logoColor=white)](https://github.com/mascuudshibane-prog/stubborn-dorks/releases)
[![Python Version](https://img.shields.io/badge/Python-3.10%2B-DC2626?style=for-the-badge&logo=python&logoColor=white)](https://www.python.org/)
[![License](https://img.shields.io/badge/License-MIT-B91C1C?style=for-the-badge&logo=opensourceinitiative&logoColor=white)](./LICENSE)

[![Installation](https://img.shields.io/badge/Install-pip-991B1B?style=for-the-badge&logo=pypi&logoColor=white)](https://pypi.org/project/stubborn-dorks/)
[![Documentation](https://img.shields.io/badge/API-Reference-B91C1C?style=for-the-badge&logo=readthedocs&logoColor=white)](./docs/API_REFERENCE.md)
[![Issues](https://img.shields.io/badge/Issues-GitHub-DC2626?style=for-the-badge&logo=github&logoColor=white)](https://github.com/mascuudshibane-prog/stubborn-dorks/issues)
[![Contributions](https://img.shields.io/badge/Contributing-Guide-991B1B?style=for-the-badge&logo=git&logoColor=white)](./CONTRIBUTING.md)
[![Tests](https://img.shields.io/badge/Tests-Pytest-B91C1C?style=for-the-badge&logo=pytest&logoColor=white)](./tests/)

Stubborn Dorks is a Python SDK that provides synchronous and asynchronous HTTP clients, explicit endpoint configuration, authentication/session helpers, resource models, SQLite caching, and configurable account, community, chat, wallet, lottery, user, media, and moderation facades.

The package deliberately separates **implemented SDK behavior** from **unverified service contracts**. Route strings discovered in an Android package are retained as candidates; they are not converted into assumed HTTP methods or live API calls.

## Table of Contents

1. [Introduction](#introduction)
2. [Features](#supported-features)
3. [Supported Components](#supported-components)
4. [Installation](#installation)
5. [Requirements](#requirements)
6. [Quick Start](#quick-start)
7. [Configuration](#configuration)
8. [Authentication](#authentication)
9. [API Reference](#api-reference)
10. [Endpoint Catalog](#endpoint-catalog)
11. [Synchronous Client](#synchronous-client)
12. [Asynchronous Client](#asynchronous-client)
13. [Account](#account)
14. [Community](#community)
15. [Chat](#chat)
16. [Wallet](#wallet)
17. [Lottery](#lottery)
18. [Users](#users)
19. [Media](#media)
20. [Moderation](#moderation)
21. [WebSocket](#websocket)
22. [SQLite Storage](#sqlite-storage)
23. [Models](#models)
24. [Error Handling](#error-handling)
25. [Examples](#examples)
26. [Testing](#testing)
27. [Development](#development)
28. [Project Structure](#project-structure)
29. [Security](#security)
30. [Limitations](#limitations)
31. [Contributing](#contributing)
32. [Changelog](#changelog)
33. [License](#license)
34. [Telegram Updates](#telegram-updates)

## Introduction

The SDK is intended for applications that need a structured, configurable Python interface without taking undocumented service behavior for granted. Before a method can send a request, its operation name must be mapped to a verified HTTP method and path.

This fail-closed design prevents the package from inventing endpoints, payloads, session headers, or response schemas.

## Supported Features

### Core SDK

| Feature | Module | Status |
|---|---|---|
| Synchronous HTTP client | `stubborn_dorks.client` | Implemented and mock-tested |
| Asynchronous HTTP client | `stubborn_dorks.async_client` | Implemented and mock-tested |
| Client configuration | `stubborn_dorks.config` | Implemented |
| Endpoint registration | `Client.configure_endpoint()` | Implemented |
| Route candidates | `stubborn_dorks.endpoints` | Static APK evidence only |
| Typed exceptions | `stubborn_dorks.exceptions` | Implemented |

### Authentication

The authentication facade supports login payloads supplied by the application, configurable session extraction, in-memory session storage, logout, and session restoration. It does not infer the service's login fields or session header.

### API Modules

Account, community, chat, wallet, lottery, user, media, and moderation facades expose consistent operation helpers. Each operation remains inactive until configured with an authorized method and path.

### Networking

The HTTPX transport supports HTTPS-only API configuration, configurable timeouts and TLS verification, custom headers, GET-only retries, `Retry-After` handling, JSON decoding, and structured exceptions.

### Storage

`SQLiteCache` provides a local JSON cache with expiration. It is not used for passwords or session tokens.

### Developer Tools

The repository includes examples, unit tests, endpoint research, and a GitHub Actions workflow that tests supported Python versions.

## Supported Components

- `stubborn_dorks/client.py`
- `stubborn_dorks/async_client.py`
- `stubborn_dorks/config.py`
- `stubborn_dorks/endpoints.py`
- `stubborn_dorks/exceptions.py`
- `stubborn_dorks/auth/`
- `stubborn_dorks/account/`
- `stubborn_dorks/community/`
- `stubborn_dorks/chat/`
- `stubborn_dorks/wallet/`
- `stubborn_dorks/lottery/`
- `stubborn_dorks/users/`
- `stubborn_dorks/media/`
- `stubborn_dorks/moderation/`
- `stubborn_dorks/network/`
- `stubborn_dorks/storage/`
- `stubborn_dorks/models/`
- `stubborn_dorks/websocket/`

## Installation

```bash
python -m pip install stubborn-dorks
```

Development installation:

```bash
python -m pip install -e ".[dev]"
```

Optional WebSocket support:

```bash
python -m pip install "stubborn-dorks[websocket]"
```

## Requirements

- Python 3.10 or newer
- `httpx>=0.25,<1`
- Optional `websockets>=12`
- HTTPS API URLs

## Quick Start

```python
from stubborn_dorks import Client, ClientConfig

config = ClientConfig(
    api_url="https://service.stubbornn.app",
    timeout=30,
)

with Client(config=config) as client:
    client.configure_endpoint("account.get", method="GET", path="/account")
    # Replace with a path and method verified for your authorized service contract.
    result = client.account.get()
```

No live request is made unless an endpoint has been configured.

## Configuration

`ClientConfig` controls the API URL, timeout, TLS verification, custom headers, retry count, session header, session prefix, and session response field.

```python
from stubborn_dorks import ClientConfig

config = ClientConfig(
    api_url="https://service.stubbornn.app",
    timeout=20,
    verify_ssl=True,
    max_get_retries=2,
    session_header="X-Session-Id",
    session_prefix="",
    session_field="sid",
)
```

## Authentication

Session values are kept only in memory. No session token is printed, persisted, or sent unless a session header and session value are configured.

```python
client.configure_endpoint("auth.login", method="POST", path="/auth/login")
response = client.auth.login({"<verified-field>": "<your-value>"})

client.set_session("<verified-session-id>")

client.configure_endpoint("account.get", method="GET", path="/account")
account = client.account.get()
```

## API Reference

The detailed reference is in [docs/API_REFERENCE.md](./docs/API_REFERENCE.md).

It distinguishes implemented SDK operations, route candidates, and features that require additional protocol verification.

## Endpoint Catalog

APK-observed route strings are available through `ROUTE_CANDIDATES`. The catalog is static evidence; methods and contracts remain unverified.

```python
from stubborn_dorks import ROUTE_CANDIDATES

for path in ROUTE_CANDIDATES:
    print(path)
```

See [docs/ENDPOINT_VERIFICATION.md](./docs/ENDPOINT_VERIFICATION.md) and [docs/USING_APK_ROUTE_CATALOG.md](./docs/USING_APK_ROUTE_CATALOG.md).

## Synchronous Client

```python
from stubborn_dorks import Client

with Client() as client:
    client.configure_endpoint("community.joined", method="GET", path="/community/joined")
    joined = client.community.joined()
```

The synchronous client supports context manager setup and explicit `close()`.

## Asynchronous Client

```python
import asyncio
from stubborn_dorks import AsyncClient


async def main():
    async with AsyncClient() as client:
        client.configure_endpoint("account.get", method="GET", path="/account")
        account = await client.account.get()


asyncio.run(main())
```

## Account

```python
client.configure_endpoint("account.get", method="GET", path="/account")
client.configure_endpoint("account.update", method="PATCH", path="/account")

account = client.account.get()
updated = client.account.update({"<verified-field>": "<value>"})
```

## Community

```python
client.configure_endpoint("community.search", method="GET", path="/community/search")
client.configure_endpoint("community.joined", method="GET", path="/community/joined")

results = client.community.search("Dorks")
joined = client.community.joined()
```

## Chat

```python
client.configure_endpoint("chat.conversations", method="GET", path="/my-chats")
client.configure_endpoint("chat.get_messages", method="GET", path="/chat/thread")

conversations = client.chat.conversations()
messages = client.chat.get_messages("verified-chat-id")
```

## Wallet

```python
client.configure_endpoint("wallet.get_info", method="GET", path="/wallet")
wallet = client.wallet.get_info()
```

## Lottery

Lottery methods are configurable adapters. Participation and check-in repair require `confirm=True` because they may change account state.

```python
client.configure_endpoint("lottery.get_history", method="GET", path="/check-in/history")
history = client.lottery.get_history()

client.configure_endpoint("lottery.participate", method="POST", path="/<verified-path>")
result = client.lottery.participate({"<verified-field>": "<value>"}, confirm=True)
```

## Users

```python
client.configure_endpoint("users.search", method="GET", path="/user-profile/search")
client.configure_endpoint("users.get_profile", method="GET", path="/user-profile")

users = client.users.search("query")
profile = client.users.get_profile("verified-user-id")
```

## Media

```python
client.configure_endpoint(
    "media.upload", method="POST", path="/media/upload/target/community-theme-pack"
)
result = client.media.call_upload({"<verified-form-data>": "<value>"})
```

Media metadata and multipart encoding must be verified before use.

## Moderation

```python
client.configure_endpoint("moderation.report", method="POST", path="/<verified-report-path>")
result = client.moderation.report({"<verified-field>": "<value>"})
```

## WebSocket

Install the optional WebSocket extra, then provide an authorized URL and protocol configuration.

```python
from stubborn_dorks.websocket import WebSocketClient

ws = WebSocketClient("wss://ws.stubbornn.app/", headers={})
```

The generic transport does not assume the Stubborn handshake, event envelope, authentication, or heartbeat protocol.

## SQLite Storage

```python
from stubborn_dorks.storage import SQLiteCache

cache = SQLiteCache("stubborn-cache.db")
cache.set("community-info", {"id": "verified-id"}, ttl=300)

value = cache.get("community-info")
cache.close()
```

## Models

Flexible resource models include `APIResponse`, `Resource`, `Session`, `User`, `Account`, `Community`, `CommunityMember`, `Chat`, `Message`, `Wallet`, `Transaction`, `Lottery`, `Reward`, and `Media`.

Models preserve unknown fields instead of dropping them.

## Error Handling

| Exception | Purpose |
|---|---|
| `ConfigurationError` | Invalid SDK or session configuration |
| `UnsupportedOperationError` | Operation has no registered endpoint |
| `AuthenticationError` | Authentication failure |
| `InvalidSessionError` | Missing or rejected session |
| `APIError` | HTTP API failure |
| `RateLimitError` | HTTP 429 response |
| `NetworkError` | Transport or timeout failure |
| `ValidationError` | SDK input validation failure |
| `WebSocketError` | WebSocket transport failure |
| `LotteryError` | Lottery-specific operation failure |

## Examples

Examples are available in [`examples/`](./examples/):

- `basic.py`
- `async_usage.py`
- `configured_account.py`
- `lottery.py`

## Testing

```bash
python -m compileall stubborn_dorks
pytest -q
python -m build
```

The test suite uses `httpx.MockTransport` and does not require live credentials.

## Development

```bash
python -m pip install -e ".[dev]"
python -m compileall stubborn_dorks
pytest -q
python -m ruff check .
python -m build
python -m twine check --strict dist/*
```

## Automated Publishing

Releases are published by [`.github/workflows/publish-to-pypi.yml`](./.github/workflows/publish-to-pypi.yml) after a stable version tag is pushed. The workflow checks that the tag matches `pyproject.toml`, runs compilation, tests and Ruff on Python 3.10–3.13, builds a wheel and source distribution, and validates both distributions before publishing.

Publishing uses PyPI Trusted Publishing: GitHub Actions obtains a short-lived OIDC identity token, which PyPI verifies against the configured repository, workflow, and `pypi` environment. No PyPI API token or stored publishing secret is required. The publishing job runs only after every validation and build job succeeds.

To prepare a release:

1. Set the version in `pyproject.toml` to a new stable release that has not already been uploaded.
2. Commit and push the version change to `main`.
3. Create and push the matching tag, prefixed with `v` (for example, `v1.0.1` for version `1.0.1`).
4. GitHub Actions validates the tag and project metadata, runs checks, and builds the distributions.
5. After successful validation, GitHub Actions publishes the artifacts to PyPI.

Ordinary branch commits do not publish to PyPI. Manual workflow dispatch requires an existing stable version tag and applies the same checks; development, prerelease, and mismatched versions are rejected.

See [docs/PUBLISHING.md](./docs/PUBLISHING.md) for Trusted Publisher setup and the complete release procedure. The owner must register a pending PyPI publisher before the first release; the project is created when that publisher is first used successfully.

## Project Structure

```text
stubborn_dorks/
  account/ auth/ chat/ community/ lottery/ media/
  models/ moderation/ network/ storage/ users/ wallet/ websocket/
docs/
examples/
research/
tests/
```

## Security

See [SECURITY.md](./SECURITY.md). Keep real session IDs, credentials, private keys, and environment secrets outside source control.

## Limitations

- APK inspection supplies route candidates, not verified HTTP contracts.
- Live API testing is not claimed without authorized credentials and evidence.
- WebSocket event protocols are not assumed.
- Response schemas are not fabricated.
- State-changing operations require explicit endpoint configuration and safeguards.

## Contributing

See [CONTRIBUTING.md](./CONTRIBUTING.md) for the development and pull-request workflow.

## Changelog

See [CHANGELOG.md](./CHANGELOG.md).

## License

This project is licensed under the [MIT License](./LICENSE).

## Telegram Updates

Official project announcements and releases:

[![Telegram Updates](https://img.shields.io/badge/Telegram-Updates-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/Altdorks)
