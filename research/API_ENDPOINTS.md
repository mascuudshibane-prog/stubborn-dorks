# API endpoint evidence

The full route candidate inventory is exposed as `stubborn_dorks.ROUTE_CANDIDATES`. It was extracted from literal strings in the supplied APK DEX string tables. The package currently records 107 candidate path strings. None of the candidates has a confirmed HTTP method in this analysis.

## Selected route groups

- Auth: `/auth/login`, `/auth/logout`, `/auth/register`, `/auth/register-check`, `/auth/account_exist_check`, `/auth/activate-email`, `/auth/change-password`, `/auth/check-reset-password`, `/auth/check-security-validation`, `/auth/connect`, `/auth/disconnect`, `/auth/request-security-validation`, `/auth/reset-password`, `/auth/update-email`, `/auth/update-phone-number`, `/auth/verify-password`.
- Account: `/account`, `/account/affiliations`, `/account/change-amino-id`, `/account/delete-request`, `/account/delete-request/cancel`, `/account/push-settings`.
- Community: `/community/joined`, `/community/suggested`, `/community/info`, `/community/join`, `/community/leave`, `/community/search`, `/community/trending`, `/community/kindred`, `/community/general-check`, `/community/leaderboard`, `/community/configuration`, `/community/guideline`, `/community/official-guideline`, `/community/membership-request`, `/community/probation-log`.
- Chat: `/chat/thread`, `/chat/thread/`, `/chat/thread/search`, `/chat/thread/leave`, `/chat/thread-check/human-readable`, `/chat/thread/explore/categories`, `/chat/thread/explore/search`, `/feed/chat`, `/message`, `/my-chats`.
- Check-in: `/check-in/history`, `/check-in/repair`, `/check-in/stats/`.
- Wallet: `/wallet`, `/wallet/coin/history`, `/wallet/business-coin/history`, `/wallet/business-coin/stats`, `/wallet/product`, `/wallet/product/purchase`, `/wallet/ads`, `/wallet/ads/config`, `/wallet/setting/ads`.
- User: `/user-profile`, `/user-profile/search`, `/user-profile/recommended`, `/user-profile/featured/reorder`, `/user-profile/push`, `/user`, `/member`, `/member/invite`.
- Other: `/feed/blog`, `/feed/blog-all`, `/feed/blog-following`, `/feed/blog-recommended`, `/feed/story`, `/feed/story/explore`, `/feed/story/recommendation`, `/feed/vote`, `/post/search`, `/search`, `/search/others`, `/media/upload/target/community-theme-pack`, `/notification/checked`.

## Important distinction

These are **APK string observations**, not a verified endpoint specification. The service base host appears as a string but the path-to-host association and HTTP methods were not fully recovered from the DEX. The SDK requires an explicit method/path configuration for each operation.
