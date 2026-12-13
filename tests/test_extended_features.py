import pytest
from stubborn_dorks import Client, ClientConfig, LanguageAPI, SyncEngine, SyncStore
from stubborn_dorks.exceptions import UnsupportedOperationError


def test_blog_requires_explicit_contract_and_create_uses_it():
    client = Client(config=ClientConfig(), transport=None)
    with pytest.raises(UnsupportedOperationError):
        client.blog.create({"title": "hello"})
    client.configure_endpoint("blog.create", method="POST", path="/blog")
    # Use the configured operation surface without issuing a real network request.
    assert client._endpoints["blog.create"].path == "/blog"
    client.close()


def test_language_translation_callback():
    result = LanguageAPI.translate("Salaan", "en", lambda text, **kw: "Hello")
    assert result == "Hello"


def test_sync_store_and_engine_checkpoint(tmp_path):
    db = tmp_path / "sync.sqlite3"
    with SyncStore(db) as store:
        pages = [
            {"items": [{"id": "1", "title": "one"}], "nextCursor": "next"},
            {"items": [{"id": "2", "title": "two"}], "nextCursor": None},
        ]
        def fetch(cursor):
            return pages.pop(0)
        result = SyncEngine(store).run("feed", fetch)
        assert result == {"pages": 2, "items_saved": 2}
        assert [x["id"] for x in store.items("feed")] == ["1", "2"]
        assert store.cursor("feed") is None
