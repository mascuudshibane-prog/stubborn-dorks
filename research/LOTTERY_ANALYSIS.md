# Lottery analysis

The APK contains lottery-related UI/code strings: `DialogLotteryBinding`, `LotteryDialog`, `LotteryBackgroundView`, `canPlayLottery`, `willPlayLottery`, `showLotteryPrompt`, and related check-in classes. This confirms a lottery-related UI/code area exists in the app build.

The static scan did **not** identify a Stubborn lottery participation route, request method, payload, response, eligibility contract, or reward schema. `/check-in/history`, `/check-in/repair`, and `/check-in/stats/` are visible route candidates, but none is proof of a lottery endpoint. The Anarchy Dorks `/check-in/lottery` endpoint belongs to `api.anarchyapps.org` and must not be attributed to Stubborn.

The SDK therefore includes a lottery facade that requires explicitly configured operation contracts. `participate()` requires `confirm=True` because it may change account state.
