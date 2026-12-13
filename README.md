# Secret Santa

## Run locally

Install JDK 21, Node.js 22.12 or later, npm and PostgreSQL. The repository includes the Maven Wrapper.

### 1. Configure the backend

Start PostgreSQL. From the repository root, create an empty database and copy the [environment template](backend/.env.example). Skip either command if the database or local file already exists.

```sh
createdb -U postgres secret_santa
cp backend/.env.example backend/.env
```

Edit `backend/.env`. Set the database credentials, generate a signing key with `openssl rand -hex 32` and paste the output into `JWT_SECRET`. Configure [Resend](#email-delivery) to receive verification codes and assignments.

### 2. Start the API

```sh
cd backend
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run`. The API listens on [localhost:8080](http://localhost:8080).

Flyway runs pending SQL migrations when Spring Boot starts, creating the application tables and constraints in the existing PostgreSQL database.

### 3. Start the frontend

In a second terminal, run these commands from the repository root.

```sh
cd frontend
npm ci
npm run dev
```

Open [localhost:5173](http://localhost:5173). Vite forwards requests under `/api` to `http://localhost:8080` during development.

## Hosted application

[secret-santa-ping.vercel.app](https://secret-santa-ping.vercel.app/) is guaranteed to be available through **10 January 2027**. After that date, availability is no longer guaranteed and the deployment will likely be taken offline.

## Configuration

Spring Boot reads [application.properties](backend/src/main/resources/application.properties) and imports `backend/.env` when started from the repository root or the backend directory. Use one `KEY=value` per line without quotes or `export`. Environment variables override file values. Keep credentials in the local file or deployment settings. Commit only placeholders to `.env.example`.

| Backend variable | Purpose |
| --- | --- |
| `DB_URL` | PostgreSQL JDBC URL, for example `jdbc:postgresql://localhost:5432/secret_santa`. |
| `DB_USERNAME` | PostgreSQL role with permission to connect and create tables in the target schema. |
| `DB_PASSWORD` | Password for that role. |
| `JWT_SECRET` | Private HMAC key used to sign and verify access tokens. Use a random key of at least 32 bytes. |
| `JWT_EXPIRATION` | Access token lifetime in milliseconds. The example uses `3600000` for one hour. |
| `RESEND_API_KEY` | Resend API key with permission to send email. |
| `RESEND_FROM_EMAIL` | Sender address on the verified domain, for example `noreply@example.com`. |
| `FRONTEND_URL` | Browser origin allowed by Spring Security CORS and base URL for links in emails. Use `http://localhost:5173` locally. |
| `EMAIL_VERIFICATION_EXPIRATION_MINUTES` | Verification code lifetime in minutes. Defaults to `10`. |

The frontend reads `VITE_API_BASE_URL` from `frontend/.env` or the build environment. Leave it unset locally to use the Vite proxy. To call the API directly, set it to `http://localhost:8080`. The frontend already includes `/api` in its request paths.

For the hosted deployment, set these values on the respective services. Rebuild the frontend after changing its API URL because Vite embeds it during the build.

| Service | Variable | Value |
| --- | --- | --- |
| Vercel | `VITE_API_BASE_URL` | `https://secret-santa-ping-production.up.railway.app` |
| Railway | `FRONTEND_URL` | `https://secret-santa-ping.vercel.app` |

## Email delivery

The backend sends email through the Resend HTTP API. To send to participants, you need a domain you control and access to its DNS settings.

1. Add the sending domain or subdomain to Resend.
2. Publish the DNS records shown in the [Resend domain setup](https://resend.com/docs/dashboard/domains/introduction) and wait for verification.
3. Create an API key with sending permission. Set `RESEND_API_KEY` and `RESEND_FROM_EMAIL` in the backend environment, then restart the API.

Registration triggers a six-digit verification code. Finishing a saved draw triggers a separate email to each giver with their assigned recipient. In both cases, `EmailService` calls `/emails` after the database transaction commits. A delivery failure is logged and does not undo the transaction. Guest draws use a single request to `/emails/batch`.

## Architecture

The React application calls a Spring Boot REST API over HTTP using JSON. Only the backend connects to PostgreSQL and Resend.

| Layer | Technologies and responsibilities |
| --- | --- |
| Frontend | React 19, TypeScript, React Router, Tailwind CSS and Lucide React. Pages compose reusable components. Hooks manage form state and draw previews. Axios services handle API requests and attach the bearer token. |
| API | Java 21, Spring Boot 4.2, Spring Web MVC and Lombok. Controllers map requests to DTOs. Services validate input, check ownership and manage transactions. |
| Authentication | Spring Security, BCrypt for password hashes and JJWT for signing and validating access tokens. |
| Persistence | Spring Data JPA repositories, Hibernate ORM, the PostgreSQL JDBC driver and PostgreSQL. Flyway manages schema versions. |
| Tooling | Maven Wrapper for the backend. npm, Vite and TypeScript for frontend builds, Oxlint for linting and Prettier for formatting. |

Organizers can save a draft, generate pairings and finish the exchange. The API derives the draw status from `generated_at` and `finished_at`. Organizers can review all pairs. Invited members see their own recipient. Guests can preview pairings in the browser and submit them for email delivery without saving a group.

## Database

The diagram shows the four application tables defined in [V1__initial_db_schema.sql](backend/src/main/resources/db/migration/V1__initial_db_schema.sql).

```mermaid
erDiagram
    users ||--o{ secret_santa_draw : creates
    users |o--o{ secret_santa_draw : generates
    users |o--o{ secret_santa_participant : "has linked entries"
    secret_santa_draw ||--o{ secret_santa_participant : includes
    secret_santa_draw ||--o{ secret_santa_pair : contains
    secret_santa_participant ||--o| secret_santa_pair : gives
    secret_santa_participant ||--o| secret_santa_pair : receives

    users {
        bigint id PK
        varchar first_name
        varchar last_name
        varchar email UK
        varchar password_hash
        varchar role
        boolean is_active
        boolean is_email_verified
        varchar email_verification_code_hash
        timestamptz email_verification_expires_at
        timestamptz email_verification_requested_at
        integer email_verification_failed_attempts
        timestamptz email_verification_locked_until
        timestamptz created_at
        timestamptz updated_at
    }

    secret_santa_draw {
        bigint id PK
        varchar title
        text description
        real budget
        date exchange_date
        varchar place_of_exchange
        bigint created_by_id FK
        bigint generated_by_id FK
        timestamptz generated_at
        timestamptz finished_at
        timestamptz created_at
        timestamptz updated_at
    }

    secret_santa_participant {
        bigint id PK
        bigint draw_id FK
        bigint user_id FK
        varchar name
        varchar email
        timestamptz created_at
    }

    secret_santa_pair {
        bigint id PK
        bigint draw_id FK
        bigint giver_participant_id FK
        bigint receiver_participant_id FK
        timestamptz created_at
    }
```

A participant can join by email before creating an account, so `user_id` is nullable. Each email and each linked user can appear only once per draw. Composite foreign keys keep both participants in the same draw. Each participant can give and receive at most once per draw, and self-pairing is prohibited.

### Change the schema

Hibernate schema generation is disabled with `spring.jpa.hibernate.ddl-auto=none`. Put every schema change in a new SQL file under [backend/src/main/resources/db/migration](backend/src/main/resources/db/migration).

1. Find the highest version in the directory and increment it by one.
2. Name the file `V<number>__<description>.sql` with two underscores. For example, after `V1__initial_db_schema.sql`, the next migration could be `V2__add_draw_notes.sql`.
3. Write the SQL and update the corresponding JPA entities in the same change.
4. Start the backend. Flyway applies pending migrations in version order and records them in `flyway_schema_history`.

Keep applied migration files unchanged. Flyway checks their checksums on startup. To correct an earlier change, add another migration.

## Build and development commands

Run each command from the directory shown.

| Directory | Command | Result |
| --- | --- | --- |
| `backend` | `./mvnw verify` | Runs checks and tests and builds the JAR in `target/`. Use a separate PostgreSQL database for tests that start the application. |
| `frontend` | `npm run build` | Checks TypeScript and builds the production site in `dist/`. |
| `frontend` | `npm run lint` | Runs Oxlint. |
| `frontend` | `npm run format:check` | Checks formatting with Prettier. |
| `frontend` | `npm run format` | Applies Prettier formatting. |

## Author

Edah Ždralović
