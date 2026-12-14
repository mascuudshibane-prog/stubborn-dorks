import httpx
import pytest

from stubborn_dorks import AsyncClient, ClientConfig


@pytest.mark.asyncio
async def test_async_transport():
    async def handler(request):
        return httpx.Response(200, json={"ok": True})

    c = AsyncClient(config=ClientConfig(max_get_retries=0), transport=httpx.MockTransport(handler))
    c.configure_endpoint("account.get", method="GET", path="/account")
    assert await c.operation("account.get") == {"ok": True}
    await c.aclose()
