# Using the APK route catalog

`ROUTE_CANDIDATES` contains literal path strings found in the supplied APK DEX files. The catalog is intentionally metadata-only. `method=None` and `contract_verified=False` are deliberate. Once a route is verified, register it using `client.configure_endpoint()`; do not modify the catalog to imply that a candidate is proven.
