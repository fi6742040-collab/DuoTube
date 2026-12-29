# DuoTube

One Android app, installed on both phones. Select **Server Mode** on the phone that runs YouTube and **Controller Mode** on the older phone.

- Minimum Android: 4.2.2 (API 17)
- Same Wi-Fi or hotspot required
- Server TCP port: 47821
- Debug APK is built by GitHub Actions as artifact `DuoTube-single-apk`

## Current prototype scope

The current prototype pairs the two phones and sends Android media-key commands (play/pause, next, previous) to the Server phone. It does **not yet** mirror the YouTube video/screen to the Controller phone or forward touch/swipe gestures. Screen streaming and touch forwarding are separate implementation work and are not claimed as working in this build.
