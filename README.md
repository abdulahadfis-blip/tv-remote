# Samsung TV Remote

A native Android Samsung TV remote with a matching GitHub Pages interface.

## GitHub Pages interface

The web page is a responsive remote control preview and IP-address setup screen. Browsers cannot reliably establish Samsung's local LAN WebSocket/API connection from GitHub Pages due to Mixed Content and local-network restrictions. Use the Android app for real TV control.

## Android app

1. Install the app on an Android phone.
2. Connect the phone and Samsung TV to the same Wi-Fi network.
3. Enter the TV IP address and tap **Pair**.
4. Accept the pairing prompt shown on the TV.
5. Use the remote controls.

The app implements Samsung's TV WebSocket API for modern Samsung TVs. Older TVs or TVs with network control disabled may not respond.

## Requirements

- Android 7.0 or newer
- Samsung TV on the same local network
- Network remote control enabled on the TV
- Android 12+ for automatic local-network discovery
