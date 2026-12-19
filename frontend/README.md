# BloodCheck Frontend (React + Vite)

BloodCheck web site: public home page, login, role based panels, admin panel and account deletion.

## Scripts

| Command | What it does |
|---------|--------------|
| `npm install` | Install dependencies |
| `npm run dev` | Start dev server on http://localhost:3000 |
| `npm test` | Run tests (Vitest) |
| `npm run build` | Production build into `build/` |
| `npm run preview` | Serve the production build locally |

## API address

By default the app calls `https://bloodcheck.aesaglik.com/api/1.0/`.
For local development create `.env.local` (not committed):

```
VITE_API_BASE_URL=http://localhost:8081/api/1.0/
```

## Pages

- `/` – public home page: about the app, live demo statistics (`GET /public/summary`), demo accounts
- `/login` – login, stores the JWT in `localStorage`
- `/home` – requires login. Patient: last 24 hours of measurements and sensor timer. Doctor: own patients. Admin: link to admin panel.
- `/blood-results/add` – requires login. Admin can choose any patient, a patient can add only their own result.
- `/admin` – admin only. Demo statistics and "Reset Database" (`POST /db`, recreates the initial demo data).
- `/delete-account` – public (Google Play account deletion link). Logged-in users delete with one click, others with username + password (`POST /public/account/delete`). The account's measurements, sensor timer and notification tokens are deleted too. Admin account can not be deleted.

## Docker

```
docker build -t bloodcheck-react-app .
docker run -d -p 3000:80 --name bloodcheck-app bloodcheck-react-app
```
