"""APK-observed route strings. These are candidates, not verified contracts."""
from __future__ import annotations
from dataclasses import dataclass

@dataclass(frozen=True, slots=True)
class RouteCandidate:
    path: str
    evidence: str = "static-string-in-apk"
    method: None = None
    contract_verified: bool = False

# Paths below were found as literal strings in the supplied Stubborn 7.0.33204 APK.
# No HTTP method, body, auth rule, or response schema is implied by this list.
ROUTE_CANDIDATES: dict[str, RouteCandidate] = {
    path: RouteCandidate(path) for path in (
        "/auth/login", "/auth/logout", "/auth/register", "/auth/register-check",
        "/auth/account_exist_check", "/auth/activate-email", "/auth/change-password",
        "/auth/check-reset-password", "/auth/check-security-validation",
        "/auth/connect", "/auth/disconnect", "/auth/request-security-validation",
        "/auth/reset-password", "/auth/update-email", "/auth/update-phone-number",
        "/auth/verify-password", "/account", "/account/", "/accounts/", "/account/affiliations",
        "/account/change-amino-id", "/account/delete-request", "/account/delete-request/cancel",
        "/account/push-settings", "/api/v1/accounts/", "/api/v1/g/s/community/joined",
        "/api/v1/g/s/community/suggested", "/community/joined", "/community/suggested",
        "/community/info", "/community/join", "/community/leave", "/community/search",
        "/community/trending", "/community/kindred", "/community/general-check",
        "/community/leaderboard", "/community/configuration", "/community/guideline",
        "/community/official-guideline", "/community/membership-request", "/community/joined/reorder",
        "/community/link-identify", "/community/stats/user-active-time", "/community/leaderboard", "/community/probation-log",
        "/chat/thread", "/chat/thread/", "/chat/thread/search", "/chat/thread/leave",
        "/chat/thread-check/human-readable", "/chat/thread/explore/categories",
        "/chat/thread/explore/search", "/chat-invite-check/", "/chat/chat-bubble/",
        "/chat/chat-bubble/templates/", "/feed/chat", "/message", "/my-chats",
        "/check-in/history", "/check-in/repair", "/check-in/stats/", "/wallet",
        "/wallet/coin/history", "/wallet/business-coin/history", "/wallet/business-coin/stats",
        "/wallet/product", "/wallet/product/purchase", "/wallet/ads", "/wallet/ads/config",
        "/wallet/setting/ads", "/wallet/paid-out-log/", "/wallet/business-coin/stats",
        "/wallet/ads", "/wallet/ads/config", "/user-profile", "/user-profile/search",
        "/user-profile/recommended", "/user-profile/featured/reorder", "/user-profile/push",
        "/user", "/user-group/quick-access/", "/user-group/quick-access/position",
        "/rcmd/users", "/attribution/user", "/member", "/member/invite", "/feed/blog", "/feed/blog-all",
        "/feed/blog-following", "/feed/blog-recommended", "/feed/story", "/feed/story/explore",
        "/feed/story/recommendation", "/feed/vote", "/post/search", "/search", "/search/others",
        "/media/upload/target/community-theme-pack", "/notification/checked",
        "/blog", "/blog/", "/blog-list", "/blog-category", "/blog-category/",
        "/blog-category?size=100", "/blog?type=polls-recent",
        "/client-config/content-language-settings", "/community-collection/supported-languages",
        "/joined", "/joined-folders", "/linked-community", "/linked-community/reorder",
        "/poll/options-joined", "/g-tipping/tipped-users", "/tipping/tipped-users-summary",
        "/compose-eligible-check", "/avchat-reputation", "/invite-av-chat", "/vvchat-permission",
    )
}
