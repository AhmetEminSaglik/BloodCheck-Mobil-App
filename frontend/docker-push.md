# Frontend Docker imajı: build ve push

İmaj: `ahmeteminsaglik/react-bloodcheck` (public). Komutlar Windows cmd'de, `frontend` klasöründe çalıştırılır.

## 1. İmajı build et

```
docker build -t ahmeteminsaglik/react-bloodcheck:1.0 .
```

- Lokalde `npm run build` çalıştırmana gerek yok: Dockerfile imajın içinde `npm install` ve `npm run build` yapar, çıkan `build` klasörünü nginx imajına kopyalar.
- API adresi build sırasında koda gömülür. `VITE_API_BASE_URL` verilmezse varsayılan `https://bloodcheck.aesaglik.com/api/1.0/` kullanılır; prod için doğru olan da bu.
- `.dockerignore` sayesinde `node_modules`, `build` ve `.env*` dosyaları imaja kopyalanmaz; paketler imajın içinde temiz kurulur.
- Build öncesi `frontend` klasöründe `.env.local` gibi bir dosya varsa ve içinde `VITE_API_BASE_URL=http://localhost...` yazıyorsa o da imaja kopyalanır ve prod localhost'a gider. Build'den önce kontrol et.

## 2. Push

```
docker push ahmeteminsaglik/react-bloodcheck:1.0
```

## Notlar

- Yeni sürümde tag'i artır (1.1, 1.2, …) ve sunucudaki `ws/prod/.env` içinde `IMAGE_BLOODCHECK_REACT` satırını aynı tag'e güncelle.
- Container içinde nginx 80 portunu dinler; compose'da `REACT_BLOODCHECK_PORT="3000:80"` ile dışarı açılır.
- Frontend imajında gizli bilgi yoktur, Firebase anahtarı sadece backend'de kullanılır.
