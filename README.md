<div align="center">

# stubborn dorks

**Python SDK for exploring and integrating with the Stubborn community service**

[![Python](https://img.shields.io/badge/Python-3.10%2B-3776AB?logo=python&logoColor=white)](https://www.python.org/)
[![Tests](https://img.shields.io/badge/tests-mocked%20%2B%20local-success)](tests/)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Telegram](https://img.shields.io/badge/Telegram-Join%20Channel-26A5E4?logo=telegram&logoColor=white)](https://t.me/Altdorks)

[![Join Telegram](https://img.shields.io/badge/✈%20JOIN%20OUR%20TELEGRAM%20CHANNEL-@Altdorks-229ED9?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/Altdorks)

</div>

---

## Overview

`stubborn_dorks` is an extensible Python SDK for the Stubborn Android service observed in **Stubborn 7.0.33204**. It includes sync and async HTTP clients, explicit endpoint configuration, APK-observed route candidates, account/community/chat/wallet/blog facades, language helpers, a wiki adapter interface, WebSocket transport, SQLite caching, and checkpointed incremental synchronization.

> [!IMPORTANT]
> This is a reverse-engineering-assisted SDK, **not a claim that every private API is verified or guaranteed to work**. The supplied APK exposes route strings and application classes, but static inspection does not establish all HTTP methods, request bodies, response schemas, authentication signatures, or server-side permissions. Every operation must be configured from an authorized, observed request contract. No endpoint or request format is silently guessed.

## Install

```bash
python -m pip install stubborn-dorks
# Optional WebSocket support
python -m pip install 'stubborn-dorks[websocket]'
# Development and tests
python -m pip install -e '.[dev]'
```

## Quick start

```python
from stubborn_dorks import Client, ClientConfig

config = ClientConfig(api_url="https://service.stubbornn.app")
with Client(config=config) as api:
    print("APK route candidates:", len(api.route_candidates()))
    print("Authenticated:", api.auth.is_authenticated())
```

## Configure only verified requests

The SDK requires an explicit method/path contract before it sends an operation. This prevents a route string found in an APK from being misrepresented as a confirmed API specification.

```python
from stubborn_dorks import Client, ClientConfig

config = ClientConfig(
    api_url="https://service.stubbornn.app",
    # Fill these from your own authorized request trace, never guess them.
    session_header=None,
)

with Client(config=config) as api:
    api.configure_endpoint("community.joined", method="GET", path="/community/joined")
    # api.community.joined() now uses the explicitly configured contract.
```

### Authentication

```python
api.configure_endpoint("auth.login", method="POST", path="/auth/login")
result = api.auth.login({"<field-from-verified-request>": "<your-value>"})

# For an already-authorized session, configure the real header and prefix first:
# config.session_header = "<verified-header>"
# config.session_prefix = "<verified-prefix>"
# api.set_session("<your-own-session-value>")
```

Session IDs and passwords must never be committed to source control or printed in logs. The SDK does not bypass authentication, paid features, moderation, or service permissions.

## Feature guide

| Module | Included interface | Evidence / status |
|---|---|---|
| `auth`, `account` | Login/logout adapters, account get/update | Route strings observed; request contracts require verification |
| `community` | Search, joined list, info, join/leave, community-scoped client | Candidate routes observed; methods and payloads configurable |
| `chat` | Thread creation, messages, conversations, generic operation access | Chat/thread routes and UI classes observed; event schema unverified |
| `blog` | Feed, read, create, edit, comments, vote, delete adapters | Blog classes and `/blog`, `/blog-list`, `/feed/blog*` strings observed; contracts unverified |
| `wiki` | List/get/create/edit/submit adapter interface | No wiki HTTP route confirmed by this scan; configure only from a verified trace |
| `language` | Supported-language/settings adapters + pluggable translation helper | Language UI/classes and language-setting strings observed; translation provider is caller-supplied |
| `wallet` | Wallet and coin-history adapters | Wallet route strings observed; coin changes/purchases not assumed |
| `lottery` | Read adapters and guarded participation hook | Lottery UI/classes observed; no participation route confirmed |
| `users`, `media`, `moderation` | Profile/search, upload and report extension points | Contracts require verification |
| `websocket` | Generic WebSocket transport | `wss://ws.stubbornn.app/` observed; handshake/events unverified |
| `storage`, `sync` | SQLite JSON cache, atomic cursor + item persistence, incremental page runner | Local implementation; tested without live account data |

## Blog examples

Blog creation is supported as an SDK interface. Before calling it, inspect an authorized app request and configure its exact method, path, payload, and session behavior.

```python
api.configure_endpoint("blog.create", method="POST", path="<verified-path>")
api.configure_endpoint("blog.feed", method="GET", path="<verified-feed-path>")

feed = api.blog.feed(params={"<verified-query>": "<value>"})
created = api.blog.create({
    "<title-field-from-trace>": "My post",
    "<content-field-from-trace>": "Hello community!",
})
```

Blog editing, comments, voting, and deletion are exposed through the same explicit adapter. Deletion and voting require explicit confirmation flags.

## Chat and translation examples

```python
api.configure_endpoint("chat.send_message", method="POST", path="<verified-message-path>")
api.configure_endpoint("chat.get_messages", method="GET", path="<verified-message-list-path>")

api.chat.send_message("<chat-id>", {"<message-payload-from-trace>": "Hello"})
messages = api.chat.get_messages("<chat-id>")
```

Translate message text with a provider you choose. No hidden translator, unsupported Stubborn endpoint, or paid translation API is bundled.

```python
def my_translator(text, *, target, source=None):
    # Call your own translation service here.
    return f"[{target}] {text}"

translated = api.language.translate("Salaan!", "en", my_translator, source="so")
```

The library does not automatically read private chat history or translate messages in the background. Fetch and translate only content you are authorized to access, and display the translated text separately from the original.

## Wiki adapter

The supplied APK scan did not confirm a wiki HTTP route. The adapter exists so an integration can be added cleanly after a legitimate request trace or official specification is available; it intentionally has no guessed default route.

```python
api.configure_endpoint("wiki.create", method="POST", path="<verified-wiki-path>")
result = api.wiki.create({"<verified-field>": "<value>"})
```

## Powerful incremental sync

`SyncEngine` persists page items and the next cursor in one SQLite transaction. If a process stops after a committed page, the next run resumes from the stored cursor.

```python
from stubborn_dorks import SyncStore, SyncEngine

with SyncStore("stubborn-sync.sqlite3") as store:
    sync = SyncEngine(store)

    def fetch_page(cursor):
        # Replace with a verified API call and its actual response mapping.
        return {"items": [], "nextCursor": None}

    report = sync.run("community-feed", fetch_page, max_pages=50)
    print(report)  # {'pages': 1, 'items_saved': 0}
    saved = store.items("community-feed")
```

Sync is pull-based and caller-controlled: no background scraping, account farming, spam, or automatic coin manipulation is performed.

## Async client

```python
import asyncio
from stubborn_dorks import AsyncClient

async def main():
    async with AsyncClient() as api:
        api.configure_endpoint("blog.feed", method="GET", path="<verified-feed-path>")
        # feed = await api.blog.feed()

asyncio.run(main())
```

Async facades expose `await api.blog.create(...)`, `await api.wiki.get(...)`, `await api.chat.send_message(...)`, and other configured operation names.

## APK research summary

| Item | Finding |
|---|---|
| App package | `com.narci.esports` |
| App version | `7.0.33204` (version code `4008`) |
| Android bundle | `base.apk` + `arm64_v8a`, `en`, and `xxhdpi` split APKs |
| DEX files | 12 in `base.apk` |
| Service host string | `https://service.stubbornn.app/` |
| WebSocket host string | `wss://ws.stubbornn.app/` |
| Static route candidates | 107 unique paths in the original candidate inventory; expanded catalog also includes additional literal paths observed during this pass |
| Blog evidence | Blog post activities, `CreateBlogPostTask`, `/blog`, `/blog-list`, `/blog-category`, `/feed/blog*` strings |
| Language evidence | Language manager/service classes, content-language settings, supported-languages string |
| Wiki evidence | Wiki UI/model symbols exist, but this scan did not identify a confirmed wiki HTTP route |
| Live API validation | Not performed; no user credentials or private account session used |

### Why some features are marked unverified

A DEX string can be unused, stale, or part of a dependency. It does not prove the HTTP verb, required query parameters, request body, signing algorithm, session header, response model, rate limits, or server availability. The bundle was inspected at the DEX string / manifest-string level; this was not a full JADX decompilation or live protocol test. The SDK preserves that distinction.

## Security

- HTTPS and TLS certificate verification are enabled by default.
- Only GET requests may be retried automatically; state-changing requests are never retried automatically.
- Session values remain in memory and are not written to the cache.
- No hard-coded credentials, private keys, tokens, or bypasses are included.
- Destructive or account-changing helper operations require explicit confirmation.
- Use only your own account and requests permitted by the service.

## Development and verification

```bash
python -m compileall stubborn_dorks
pytest -q
python -m build
```

Tests use mocked/local transports. A passing test suite verifies the SDK's local behavior, **not** that Stubborn's private server endpoints are live or that every operation is accepted by the service.

## Project structure

```text
stubborn_dorks/
├── auth/ account/ community/ chat/ wallet/ users/
├── blog.py             # Blog operations
├── wiki.py             # Explicit wiki adapter
├── language.py         # Language settings + translator hook
├── sync.py             # SQLite checkpointed sync
├── client.py           # Synchronous client
├── async_client.py     # Asynchronous client
├── endpoints.py        # APK-observed route candidates
├── network/            # HTTP transports
├── storage/            # SQLite cache
├── websocket/          # Generic WebSocket transport
└── models/             # Typed resource models

docs/ research/ examples/ tests/
```

## Community

Questions, updates, and project discussion:

[![Telegram channel](https://img.shields.io/badge/Telegram-@Altdorks-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/Altdorks)

**Channel:** https://t.me/Altdorks

## License

MIT. See [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
