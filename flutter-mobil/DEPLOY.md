# Mobil build ve yayın notları

API ve web adresleri koda gömülü değildir, build sırasında `--dart-define` ile verilir.
Hiçbiri verilmezse prod adresleri kullanılır.

| Değişken | Varsayılan | Ne için |
|---|---|---|
| `API_URL` | `https://bloodcheck.aesaglik.com/api/1.0` | Backend API adresi |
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

Android emülatöründen bilgisayardaki backend'e bağlanmak için (backend `local` profiliyle 8081'de çalışırken):

```
flutter run --dart-define=API_URL=http://10.0.2.2:8081/api/1.0
```

Gerçek cihazda `10.0.2.2` yerine bilgisayarın yerel IP adresini yaz.

## Loglar

Release build'de loglar tamamen kapalıdır (`main.dart`, `Logger.level = Level.off`), hasta verisi cihaz loglarına yazılmaz.
