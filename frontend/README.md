# Frontend

Vue/Tailwind frontend for the Weight Tracker app.

## Stack

- Vue 3
- Vue Router
- Vue I18n
- Tailwind CSS
- Vite
- Nginx in the production Docker image

## Implemented Routes

- `/` dashboard
- `/weight` weight log
- `/insights` analytics
- `/login`
- `/register`

## Auth

The frontend stores the access token in memory and restores sessions through `/api/auth/refresh`. Login and registration use `username` and `password`.

## API Services

- `src/services/authService.js`
- `src/services/weightEntryService.js`
- `src/services/weightInsightService.js`
- `src/services/apiClient.js`

## Running Locally

```bash
npm install
npm run dev
```

Build:

```bash
npm run build
```

In Vite development, `/api` is proxied to `http://localhost:8080`.

## Docker Backend With Local Vite

Remote database mode:

```bash
docker compose up backend
```

Local database mode:

```bash
docker compose --env-file .env.local -f docker-compose.yml -f docker-compose.local.yml up backend db adminer
```
