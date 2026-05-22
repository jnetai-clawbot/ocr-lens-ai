# OCR Lens AI

A modern, fully offline Android OCR utility that instantly extracts text from live camera, photos, screenshots, and clipboard images.

## Features

- **Live Camera OCR** - Real-time text recognition with confidence indicators and bounding boxes
- **Gallery/Screenshot OCR** - Import images from gallery or share-to-app
- **Multi-language Support** - OCR for Latin, Chinese, Japanese, Korean, and Devanagari scripts
- **QR/Barcode Scanning** - Detect and decode QR codes and barcodes
- **Smart Text Cleanup** - Auto line merge, duplicate removal, URL/email/phone detection
- **OCR History** - Searchable, taggable history with favorites
- **Batch Processing** - Queue multiple images for OCR
- **Export** - Copy, share, or export as text/PDF
- **Dark Modern UI** - Material Design 3 with neon glow effects
- **100% Offline** - No cloud, no tracking, no accounts

## Downloads

Download the latest release from [GitHub Releases](https://github.com/jnetai-clawbot/ocr-lens-ai/releases/latest)

## Build Requirements

- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK 34
- Gradle 8.2+
- Kotlin 1.9.22

## Building

```bash
# Clone the repository
git clone https://github.com/yourusername/ocr-lens-ai.git
cd ocr-lens-ai

# Build debug APK
./gradlew assembleDebug

# Build release APK (requires keystore)
./gradlew assembleRelease
```

### Release Signing

For release builds, create a keystore at `keystore.jks` in the project root, or set environment variables:

```
KEYSTORE_PATH=/path/to/keystore.jks
KEYSTORE_PASSWORD=your_password
KEY_ALIAS=ocrlens
KEY_PASSWORD=your_password
```

## Project Structure

```
app/src/main/java/com/ocrlens/
├── data/
│   ├── db/          # Room database and DAOs
│   └── model/       # Data models
├── engine/          # OCR and barcode scanning
├── logger/          # Debug logging system
├── ui/
│   ├── components/  # Reusable Compose components
│   ├── navigation/  # Navigation routes
│   ├── screens/     # Screen composables
│   └── theme/       # Material 3 dark theme
└── util/            # Text cleaning utilities
```

## Tech Stack

- **Kotlin** - 100% Kotlin codebase
- **Jetpack Compose** - Modern declarative UI
- **ML Kit Text Recognition** - On-device OCR
- **CameraX** - Camera integration
- **Room** - Local SQLite database
- **Coroutines + Flow** - Async data handling
- **Material Design 3** - UI components
- **GitHub Actions** - CI/CD

## Target

- Android 10+ (API 29)
- ARM64 (arm64-v8a)
- Dark theme default
- Optimized for phones and tablets

## Privacy

OCR Lens AI processes all data entirely on-device:
- No internet connection required after installation
- No analytics or tracking
- No account system
- No external APIs
- All text recognition runs locally

## License

MIT License - see [LICENSE](LICENSE)
