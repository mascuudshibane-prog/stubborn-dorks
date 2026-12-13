# Stubborn APK analysis

## Artifact metadata

- Uploaded bundle: `Stubborn 7.0.33204(1).apk+`
- SHA-256 of uploaded bundle: `a21beddee534c708efe1001188cb0baec36e829e3db11a2eabc49a7ef5bbbfb9`
- Bundle metadata app name: `Stubborn`
- Package: `com.narci.esports`
- Version: `7.0.33204`
- Version code: `4008`
- Minimum SDK: `32`
- Bundle contents: `base.apk`, `split_config.arm64_v8a.apk`, `split_config.en.apk`, `split_config.xxhdpi.apk`, `icon.png`, and `apk+.json`
- Base APK contains 12 DEX files (`classes.dex` through `classes12.dex`).

## Static observations

- Service host literal: `https://service.stubbornn.app/`
- WebSocket host literal: `wss://ws.stubbornn.app/`
- Chat route strings include `/chat/thread`, `/chat/thread/search`, `/chat/thread/leave`, `/chat/thread/explore/categories`, and `/chat/thread/explore/search`.
- Blog UI/code symbols include `CreateBlogPostTask`, `BlogPostActivity`, and related post activities. Literal route strings include `/blog`, `/blog/`, `/blog-list`, `/blog-category`, `/blog-category/`, `/blog-category?size=100`, `/blog?type=polls-recent`, and `/feed/blog*`.
- Language symbols include `LanguageManager`, `ContentLanguageService`, and `LanguageServiceProvider`; strings include `client-config/content-language-settings` and `community-collection/supported-languages`.
- Wiki UI/model symbols and notification labels are present, but no confirmed wiki HTTP route was identified in this scan.
- Route catalog now exposes 116 unique candidate path strings, including additional literal blog/language strings. The 107 count in the earlier report was the original route catalog before this extension.

## Tooling and limits

The bundle was unpacked and DEX byte strings were scanned. No full JADX/apktool decompilation, method/control-flow reconstruction, signature analysis, live API call, or authenticated account test was performed. A string may be stale, unused, or from a dependency. It does not prove an HTTP method, query/body schema, auth header, signing process, response type, rate limit, or server availability.

Therefore this project labels these as **APK-observed candidates**, not verified API contracts. No credentials, private keys, session values, or access-control bypasses are included.
