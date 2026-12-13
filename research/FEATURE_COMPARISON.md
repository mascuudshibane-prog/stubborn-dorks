# Feature comparison

| Feature | APK evidence | Anarchy source | SDK 1.0.0 status |
|---|---|---|---|
| Auth | Multiple auth route strings | Login/logout implementation on Anarchy host | Configurable operation; Stubborn payload/header unverified |
| Account | `/account`, related paths | `/account` on Anarchy host | Configurable facade |
| Community | Join/search/info/joined routes | Joined communities and SubClient | Configurable facade; SubClient |
| Chat | Thread/message/feed strings | Send message/start thread | Configurable facade |
| Wallet | Wallet and history strings | Wallet info/history | Configurable facade |
| Check-in | History/repair/stats strings | Check-in/repair/lottery | Check-in facade configurable; Anarchy lottery route not reused |
| Lottery | UI/class strings only | Anarchy `/check-in/lottery` | First-class adapter; Stubborn route unknown |
| WebSocket | `wss://ws.stubbornn.app/` | Anarchy-specific WS implementation | Generic optional transport; protocol unknown |
| Media | Upload target string | No reliable Stubborn mapping | Extension facade only |
| Moderation | No conclusive route mapping | Legacy methods not redistributed | Extension facade only |
