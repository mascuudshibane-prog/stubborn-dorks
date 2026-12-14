import httpx
import pytest

from stubborn_dorks import (
    APIError,
    Client,
    ClientConfig,
    ConfigurationError,
    UnsupportedOperationError,
)


def test_sync_get_and_endpoint_configuration():
    seen = []

    def handler(request):
        seen.append((request.method, request.url.path))
        return httpx.Response(200, json={"account": {"uid": "u1"}})

    c = Client(config=ClientConfig(max_get_retries=0), transport=httpx.MockTransport(handler))
    c.configure_endpoint("account.get", method="GET", path="/account")
    assert c.account.get() == {"account": {"uid": "u1"}}
    assert seen == [("GET", "/account")]
    c.close()


def test_unconfigured_operation_fails_closed():
    c = Client()
    with pytest.raises(UnsupportedOperationError):
        c.account.get()
    c.close()


def test_session_header_must_be_configured():
    c = Client()
    c.set_session("abc")
    with pytest.raises(ConfigurationError):
        c.request("GET", "/account")
    c.close()


def test_post_is_not_retried():
    calls = []

    def handler(request):
        calls.append(request.method)
        return httpx.Response(503, json={"message": "try later"})

    c = Client(config=ClientConfig(max_get_retries=3), transport=httpx.MockTransport(handler))
    with pytest.raises(APIError) as exc_info:
        c.request("POST", "/auth/login", data={})
    assert exc_info.value.status_code == 503
    assert len(calls) == 1
    c.close()


def test_auth_login_uses_configured_contract_and_stores_session():
    def handler(request):
        assert request.method == "POST"
        return httpx.Response(200, json={"sid": "session-123"})

    c = Client(config=ClientConfig(max_get_retries=0), transport=httpx.MockTransport(handler))
    c.configure_endpoint("auth.login", method="POST", path="/auth/login")
    assert c.auth.login({"email": "demo@example.com"}) == {"sid": "session-123"}
    assert c.auth.is_authenticated()
    assert c.session_id == "session-123"
    c.close()


def test_route_catalog_marks_static_evidence_unverified():
    from stubborn_dorks import ROUTE_CANDIDATES

    candidate = ROUTE_CANDIDATES["/auth/login"]
    assert candidate.method is None and candidate.contract_verified is False
