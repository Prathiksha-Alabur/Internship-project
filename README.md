# Namma Pustaka

Namma Pustaka is a Kotlin Android app for the VTU Internship / MindMatrix rural school library assistant project.

## Features

- Book catalog with category chips
- Search by title or author
- Direct borrow button on each book
- Simulated QR borrow flow
- Real-time QR scanning with CameraX and ML Kit
- Built-in QR code generator for every book
- Camera-based add-book flow for capturing a book cover
- Overdue alerts
- Review and star rating system
- Reading leaderboard
- Local persistence using `SharedPreferences`
- XML-based Android UI

## Tech Stack

- Kotlin
- Android XML layouts
- RecyclerView
- Material/AppCompat AndroidX components
- Gradle Android application project
- CameraX
- Google ML Kit Barcode Scanning

## QR Codes

The live QR scanner accepts any of these values:

```text
NammaPustaka:<book-id>
<book-id>
<number>
<book title>
```

For example, all of these scan the same book:

```text
NammaPustaka:b1
b1
1
Karnataka Folk Tales
```

Each book card displays its QR ID and full QR text. Newly added books get clean IDs like `b9`, `b10`, and so on.

Tap `Show QR Code` on any book card to generate the correct QR inside the app. Scan that QR using `Live QR Scan`.

## Open In Android Studio

1. Open this folder in Android Studio:
   `C:\Users\Prathiksha A\Documents\Codex\2026-05-10\files-mentioned-by-the-user-namma`
2. Let Gradle sync.
3. Run the `app` configuration on an emulator or Android device.

## Build

```powershell
gradle assembleDebug
```

The generated debug APK is created at:

```text
app/build/outputs/apk/debug/app-debug.apk
```
