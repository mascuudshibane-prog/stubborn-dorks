# Endpoint verification workflow

Before configuring an operation, record:

- app version and platform
- host and full path
- HTTP method
- query parameters
- JSON/form/multipart body shape (redact personal values)
- required headers (redact all tokens and signatures)
- response status and redacted schema
- whether the action is read-only or state-changing
- evidence source and date

A route string in DEX is only a candidate. Do not infer a method from a path name. Do not copy a signature key or session token from a binary. Confirm any operation with a test account you control and a request you are authorized to inspect.
