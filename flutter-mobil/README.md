# bloodcheck

Personel blood check app.

## API address

- Debug run (Android Studio Run or `flutter run`) uses the local backend from the Android emulator: `http://10.0.2.2:8081/api/1.0`
- Release builds (`flutter build apk` / `flutter build appbundle`) use production: `https://bloodcheck.aesaglik.com/api/1.0`
- Any build can use another address: `--dart-define=API_URL=<address>`
- On a physical phone in debug, pass your computer's LAN IP: `flutter run --dart-define=API_URL=http://<computer-ip>:8081/api/1.0`

See [DEPLOY.md](DEPLOY.md) for details.

## Getting Started

This project is a starting point for a Flutter application.

A few resources to get you started if this is your first Flutter project:

- [Lab: Write your first Flutter app](https://docs.flutter.dev/get-started/codelab)
- [Cookbook: Useful Flutter samples](https://docs.flutter.dev/cookbook)

For help getting started with Flutter development, view the
[online documentation](https://docs.flutter.dev/), which offers tutorials,
samples, guidance on mobile development, and a full API reference.
