# Backend Docker imajı: build ve push

İmaj: `ahmeteminsaglik/ws-bloodcheck` (public). Komutlar Windows cmd'de, `ws` klasöründe çalıştırılır.

## 1. Jar'ı derle

```
mvnw.cmd clean package
```

- `clean` şart: eski `target/classes` içinde anahtar kopyası kalmışsa jar'a, oradan da imaja girer.
- Bu sırada IntelliJ'de aynı anda Maven build çalıştırma; ikisi `target` klasörünü birbirinin elinden alır ve build bozulur.
- Dockerfile jar'ı kendisi derlemez, hazır `target/ws-bloodcheck-1.0.jar` dosyasını kopyalar. (Jar adındaki 1.0 pom versiyonudur, imaj tag'iyle ilgisi yoktur.)

## 2. İmajı build et

```
docker build -t ahmeteminsaglik/ws-bloodcheck:1.0 .
```

## 3. Push'tan önce kontrol: imajda anahtar var mı?

```
docker run --rm --entrypoint jar ahmeteminsaglik/ws-bloodcheck:1.0 tf bloodcheck.jar | findstr /i "service-key adminsdk google-services"
```

Hiçbir şey yazmamalı. Bir satır bile çıkarsa push ETME.

## 4. Push

```
docker push ahmeteminsaglik/ws-bloodcheck:1.0
```

## Notlar

- Yeni sürümde tag'i artır (1.1, 1.2, …) ve sunucudaki `ws/prod/.env` içinde `IMAGE_BLOODCHECK_WS` satırını aynı tag'e güncelle.
- `service-key.json` imaja asla girmez. Lokalde `ws/service-key.json` konumunda durur (gitignore'da). Sunucuda docker-compose ile read-only volume olarak bağlanır, bkz. `ws/prod/README.md`.
