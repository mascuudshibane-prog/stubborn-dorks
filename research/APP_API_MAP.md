# App API map (evidence-based)

| Area | APK evidence | Confidence / limit |
|---|---|---|
| Service host | `https://service.stubbornn.app/` | Host string observed; exact API prefix not established |
| Web app | `https://stubbornn.app`, `/acm` | Website/route strings observed; not necessarily API |
| WebSocket | `wss://ws.stubbornn.app/` | Host observed; handshake and event protocol unknown |
| Auth | `/auth/login`, `/auth/logout`, `/auth/register`, `/auth/reset-password`, etc. | Route strings only; methods and payloads unknown |
| Account | `/account`, `/account/affiliations`, `/account/change-amino-id`, etc. | Route strings only |
| Community | `/community/joined`, `/community/info`, `/community/join`, `/community/leave`, `/community/search`, etc. | Route strings only |
| Chat | `/chat/thread`, `/chat/thread/search`, `/message`, `/my-chats`, `/feed/chat` | Route strings only |
| Check-in | `/check-in/history`, `/check-in/repair`, `/check-in/stats/` | Route strings only |
| Wallet | `/wallet`, `/wallet/coin/history`, `/wallet/product`, `/wallet/product/purchase` | Route strings only; transaction semantics unknown |
| User | `/user-profile`, `/user-profile/search`, `/user` | Route strings only |
| Lottery | `LotteryDialog`, `DialogLotteryBinding`, `canPlayLottery`, `willPlayLottery` | UI/code strings; no participation endpoint identified |

The SDK ships these as route candidates, not as preconfigured working methods.
