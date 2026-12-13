from __future__ import annotations
import sqlite3, json, time
from pathlib import Path
from typing import Any

class SQLiteCache:
    """Small optional JSON cache. It never stores passwords or session tokens."""
    def __init__(self, path: str | Path):
        self.path=str(path); self.db=sqlite3.connect(self.path)
        self.db.execute("PRAGMA journal_mode=WAL")
        self.db.execute("CREATE TABLE IF NOT EXISTS cache (key TEXT PRIMARY KEY, value TEXT NOT NULL, expires REAL NOT NULL)")
        self.db.commit()
    def set(self,key: str,value: Any,ttl: float=300):
        if ttl <= 0: raise ValueError("ttl must be positive")
        self.db.execute("INSERT OR REPLACE INTO cache VALUES (?,?,?)",(key,json.dumps(value),time.time()+ttl)); self.db.commit()
    def get(self,key: str,default=None):
        row=self.db.execute("SELECT value,expires FROM cache WHERE key=?",(key,)).fetchone()
        if not row: return default
        if row[1] <= time.time(): self.delete(key); return default
        return json.loads(row[0])
    def delete(self,key: str): self.db.execute("DELETE FROM cache WHERE key=?",(key,)); self.db.commit()
    def close(self): self.db.close()
    def __enter__(self): return self
    def __exit__(self, *_): self.close()
