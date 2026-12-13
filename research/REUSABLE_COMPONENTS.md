# Reusable components review

| Source | Useful concept | Decision |
|---|---|---|
| `core/client.py` | Client facade, common request boundary, chat/account/wallet grouping | Reimplemented cleanly; no source file copied because its API is locked to Anarchy host |
| `core/sub_client.py` | Community-scoped client facade | Reimplemented as `SubClient`, but Stubborn route/body contracts remain configurable |
| `core/async_client.py` | Sync/async API parity | Replaced with native `httpx.AsyncClient` instead of `asyncio.to_thread` |
| `core/signing.py` | Explicit signing abstraction | Not reused; shared key and signature scheme are Anarchy-specific and unsafe to assume for Stubborn |
| `core/ws/socket.py` | Lifecycle/callback idea | Replaced with generic optional WebSocket transport; no guessed URL protocol/header behavior |
| `core/exceptions.py` | Typed SDK errors | Reimplemented with status/payload support and no credential leakage |
| tests/examples | Mock-based test and usage structure | Used as design guidance, not copied verbatim |
| `legacy/` | Broad Amino-compatible functionality | Excluded: archive's own notice says source provenance/license is not established |

The Anarchy archive is MIT licensed for its project code, but its `THIRD_PARTY_NOTICES.md` explicitly flags the legacy tree as copied from an archive without a license. That tree is not redistributed.
