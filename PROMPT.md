OCR Lens AI – Android OCR Camera & Screenshot Reader

A modern Android OCR utility app that can instantly extract text from:
- Live camera view
- Photos
- Screenshots
- Clipboard images

The app must work fully offline after installation and focus on:
- Speed
- Accuracy
- Clean UI
- Privacy
- Debugging
- Reliability

The app should support:
- Real-time OCR from camera preview
- OCR from imported screenshots/images
- Auto-detect copied screenshots
- Multi-language OCR packs
- Copy/share/export text
- Text cleanup tools
- Searchable OCR history
- Dark modern UI
- Floating quick OCR button
- Batch OCR mode
- QR/barcode detection
- Smart paragraph reconstruction
- OCR region selection/cropping
- OCR confidence indicators
- On-device processing only
- No cloud dependency

<REQUIRMENTS>

Use:
- Kotlin
- Android Studio project
- Gradle Kotlin DSL
- Material Design 3
- CameraX
- ML Kit OCR OR Tesseract with local models
- Room database
- Coroutines
- ViewModel architecture
- GitHub Actions CI/CD
- APK auto-builds
- Signed release builds

Target:
- Android 10+
- ARM64 support
- Dark theme default
- Optimized for phones and tablets

Main features:
1. Camera OCR
- Live OCR overlay
- Freeze frame capture
- Tap-to-copy detected text
- Auto-focus
- Flash toggle
- Bounding boxes
- OCR confidence %

2. Screenshot OCR
- Import image
- Share-to-app support
- Gallery picker
- Drag/crop OCR area
- Multi-image OCR queue

3. OCR History
- Search
- Tagging
- Favorites
- Export TXT/PDF
- Delete selected/all

4. Smart Cleanup
- Remove broken OCR spacing
- Auto line merge
- Remove duplicate words
- Detect URLs/emails/phone numbers

5. Privacy
- Fully offline
- No analytics
- No tracking
- No account system
- No external API requirement

6. Debugging & Logging
- Persistent logging system
- Error codes
- Stack traces
- OCR processing diagnostics
- Camera diagnostics
- File import diagnostics
- Crash recovery logs
- Debug export ZIP
- Validation checks everywhere

7. UI/UX
- Compact modern dark UI
- Glow effects
- Smooth animations
- No alert() style popups
- Use status bars/cards/toasts instead
- Responsive layout
- Fast startup

Project structure:
- Clean architecture
- Modular code
- Proper separation of:
  - UI
  - OCR engine
  - Database
  - Logging
  - Utilities
  - Import/export
  - Permissions

GitHub workflow requirements:
- Auto build debug APK
- Auto build signed release APK
- Store APK artifacts
- Auto publish GitHub release
- Reuse SAME keystore every build
- Keep signing compatible with updates
- Save final release APK inside:
  /apk/

Release naming:
OCR-Lens-AI-vX.X.X.apk

Required files:
- README.md
- LICENSE
- CHANGELOG.md
- changes.txt
- .gitignore
- GitHub workflows
- debug logging system
- sample config files
- build instructions

<LNKS / REFERENCES>

https://developer.android.com/training/camerax
https://developers.google.com/ml-kit/vision/text-recognition
https://developer.android.com/topic/architecture
https://developer.android.com/jetpack/androidx/releases/camera
https://developer.android.com/guide/topics/ui/look-and-feel/darktheme
https://github.com/tesseract-ocr/tesseract
https://github.com/tesseract-ocr/tessdata

Project location path /home/jay/Documents/Scripts/AI/OpenCode/OCR-APP/

<EXPECTATIONS>

use github workflows to build the app and put finaly release in apk folder in the project location

Dont edit this file

Never change anything in Backup folders (if it exists) but you can use them as a read-only reference if a mistake is made and you need to fix something

save changes to file(s) in question

then after files are added / edited then save any changes made to changes.txt

Implement persistent error handling and debugging throughout the project. Every failure, exception, or unexpected state should generate a clear error code, detailed debug output, and useful diagnostic information to help identify the exact cause quickly.
Do not remove debugging systems after issues are fixed — keep all error codes, logging, stack traces, validation checks, and diagnostic tools permanently integrated so that any future bugs, crashes, or unexpected behaviour can be traced and resolved efficiently.

always use same keystore for each app made via github workfloes so it can update correctly without requiring uninstallation

Save changes to changes.txt (create if not exists)

tell me when ready to test (stay quiet after acknowledging you got the message / request / mission every time and stay quiet till its ready to test and respond only if fully complete or if you need input from me or if I ask for an update)!

when giving final github release link (where applicable), make sure it points to the newest release but without the tag or filename so I can see the correct location without direct downloading the file as thats best practice!



