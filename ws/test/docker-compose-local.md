# Lokal geliştirme ortamı

Bu klasördeki `docker-compose.yml` sadece **lokal geliştirme** için MySQL kaldırır. İçindeki kullanıcı/şifre demo değerleridir, prod'da kullanılmaz.

## 1. MySQL'i başlat

`ws/test` klasöründe:

```
docker compose up -d
```

- Durdurmak: `docker compose down` (veriyi de silmek için `docker compose down -v`)
- 3306 doluysa: `LOCAL_MYSQL_PORT=3307 docker compose up -d` ve uygulamaya da `LOCAL_MYSQL_PORT=3307` env'i ver

## 2. Uygulamayı `local` profiliyle çalıştır

IntelliJ Run Configuration → **Active profiles**: `local`

Ek env değişkeni gerekmez; değerler `application-local.properties` içinde. (Daha önce eklediğin `SPRING_DATASOURCE_URL` varsa sil.)

- Admin: `AES` / `admin_local` (değiştirmek için `ADMIN_PASSWORD` env)
- Demo: `doctor1`…`doctor5`, `patient1`…`patient20`, şifre `pass`
- Sahte sensör ölçümleri açık: her hastanın sensör süresi (PatientTimer) dolunca yeni ölçüm üretilir. Kapatmak için `SENSOR_SIMULATOR_ENABLED=false`.
