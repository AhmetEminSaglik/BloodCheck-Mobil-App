# Prod kurulumu

Sunucuya bu klasordeki 3 dosya gider:

| Dosya | Repoda mi? | Aciklama |
|-------|-----------|----------|
| `docker-compose.yml` | Evet | Servisler: MySQL, backend, React |
| `.env` | **Hayir** (gitignore) | `.env.example`'dan kopyalanir, gercek sifreler burada |
| `service-key.json` | **Hayir** (gitignore) | Firebase admin anahtari, imaja gomulmez |

## Backend imajini build / push

`clean` sart: `target/classes` icinde eski bir anahtar kopyasi kalmissa jar'a girmesin.

```
cd ws
mvnw.cmd clean package
docker build -t ahmeteminsaglik/ws-bloodcheck:1.0 .
docker push ahmeteminsaglik/ws-bloodcheck:1.0
```

## Ilk kurulum / guncelleme

```
scp docker-compose.yml .env service-key.json <sunucu>:~/bloodcheck/
ssh <sunucu>
cd ~/bloodcheck
chmod 600 .env service-key.json
docker compose pull
docker compose up -d
docker logs ws-bloodcheck | grep -i firebase   # "Firebase initialized." gorunmeli
```

## Notlar

- `.env` icindeki `JWT_SECRET` zorunlu; yoksa backend acilmaz.
- `CORS_ALLOWED_ORIGINS` varsayilan listenin yerine gecer; domain'i de yaz.
- `MYSQL_PORT` icin `127.0.0.1:3306:3306` onerilir; `3306:3306` veritabanini internete acar.
