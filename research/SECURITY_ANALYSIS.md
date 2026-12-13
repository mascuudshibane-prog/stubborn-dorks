# Security analysis

- APK static analysis only; no attempt was made to bypass login, access controls, anti-abuse controls, or TLS.
- No private keys, hardcoded passwords, session tokens, private certificates, or account data are included in the project.
- The Anarchy Dorks source contains a shared signing constant in its Anarchy-specific configuration. It is deliberately excluded from this SDK and not reproduced here.
- Do not use the Anarchy signing scheme or headers with Stubborn without official verification; they belong to another host/protocol.
- HTTP TLS verification remains enabled by default.
- Only GET requests can be retried automatically; state-changing methods are not retried.
- Session values are held in memory only; no session persistence is implemented by default.
