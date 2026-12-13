# Authentication analysis

APK strings include auth route names (`/auth/login`, `/auth/logout`, `/auth/register`, `/auth/reset-password`, `/auth/verify-password`, etc.) and generic references such as `accessToken`, `sessionId`, and token-related classes. Those generic strings may come from dependencies and do not prove the Stubborn service's session header or token format.

No authentication request was executed. No private signing key, app secret, certificate, or credential is extracted or reproduced. The SDK accepts a caller-provided session value and requires the user to configure the exact header name/prefix and login payload after authorized verification.
