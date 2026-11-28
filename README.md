# Paper Trading Simulator

An Android app for practising BTC trading with virtual money. Market prices are live, from the
public Binance API. All trades are simulated and stored on the device.

- [Build the project](#1-build-the-project)
- [Use the app](#2-use-the-app)

## 1. Build the project

### Requirements

| Item | Details |
|---|---|
| Android Studio | A recent version that supports Android Gradle Plugin 9.5.3 |
| Android SDK | Platform 37 (install it from **SDK Manager**) |
| JDK for Gradle | 25, set in `gradle/gradle-daemon-jvm.properties` |
| Device or emulator | Android 7.0 (API 24) or newer |
| Internet | Needed to download dependencies and to receive prices |

No API key or account is needed.

### Get the code

```bash
git clone https://github.com/chanakarobo/PaperTradingSimulator.git
```

### Build and run in Android Studio

1. Choose **File > Open** and select the project folder.
2. Wait for the Gradle sync to finish. Android Studio creates `local.properties` with your SDK path.
3. Select a device or emulator.
4. Click **Run**.

### Build from the command line

The APK is created at `dist/paper_simulator-release.apk`.

### Configuration

| Setting | Location |
|---|---|
| Library versions | `gradle/libs.versions.toml` |

### Tech stack

Kotlin, Jetpack Compose, MVVM, Navigation Compose, Retrofit, OkHttp WebSocket,
Kotlin Serialization, Room and Vico (candlestick chart).

### Project structure

| Folder | Contents |
|---|---|
| `data/local` | Room database, tables and queries |
| `data/remote` | Binance requests, live stream and parsing |
| `data/repository` | Data access used by the ViewModels |
| `data/model` | Candle, market data and wallet |
| `domain` | Trade calculations and password hashing |
| `di` | Creates the shared objects |
| `ui` | Screens, ViewModels, navigation and theme |


## 2. Use the app

### Register

The first time you open the app:

1. Enter a **username** (at least 3 characters, no spaces).
2. Enter a **password**.
3. Tap **Register**.

Your account starts with **$10,000 virtual USD** and **0 BTC**.

### Log in

Enter your username and password, then tap **Log in**. The username is not case-sensitive.
You log in again each time the app starts fresh.


### Buy BTC

1. Tap the green **Buy** button.
2. Enter the amount of **USD** to spend, or tap **Max**.
3. Check the estimated BTC.
4. Tap **Buy**.

### Sell BTC

1. Tap the red **Sell** button.
2. Enter the amount of **BTC** to sell, or tap **Max**.
3. Check the estimated USD.
4. Tap **Sell**.

Orders run at the live price at the moment you confirm. An order is rejected if the amount is
invalid, larger than your balance or too small. USD allows 2 decimal places and BTC allows 8.

### Transaction history

Tap **History** at the top of the home screen to see your trades, newest first. Tap **Back** to
return.

### Offline use

| Feature | While offline |
|---|---|
| Buy and Sell | Disabled |
| Balances and history | Available |
| Portfolio value | The last saved value, marked **Last known** |
| Chart | The last loaded candles. Empty if the app was restarted offline |

The app reconnects automatically. It can take about 15 seconds to notice a lost connection.

### Reset the app

To start again, clear the app's storage in the device settings, or uninstall and reinstall it.
This deletes your account, balances and history.

