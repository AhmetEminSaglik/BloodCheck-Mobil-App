# BloodCheck Frontend (React + Vite)

Small web panel for BloodCheck: login, add a blood result and delete account.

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

- `/login` – login, stores the JWT in `localStorage`
- `/blood-results/add` – requires login. Admin can choose any patient, a patient can add only their own result.
- `/delete-account` – requires login, deletes the logged-in account

## Docker

```
docker build -t bloodcheck-react-app .
docker run -d -p 3000:80 --name bloodcheck-app bloodcheck-react-app
```
