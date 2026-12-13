# Anarchy Dorks source analysis

The supplied `anarchy dorks.zip` contains a top-level `Anarchy Dorks/` project with 48 archive entries and 30 Python source files. The package includes sync/async clients, community SubClient facades, signing, config, exceptions, WebSocket support, a legacy tree, examples, tests, README, pyproject metadata, MIT license and third-party notices.

## Main implementation findings

- `anarchy_dorks/core/client.py`: sync client, request construction, login, account, wallet, community list, chat and SubClient factory.
- `core/async_client.py`: async wrapper built using `asyncio.to_thread` around the sync client; easy compatibility pattern but not native async I/O.
- `core/sub_client.py`: community-scoped check-in, repair, lottery, message and wallet helpers.
- `core/signing.py` and `core/config.py`: HMAC request signing and Anarchy-specific shared protocol configuration. Signing constant intentionally not copied.
- `core/ws/socket.py`: optional websocket-client wrapper with Anarchy-specific URL/Origin and sid query parameter. Not compatible by assumption with Stubborn.
- `core/exceptions.py`: small exception hierarchy; concept reused, implementation rewritten.

## API host and routes in source

The source explicitly locks to `https://api.anarchyapps.org`. It includes `/auth/login`, `/account`, `/auth/logout`, `/wallet`, `/wallet/coin/history`, `/community/joined`, `/chat/{chat_id}/message`, `/chat/thread`, `/check-in`, `/check-in/repair`, and `/check-in/lottery`.

These are Anarchy service routes. They are not Stubborn routes and are not configured in this SDK.
