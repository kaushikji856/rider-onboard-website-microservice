# Rider Recruitment Portal

Modular monolith for rider recruitment. The React frontend and the Spring Boot API are separate deployable applications in this repository.

## Layout

```text
frontend/     React + Vite + TypeScript
backend/      Java 21 + Spring Boot modular monolith
```

Backend packages under `com.riderrecruitment`:

| Package | Responsibility |
| --- | --- |
| `api` | HTTP controllers and request contracts |
| `application` | Use cases |
| `domain` | Business model and rules |
| `security` | Browser and access configuration |
| `infrastructure` | Persistence, document storage, and file inspection |

## Prerequisites

Install these locally. A global Maven install is not required.

- Git
- Node.js 22 or newer (this project was scaffolded with Node.js 26)
- JDK 21 (Temurin or another OpenJDK 21 build)
- Docker Desktop
- PostgreSQL 17, for example the local `rider-postgres` container on port `5432`

On this Windows machine the installers are present, but a new terminal may not have them on `PATH`. Add these directories to the user `PATH`, and set `JAVA_HOME` to the JDK folder:

```text
C:\Program Files\Git\cmd
C:\Program Files\nodejs
C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot\bin
```

```text
JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot
```

Open a new terminal after changing `PATH`.

## Frontend

From `frontend`:

```powershell
npm install
npm run dev
```

The dev server is http://localhost:5173. The port is fixed in `vite.config.ts`.

The API base URL comes from `VITE_API_BASE_URL`. Local development already sets it in `frontend/.env.development`:

```text
VITE_API_BASE_URL=http://localhost:8080
```

`frontend/.env.example` shows the same variable. Copy it to `frontend/.env.local` when you need a machine-specific override. Vite only exposes variables that start with `VITE_`. Do not put secrets in frontend environment files.

Production builds read `VITE_API_BASE_URL` at build time. When it is unset, the client falls back to `http://localhost:8080`.

Check the production bundle with:

```powershell
npm run build
```

## Backend

Set the database password and admin security values in the environment before starting the API. Do not put them in source files.

```powershell
$env:RIDER_DB_PASSWORD = "<password>"
$env:ADMIN_JWT_SECRET = "<at-least-32-byte-secret>"
$env:ADMIN_BOOTSTRAP_EMAIL = "<admin-email>"
$env:ADMIN_BOOTSTRAP_PASSWORD = "<admin-password>"
$env:ADMIN_BOOTSTRAP_NAME = "<admin-name>"
```

The JWT secret must be at least 32 bytes. Bootstrap creates the first admin only when `admin_users` is empty. Restarting the API does not overwrite an existing admin password. To rotate credentials, update the stored BCrypt hash through a controlled operational process, or replace the unused bootstrap values before the first start.

Optional overrides:

```text
RIDER_DB_HOST=localhost
RIDER_DB_PORT=5432
RIDER_DB_NAME=rider_recruitment
RIDER_DB_USERNAME=rider_admin
RIDER_DOCUMENT_STORAGE_DIR=./var/documents
```

Email notifications use Google SMTP. Set these before enabling delivery. Do not put the password in source files or logs.

```text
MAIL_ENABLED=true
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SMTP_USERNAME=<google-account>
SMTP_PASSWORD=<app-password>
MAIL_FROM=<sender-address>
MAIL_FROM_NAME=Rider Recruitment
MAIL_ADMIN_RECIPIENT=<optional-extra-admin-address>
```

When `MAIL_ENABLED` is false, applications and status changes are still saved and notification events stay pending. Enabled administrators also receive the new-application notification.

From `backend`, with `JAVA_HOME` set:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

The first Maven command downloads Maven 3.9.16 into your user directory. Later commands reuse it.

The API listens on http://localhost:8080. Health is http://localhost:8080/actuator/health and returns HTTP 200 with status `UP` when the process and database are available.

Public submission endpoint:

```text
POST /api/v1/applications
Content-Type: multipart/form-data
```

Admin authentication endpoints:

```text
GET  /api/v1/admin/auth/csrf
POST /api/v1/admin/auth/login
POST /api/v1/admin/auth/refresh
POST /api/v1/admin/auth/logout
GET  /api/v1/admin/auth/me
```

Login returns a short-lived JWT access token and sets an HttpOnly refresh cookie. Refresh and logout require the CSRF header from `/csrf`. There is no public admin registration endpoint.

The frontend keeps the access token in memory only. After a page refresh it restores the session through `POST /api/v1/admin/auth/refresh`. Staff sign in at http://localhost:5173/admin/login and, after a successful login, continue to the protected dashboard at http://localhost:5173/admin.

Admin dashboard APIs, all requiring `ROLE_ADMIN`:

```text
GET /api/v1/admin/dashboard/summary
GET /api/v1/admin/applications
GET /api/v1/admin/applications/{id}
```

In production, set `ADMIN_COOKIE_SECURE=true` and serve the site over HTTPS. Keep the frontend and API on the same site when the refresh cookie uses `SameSite=Lax`.

Application records are not exposed through public GET endpoints. Uploaded documents are stored on disk behind a storage abstraction and are not served as static files.

`backend/src/main/resources/application.yml` holds the shared configuration: port `8080`, datasource settings, Flyway, HikariCP, multipart limits, the health endpoint, CORS for `http://localhost:5173`, and admin security settings that read secrets from the environment. Actuator health uses its own CORS settings, so that origin is allowed there as well.

Hibernate is configured with `ddl-auto=validate`. Schema changes belong in Flyway migrations under `backend/src/main/resources/db/migration`.

For a machine-specific override, copy `application-local.yml.example` to `application-local.yml` and start with:

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local
```

`application-local.yml` is gitignored. Do not commit passwords, tokens, or connection strings.

Maven tests start an isolated PostgreSQL 17 Testcontainer. Docker must be running.

## Run both applications

Use two terminals.

Terminal 1, from `backend`:

```powershell
.\mvnw.cmd spring-boot:run
```

Terminal 2, from `frontend`:

```powershell
npm run dev
```

Open http://localhost:5173. The home page shows the configured API base URL.

## Not in this phase

- Cloud object storage
- Deployment manifests
