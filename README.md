# Weight Tracker

Weight Tracker is a mobile-first fitness web app for logging body weight in kilograms and reviewing progress insights.

The project contains:
- a Spring Boot backend in `backend/api`
- a Vue 3 frontend in `frontend`
- Docker Compose setups for remote PostgreSQL and local PostgreSQL development

## Current Features

- username/password registration and login
- JWT access tokens
- refresh token rotation through an HttpOnly cookie
- authenticated `/users/me`
- weight-entry CRUD API
- weight insights API with latest weight, previous change, four-week change, min/max, and weekly averages
- Vue/Tailwind dashboard, weight log, and insights pages

## Repository Layout

- `backend/api` contains the Java API
- `frontend` contains the Vue/Tailwind UI
- `docker-compose.yml` starts backend and frontend
- `docker-compose.local.yml` adds local PostgreSQL and Adminer
- `.env.example` documents remote/PostgreSQL environment variables
- `.env.local.example` documents local Docker variables

## Docker Modes

### Remote Database Mode

This mode starts:
- `backend`
- `frontend`

The backend uses the PostgreSQL connection from `.env`.

```bash
docker compose up --build
```

### Local Database Mode

This mode starts:
- `backend`
- `frontend`
- `db`
- `adminer`

```bash
docker compose --env-file .env.local -f docker-compose.yml -f docker-compose.local.yml up --build
```

Adminer is available on the port configured by `ADMINER_PORT`.

## API

All public API routes are prefixed globally with `/api`.

Auth:
- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`
- `GET /api/users/me`

Weight entries:
- `GET /api/weight-entries`
- `POST /api/weight-entries`
- `GET /api/weight-entries/{id}`
- `PUT /api/weight-entries/{id}`
- `DELETE /api/weight-entries/{id}`

Insights:
- `GET /api/weight-insights`

## Running Parts Separately

Backend only:

```powershell
cd backend/api
.\mvnw.cmd spring-boot:run
```

Frontend only:

```bash
cd frontend
npm install
npm run dev
```

The Vite dev server proxies `/api` to `http://localhost:8080`.

## CI

The repository uses GitHub Actions in `.github/workflows/ci.yml`.

Current jobs:
- backend: `./mvnw test`
- frontend: `npm ci` and `npm run build`
