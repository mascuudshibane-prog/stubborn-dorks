"""Checkpointed incremental sync primitives with SQLite persistence."""
from __future__ import annotations
import json, sqlite3, time
from pathlib import Path
from typing import Any, Callable, Iterable

class SyncStore:
    """Durable cursor + JSON item store. Does not persist credentials or session IDs."""
    def __init__(self, path: str | Path):
        self.db = sqlite3.connect(str(path), check_same_thread=False)
        self.db.execute("PRAGMA journal_mode=WAL")
        self.db.execute("PRAGMA synchronous=NORMAL")
        self.db.execute("CREATE TABLE IF NOT EXISTS sync_state (name TEXT PRIMARY KEY, cursor TEXT, updated REAL NOT NULL)")
        self.db.execute("CREATE TABLE IF NOT EXISTS sync_items (scope TEXT NOT NULL, item_id TEXT NOT NULL, payload TEXT NOT NULL, updated REAL NOT NULL, PRIMARY KEY(scope,item_id))")
        self.db.commit()
    def cursor(self, name: str) -> str | None:
        row=self.db.execute("SELECT cursor FROM sync_state WHERE name=?",(name,)).fetchone(); return row[0] if row else None
    def save_page(self, name: str, items: Iterable[dict[str, Any]], *, next_cursor: str | None, id_field: str = "id") -> int:
        rows=[]
        for item in items:
            if id_field not in item: raise ValueError(f"sync item is missing id field {id_field!r}")
            rows.append((name,str(item[id_field]),json.dumps(item,ensure_ascii=False),time.time()))
        # Items and cursor commit together: a crash cannot advance the cursor without saving data.
        with self.db:
            self.db.executemany("INSERT OR REPLACE INTO sync_items VALUES (?,?,?,?)",rows)
            self.db.execute("INSERT OR REPLACE INTO sync_state VALUES (?,?,?)",(name,next_cursor,time.time()))
        return len(rows)
    def items(self, name: str) -> list[dict[str, Any]]:
        rows=self.db.execute("SELECT payload FROM sync_items WHERE scope=? ORDER BY updated",(name,)).fetchall()
        return [json.loads(r[0]) for r in rows]
    def close(self): self.db.close()
    def __enter__(self): return self
    def __exit__(self, *_): self.close()

class SyncEngine:
    """Run a caller-defined page fetcher; page response shape stays explicit."""
    def __init__(self, store: SyncStore): self.store=store
    def run(self, name: str, fetch_page: Callable[[str | None], dict[str, Any]], *,
            items_key: str = "items", cursor_key: str = "nextCursor", id_field: str = "id", max_pages: int = 100) -> dict[str, int]:
        if max_pages < 1: raise ValueError("max_pages must be at least 1")
        cursor=self.store.cursor(name); pages=total=0
        while pages < max_pages:
            page=fetch_page(cursor)
            if not isinstance(page,dict) or not isinstance(page.get(items_key),list):
                raise ValueError(f"fetch_page must return a dict containing list {items_key!r}")
            next_cursor=page.get(cursor_key)
            total += self.store.save_page(name,page[items_key],next_cursor=next_cursor,id_field=id_field); pages += 1
            if not next_cursor or next_cursor == cursor: break
            cursor=next_cursor
        return {"pages":pages,"items_saved":total}
