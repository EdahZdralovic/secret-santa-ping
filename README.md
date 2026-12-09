# Secret Santa

Spring Boot backend and React + TypeScript + Tailwind CSS frontend.

## Requirements

- Java 21 or newer (verified with Java 25)
- Node.js 22.12+ (verified with Node.js 22.21.1) and npm
- Maven is downloaded automatically by the included Maven wrapper.
- PostgreSQL running locally or on a reachable server.

## Run locally

Create an empty PostgreSQL database named `secret_santa` using your database
administrator account (for example, in pgAdmin or with `createdb -U postgres secret_santa`).
Edit `backend/.env` with your PostgreSQL credentials. If it is missing, copy
`backend/.env.example` to `backend/.env` first. Then start the backend:

```sh
cd backend
./mvnw spring-boot:run
```

The API runs at http://localhost:8080. `GET /api/health` returns the application status.
On Windows, use `mvnw.cmd` instead of `./mvnw`.

`application.properties` explicitly imports the local `.env` as Java properties.
Use `KEY=value` without quotes or `export`; escape literal backslashes as `\\`.
The file is ignored by Git; `.env.example` is the shareable template.
In IntelliJ, use the repository root or `backend` as the run configuration's
working directory. Both locations support loading `backend/.env`.
Actual environment variables override values in the file, so deployments can
still supply `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` without a `.env` file.

Spring Data JPA is installed for entities and repositories. Flyway runs migrations
from `backend/src/main/resources/db/migration` on startup. Add SQL files such as
`V1__create_users.sql` when defining the schema. No application tables exist yet.
Hibernate uses `ddl-auto=validate`, so schema changes belong in Flyway migrations.

In another terminal, start the frontend:

```sh
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. The starter page displays the backend connection status.
Vite forwards `/api` requests to `http://localhost:8080` during development.
Refresh the page after starting the backend if it initially appears offline.

## Checks and builds

Backend tests start the application and require a reachable PostgreSQL database.
Set the connection in `.env` or environment variables, preferably pointing to a dedicated
test database because Flyway will apply migrations to it.

```sh
cd backend
./mvnw verify
```

```sh
cd frontend
npm run lint
npm run build
```

The backend JAR is written to `backend/target`; frontend output is written to
`frontend/dist`. In production, configure your web server to forward `/api` to
the backend; the Vite development proxy is not included in the frontend build.

## Structure

- `backend/src/main/java/com/secretsanta`: application and REST controllers
- `backend/src/main/resources/application.properties`: backend configuration
- `frontend/src/App.tsx`: starter page
- `frontend/src/index.css`: Tailwind CSS entry point
- `frontend/vite.config.ts`: React, Tailwind, and development API proxy

This is the initial scaffold; gift exchange features and persistence can be added next.
