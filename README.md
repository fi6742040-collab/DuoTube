# DuoTube

One Android Studio project producing two APKs:
- **Host** (`:host`): Android 8+; run on the main phone. Starts a foreground TCP service on port 47821 and shows a one-time pairing PIN in its notification.
- **Controller** (`:controller`): Android 4.2.2+ (API 17); connect to the Host phone's Wi-Fi IP and PIN, then send media-key commands.

## Build
Open this repository in Android Studio with JDK 17 and Android SDK 35. Build `host` and `controller` separately.

## Current prototype scope
This first commit implements local-network PIN pairing and media-key forwarding. It does **not** yet mirror the Host display/video, stream H.264, or forward touch gestures into YouTube. Android requires explicit screen-capture consent for MediaProjection; injecting taps into another app requires a user-enabled accessibility service and may not work with protected playback. Those are subsequent development steps, not completed features.

## Network
Put both phones on the same Wi-Fi network or connect Controller to the Host phone's hotspot. On Host, start the service and read the PIN from its persistent notification. Enter Host's local IP and PIN on Controller.
