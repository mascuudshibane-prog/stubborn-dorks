from stubborn_dorks import SyncEngine, SyncStore

with SyncStore("stubborn-sync.sqlite3") as store:
    engine = SyncEngine(store)

    def fetch_page(cursor):
        # Replace with a configured, authorized read operation and real response mapping.
        return {"items": [], "nextCursor": None}

    print(engine.run("my-feed", fetch_page, max_pages=25))
    print(store.items("my-feed"))
