# QR Code Scanner

A small QR code scanner for Android and iOS, built with Kotlin Multiplatform and
Compose Multiplatform. Almost everything — UI, navigation, parsing, persistence —
lives in the `shared` module; the platforms only contribute the camera and a few
OS hand-offs (browser, maps, clipboard).

## What it does

The app has three tabs:

- **Scan** — point the camera at a QR code. The first detected code is saved and
  the app jumps to the *Last item* tab.
- **Last item** — shows the most recent scan with its type and possible actions.
  This item survives app restarts and stays until you scan something else or hit
  *Clear this item*.
- **History** — only the scans you explicitly saved via *Save to history*.
  Tap an entry to reopen it, or delete it with the trash icon.

Scanned codes are classified into three types:

| Type | Detected by | Actions |
|---|---|---|
| Link | starts with `http://` or `https://` | Open in browser, Copy, Save to history |
| Location | `geo:` URI, e.g. `geo:52.2297,21.0122` | Open in maps, Copy coordinates, Save to history |
| Text | everything else | Copy, Save to history |

## Running it

You need a physical device for anything camera-related — neither the Android
emulator nor the iOS simulator gives you a usable camera feed. The rest of the
app works fine on emulators.

### Android

```
./gradlew :androidApp:installDebug
```

or just open the project in Android Studio and run the `androidApp` configuration.
Min SDK is 28.

### iOS

Open `iosApp/iosApp.xcodeproj` in Xcode and run the `iosApp` scheme. The Kotlin
framework is built automatically by a run-script phase, so the first build takes
a while.

To run on a real device, put your development team id into
`iosApp/Configuration/Config.xcconfig` (`TEAM_ID=...`).

One thing to know: the app links with `-lsqlite3` (set in `Config.xcconfig`),
because SQLDelight's native driver expects the system sqlite. If you ever see
`_sqlite3_*` symbols missing at link time, that flag got lost.

### Tests

```
./gradlew :shared:testAndroidHostTest      # fast, runs on the JVM
./gradlew :shared:iosSimulatorArm64Test    # same tests on the iOS simulator
```

The interesting ones are in `QrContentTest`, covering the type detection.

## How it works

```
shared/src
├── commonMain
│   ├── model/        QrContent (Link / Location / PlainText) + parsing
│   ├── data/         ScanRepository on top of SQLDelight
│   ├── ui/           the three tabs (Voyager TabNavigator + Material 3)
│   ├── camera/       expect QrScannerView
│   ├── platform/     expect ExternalActions, time helpers
│   └── di/           Koin modules
├── androidMain       CameraX + ZXing scanner, intents, android sqlite driver
└── iosMain           AVFoundation scanner, UIApplication/UIPasteboard, native driver
```

The only expect/actual seams are:

- `QrScannerView` — a composable camera preview. On Android it's CameraX with a
  ZXing `ImageAnalysis` analyzer (decoding happens on a background executor, the
  result is posted back to the main thread). On iOS it's an `AVCaptureSession`
  with `AVCaptureMetadataOutput`, so the QR detection is done by the OS itself —
  no decoding library needed there. Both handle the camera permission prompt and
  the "denied" state themselves.
- `ExternalActions` — open URL / open maps / copy to clipboard. Intents on
  Android, `UIApplication.openURL` + `UIPasteboard` on iOS.
- the SQLDelight driver and two small time helpers.

Persistence is two tables (see `Scans.sq`): `lastScan` is a single row that gets
overwritten on every scan, `history` only gets a row when you press
*Save to history*. The type is not stored — it's re-derived from the raw content
on read, so the parsing logic has a single home.

Koin is started in `QrScannerApplication` on Android and in `iOSApp.swift`
(`KoinKt.doInitKoin`) on iOS, both ending up in the same `initKoin()` from
`commonMain`.
