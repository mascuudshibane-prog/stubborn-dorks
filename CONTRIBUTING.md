# Contributing

1. Verify every API method, path, payload, auth header, and response schema using authorized documentation or a test account.
2. Add the evidence and confidence level to `research/` before enabling a default operation.
3. Add mocked tests for success, errors, validation, and retry behavior.
4. Never commit tokens, credentials, device secrets, private certificates, or APK dumps.
5. Run `python -m compileall stubborn_dorks` and `pytest -q` before submitting.
