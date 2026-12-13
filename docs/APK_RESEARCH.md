# Stubborn 7.0.33204 APK research

- Package: `com.narci.esports`
- Version: `7.0.33204`, version code `4008`
- Bundle: `base.apk`, `split_config.arm64_v8a.apk`, `split_config.en.apk`, `split_config.xxhdpi.apk`
- DEX: 12 in base APK
- Service host literal: `https://service.stubbornn.app/`
- WebSocket literal: `wss://ws.stubbornn.app/`
- Blog: `CreateBlogPostTask`, blog post activities, `/blog`, `/blog-list`, `/blog-category`, `/feed/blog*`
- Chat: thread activities and `/chat/thread*` routes
- Language: `LanguageManager`, `ContentLanguageService`, `client-config/content-language-settings`, `community-collection/supported-languages`
- Wiki: UI/model symbols and wiki notification labels were seen; no confirmed wiki HTTP path found in this scan.

The bundle was unpacked and DEX string literals inspected. No full source decompilation, live API request, or authenticated account test was performed. Static strings are candidates, not protocol proof.
