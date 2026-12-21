# Mobil build ve yayın notları

API ve web adresleri `--dart-define` ile verilebilir. Verilmezse aşağıdaki varsayılanlar kullanılır:
debug çalıştırma (`flutter run`, Android Studio Run) lokal backend'e, release build prod'a bağlanır.

| Değişken | Varsayılan | Ne için |
|---|---|---|
| `API_URL` | Debug: `http://10.0.2.2:8081/api/1.0` (emülatörden lokal backend), release: `https://bloodcheck.aesaglik.com/api/1.0` | Backend API adresi |
| `FRONTEND_URL` | `https://bloodcheck.aesaglik.com` | Uygulamanın açtığı web sayfaları (kan değeri ekleme, login) |

## Prod build

APK:

```
flutter build apk --release --dart-define=API_URL=https://bloodcheck.aesaglik.com/api/1.0
```

Play Store (App Bundle):

```
flutter build appbundle --release --dart-define=API_URL=https://bloodcheck.aesaglik.com/api/1.0
```

Yayından önce `pubspec.yaml` içindeki `version` değerini artırmayı unutma.

## Lokal geliştirme

Android emülatöründe ek ayar gerekmez, uygulama bilgisayardaki backend'e bağlanır (backend `local` profiliyle 8081'de çalışırken):

```
flutter run
```

Gerçek telefonda bilgisayarın yerel IP adresini ver (telefon ve bilgisayar aynı ağda olmalı):

```
flutter run --dart-define=API_URL=http://<bilgisayar IP'si>:8081/api/1.0
```

## Loglar

Release build'de loglar tamamen kapalıdır (`main.dart`, `Logger.level = Level.off`), hasta verisi cihaz loglarına yazılmaz.
