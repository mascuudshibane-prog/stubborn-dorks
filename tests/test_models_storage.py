from stubborn_dorks.models import User
from stubborn_dorks.storage import SQLiteCache


def test_resource_model_preserves_extra_fields():
    u = User.from_dict({"uid": "abc", "nickname": "Test", "futureField": 4})
    assert u.id == "abc" and u.get("futureField") == 4


def test_sqlite_cache(tmp_path):
    db = SQLiteCache(tmp_path / "cache.sqlite")
    db.set("k", {"v": 1}, ttl=10)
    assert db.get("k") == {"v": 1}
    db.close()
