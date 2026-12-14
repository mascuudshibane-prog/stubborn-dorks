# Stubborn APK analysis

## Artifact and metadata

The supplied file `Stubborn 7.0.33204.apk+` is a ZIP-based bundle containing `apk+.json`, `icon.png`, `base.apk`, and three split APKs (`arm64_v8a`, `en`, `xxhdpi`). Bundle metadata reports:

- App: `Stubborn`
- Package: `com.narci.esports`
- Version: `7.0.33204`
- Version code: `4008`
- Minimum SDK: `32`
- Base APK: 7,013 ZIP entries; 12 DEX files (`classes.dex` through `classes12.dex`)

## Tooling and depth

The container did not have JADX, apktool, aapt, apkanalyzer, dex2jar, baksmali, or Androguard installed. The base APK was unpacked with Python's ZIP reader, and DEX string tables were parsed directly. This is static string analysis, not a full Java/Kotlin decompilation. The binary Android manifest was parsed for its string pool and visible permission/component names. This is a partial manifest inspection; no full decoded manifest tree or component attribute resolution was performed.

## Host strings observed

- `https://service.stubbornn.app/`
- `https://stubbornn.app`
- `https://stubbornn.app/acm`
- `wss://ws.stubbornn.app/`
- `http://static.stubbornn.app/default-chat-room-background/...`

The root website is publicly described as a community application; this does not define the mobile API contract.

## Manifest permission strings observed

The binary manifest string pool includes permissions such as `android.permission.INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`, `CAMERA`, `RECORD_AUDIO`, `READ_CONTACTS`, `READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, `READ_MEDIA_AUDIO`, `POST_NOTIFICATIONS`, `READ_PHONE_STATE`, `FOREGROUND_SERVICE`, `VIBRATE`, and `WAKE_LOCK`. The manifest also includes many Android/advertising SDK component names. A full decoded manifest is still needed to distinguish app-declared permissions from all embedded library metadata and to inspect component attributes.

## DEX-level application clues

Strings include Amino/Narvii package and feature names such as `com/narvii/amino`, `com/narvii/checkin`, `CheckInService`, `CheckInHistoryResponse`, `LotteryDialog`, and `DialogLotteryBinding`. These support the existence of community/check-in/lottery UI or code paths, but do not prove a working lottery API route.

## Limitations

A DEX string may be unused, belong to a dependency, or be a stale route. The scan does not establish request method, body, auth header, signing, response schema, rate limits, or current server availability. No live account requests were made.
