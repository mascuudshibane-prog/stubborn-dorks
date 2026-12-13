# Feature matrix

| Feature | SDK support | Stubborn API verification |
|---|---|---|
| Auth/account | Adapter | Methods, body and session format need trace |
| Community | Adapter | Needs trace |
| Chat | Adapter | Thread/event schema needs trace |
| Blog | Create/read/edit/comments/vote adapters | APK blog UI/routes observed; request contracts need trace |
| Wiki | Adapter only | No confirmed wiki route in APK scan |
| Language | Settings adapters + translator callback | UI/settings strings observed; translation provider external |
| Wallet/coins | Read/transaction adapters | Never assume coin mutation is accepted |
| Lottery | Guarded adapter | Participation endpoint not found |
| Sync | Local checkpointed engine | Independent of private API contract |
