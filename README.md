# CopelandOS

A modular monolith backend for family management — DDD, feature-based packages, IAM-style security.

## Tech stack

- Java 21 · Spring Boot 3.4 · PostgreSQL · Flyway · JWT Bearer auth

## Package layout

```
com.copelandos
├── auth          # Login, password change, OWNER bootstrap
├── users         # User administration (OWNER for mutations)
├── security      # JWT filter, authorization, ownership checks
├── common        # BaseEntity, OwnedEntity, Visibility, audit, exceptions
├── books         # Book collection module
├── games         # Game collection module
├── recipes       # Cookbook module
├── colognes      # Cologne collection module
├── photos        # Uploaded photos
├── goals         # Yearly goals and bingo card
└── project       # Projects, tasks, and labels
```

## Run locally

Uses the **dev** profile by default (`spring.profiles.default=dev`).

```bash
docker compose up db -d
.\mvnw.cmd spring-boot:run
```

For the full containerized production stack, see [Production deployment (Docker)](#production-deployment-docker).

Optional overrides via environment variables (see [Configuration](#configuration) below).

## Spring profiles

| Profile | Purpose | Activate |
|---------|---------|----------|
| **dev** | Local development (default) | Automatic, or `SPRING_PROFILES_ACTIVE=dev` |
| **prod** | Production deployment | `SPRING_PROFILES_ACTIVE=prod` |
| **test** | Automated tests | `@ActiveProfiles("test")` in tests |

Profile files: `application.yml` (shared), `application-dev.yml`, `application-prod.yml`, `application-test.yml`.

Secrets and environment-specific values live in profiles — **never commit `.env`** (use `.env.example` as a template).

## Authentication

**`POST /api/auth/login`** (public)

```json
{ "username": "chris", "password": "ChangeMeImmediately1!" }
```

**Response:**

```json
{
  "accessToken": "...",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "refreshToken": "...",
  "refreshExpiresIn": 604800
}
```

Use on all protected requests:

```
Authorization: Bearer <accessToken>
```

**`POST /api/auth/change-password`** (authenticated) — required after first OWNER login.

## Public endpoints (no JWT)

| Method | Path |
|--------|------|
| POST | `/api/auth/login` |
| GET | `/api/books/**` |
| GET | `/api/games/**` |
| GET | `/api/recipes/**` |
| GET | `/api/colognes` |
| GET | `/api/photos/{id}` |

All other routes require a valid JWT (including `/api/projects/**` and `/api/users/**`).

## Users (`/api/users`)

| Method | Path | Who |
|--------|------|-----|
| GET | `/api/users` | Authenticated |
| GET | `/api/users/me` | Authenticated (current user profile) |
| GET | `/api/users/{id}` | Authenticated |
| POST | `/api/users` | **OWNER** only |
| PATCH | `/api/users/{id}` | **OWNER** only |
| DELETE | `/api/users/{id}` | **OWNER** only |

## Projects (`/api/projects`)

Authenticated endpoints. **Create with title only** — defaults: `IDEA`, `MEDIUM`, `OTHER`, `PRIVATE`. Enrich via PATCH and child endpoints.

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/projects` | List projects (filter, paginate, sort) |
| GET | `/api/projects/{id}` | Get project |
| POST | `/api/projects` | Create project (**title** required) |
| PATCH | `/api/projects/{id}` | Update metadata |
| DELETE | `/api/projects/{id}` | Delete project |
| GET | `/api/projects/{id}/tasks` | List tasks |
| POST | `/api/projects/{id}/tasks` | Add task |
| PATCH | `/api/projects/{id}/tasks/{taskId}` | Update task |
| DELETE | `/api/projects/{id}/tasks/{taskId}` | Delete task |
| POST | `/api/projects/{id}/labels` | Add label |
| DELETE | `/api/projects/{id}/labels/{labelId}` | Remove label |

## Recipes (`/api/recipes`)

Public GET for guests. Create and replace take the whole recipe; only the title is required, and it defaults to `PRIVATE`.

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/recipes` | List recipes |
| GET | `/api/recipes/{id}` | Get recipe |
| POST | `/api/recipes` | Create recipe (**title** required) |
| POST | `/api/recipes/import` | Read a recipe from a web page, without saving it |
| PUT | `/api/recipes/{id}` | Replace the whole recipe |
| PATCH | `/api/recipes/{id}` | Update metadata |
| DELETE | `/api/recipes/{id}` | Delete recipe |
| POST | `/api/recipes/{id}/ingredients` | Add ingredient |
| PATCH | `/api/recipes/{id}/ingredients/{ingredientId}` | Update ingredient |
| DELETE | `/api/recipes/{id}/ingredients/{ingredientId}` | Remove ingredient |
| POST | `/api/recipes/{id}/steps` | Add step |
| PATCH | `/api/recipes/{id}/steps/{stepId}` | Update step |
| DELETE | `/api/recipes/{id}/steps/{stepId}` | Remove step |
| POST | `/api/recipes/{id}/categories` | Add category |
| DELETE | `/api/recipes/{id}/categories/{categoryId}` | Remove category (`categoryId` = enum value) |

## Colognes (`/api/colognes`)

Public GET for guests. Records default to `PRIVATE`.

| Method | Path | Description |
|--------|------|-------------|
| GET, POST | `/api/colognes` | List or add bottles (**name**, **color**, **remainingPercent** required) |
| PUT, DELETE | `/api/colognes/{id}` | Replace or delete a bottle |

PUT is a full replacement: omitted fields are cleared.

## Photos (`/api/photos`)

`POST` a JPEG (up to 5 MB, login required) and store the returned path as an item's image. `GET /api/photos/{id}` needs no login: anyone with the full address can open the photo.

## Household (`/api/household`)

People and contacts for the command center. Always requires a login. Records default to `FAMILY` and can never be `PUBLIC`.

| Method | Path | Description |
|--------|------|-------------|
| GET, POST | `/api/household/people` | List or add people (**name** required) |
| PUT, DELETE | `/api/household/people/{id}` | Replace or delete a person (their contacts are kept) |
| GET, POST | `/api/household/contacts` | List or add contacts (**name**, **category** required) |
| PUT, DELETE | `/api/household/contacts/{id}` | Replace or delete a contact |

PUT is a full replacement: omitted fields are cleared.

## Goals (`/api/goals`)

Yearly goals and their squares on a 5x5 bingo card (24 goals and a free middle square). Always requires a login. People only ever see their own, OWNER included.

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/goals?year=2027` | List goals |
| POST | `/api/goals` | Add goals (**year**, **titles** required); each gets a random empty square |
| POST | `/api/goals/shuffle?year=2027` | Deal a new card |
| PUT, DELETE | `/api/goals/{id}` | Update (**title**, **done** required) or delete a goal |

## Roles

| Role | Access |
|------|--------|
| **OWNER** | Full system access (`*:*`) |
| **MEMBER** | Create/edit/delete own content, read `FAMILY` content |
| **GUEST** | Public read only (anonymous GET) |

## Ownership pattern

Content entities extend `OwnedEntity` (has `owner`). Services call `OwnershipAuthorizationService.assertCanModify()` before update/delete. Visibility (`PUBLIC`, `FAMILY`, `PRIVATE`) controls read access via `VisibilityAuthorizationService`: `FAMILY` records are readable by every signed-in OWNER or MEMBER.

## Bootstrap OWNER account

On first startup, when `OWNER_BOOTSTRAP_ENABLED=true` and no OWNER exists, the app creates one account from environment variables.

**Development** defaults (`application-dev.yml`): username `chris`, password `ChangeMeImmediately1!` — change on first login.

**Production:** set `OWNER_BOOTSTRAP_ENABLED=true` only for the **initial** deployment, provide `OWNER_USERNAME`, `OWNER_EMAIL`, `OWNER_DISPLAY_NAME`, and `OWNER_PASSWORD`, then set `OWNER_BOOTSTRAP_ENABLED=false` on all subsequent deploys.

## Authorization in code

User mutations use `@PreAuthorize` with the `authz` bean. Content modules enforce ownership in services:

```java
@PreAuthorize("@authz.hasRole(authentication, 'OWNER')")  // UserController mutations
accessHelper.assertCanModify(currentUser, entity);           // Owned content modules
```

## Configuration

All secrets are supplied via **environment variables**. Copy `.env.example` to `.env` for Docker Compose.

### Required in production (`prod` profile)

| Variable | Description |
|----------|-------------|
| `DATABASE_URL` | PostgreSQL JDBC URL |
| `DATABASE_USERNAME` | Database user |
| `DATABASE_PASSWORD` | Database password |
| `JWT_SECRET` | HMAC signing key (minimum 32 bytes) |
| `CORS_ALLOWED_ORIGINS` | Comma-separated frontend origins, e.g. `https://copelandos.app` |

Startup **fails fast** if any required production value is missing or if `JWT_SECRET` is too short.

### Optional

| Variable | Default (prod) | Description |
|----------|----------------|-------------|
| `JWT_ACCESS_TOKEN_EXPIRATION_SECONDS` | `900` | Access token TTL (15 minutes) |
| `JWT_REFRESH_TOKEN_EXPIRATION_SECONDS` | `604800` | Refresh token TTL (7 days) |
| `JWT_EXPIRATION_SECONDS` | — | Legacy alias for access token TTL |
| `HSTS_ENABLED` | `true` | Send Strict-Transport-Security header |
| `LOGIN_RATE_LIMIT_ENABLED` | `true` | Enable login endpoint rate limiting |
| `LOGIN_RATE_LIMIT_MAX_ATTEMPTS` | `20` | Max login attempts per IP per window |
| `LOGIN_RATE_LIMIT_WINDOW_SECONDS` | `60` | Rate limit sliding window |
| `PORT` | `8080` | HTTP port (ECS / container) |
| `SERVER_PORT` | `8080` | Alias for local tooling |
| `OWNER_BOOTSTRAP_ENABLED` | `false` | Create initial OWNER when none exists |
| `OWNER_USERNAME` | — | Required when bootstrap enabled |
| `OWNER_EMAIL` | — | Required when bootstrap enabled |
| `OWNER_DISPLAY_NAME` | — | Required when bootstrap enabled |
| `OWNER_PASSWORD` | — | Required when bootstrap enabled |
| `AUTH_MAX_FAILED_ATTEMPTS` | `5` | Login lockout threshold |
| `AUTH_LOCKOUT_MINUTES` | `15` | Lockout duration |

### Development defaults

| Variable | Dev default |
|----------|-------------|
| `DATABASE_URL` | `jdbc:postgresql://localhost:5432/copelandos` |
| `JWT_SECRET` | Dev-only placeholder (32+ chars) |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:3000` (override via env; dev YAML also allows `http://localhost:5173`) |

## Production deployment (Docker)

CopelandOS ships with a multi-stage Dockerfile and a production Compose file. Configuration lives in `.env` (never commit it).

### Quick start

```bash
cp .env.example .env
# Edit .env — set DATABASE_PASSWORD, JWT_SECRET, CORS_ALLOWED_ORIGINS, etc.

docker compose -f docker-compose.prod.yml up -d --build
```

Verify the stack:

```bash
docker compose -f docker-compose.prod.yml ps
curl http://localhost:8080/actuator/health
```

Stop:

```bash
docker compose -f docker-compose.prod.yml down
```

Data persists in the `<project>_copelandos_pgdata` volume (project = `COMPOSE_PROJECT_NAME`, default: the folder name) across restarts. To remove data as well: `docker compose -f docker-compose.prod.yml down -v`.

### Compose services

| Service | Description |
|---------|-------------|
| **api** | Spring Boot application (built from `Dockerfile`) |
| **postgres** | PostgreSQL 16 with persistent storage |

Both services use `restart: unless-stopped`. Optional future services (Redis, nginx) are commented in `docker-compose.prod.yml`.

### Environment variables

Docker Compose loads `.env` from the project root automatically. Copy `.env.example` as a template.

**Required in `.env` for production:**

| Variable | Description |
|----------|-------------|
| `DATABASE_USERNAME` | PostgreSQL user (also used as `POSTGRES_USER`) |
| `DATABASE_PASSWORD` | PostgreSQL password |
| `JWT_SECRET` | HMAC signing key (minimum 32 bytes) |
| `CORS_ALLOWED_ORIGINS` | Comma-separated frontend origins |

`DATABASE_URL` defaults to `jdbc:postgresql://postgres:5432/copelandos` — the hostname `postgres` matches the Compose service name.

See [Configuration](#configuration) for the full list of optional variables (JWT TTL, rate limiting, OWNER bootstrap, etc.).

### Database initialization

1. On first `up`, PostgreSQL creates the database and user from `POSTGRES_DB`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD` in `.env`.
2. Data is stored in the volume `<project>_copelandos_pgdata` (`/var/lib/postgresql/data` inside the container).
3. The postgres port is published on **127.0.0.1 only** (`POSTGRES_PORT`, default 5432), so it is reachable from the host itself (e.g. a DB tool over an SSH tunnel) but never from the network.

### Flyway migrations

Schema migrations run automatically when the **api** container starts. Flyway is enabled in all profiles and reads scripts from `src/main/resources/db/migration/`.

- Migrations apply in version order (`V1__…`, `V2__…`, etc.).
- On subsequent deploys, only new migrations run.
- If a migration fails, the api container exits; check logs with `docker compose -f docker-compose.prod.yml logs api`.

Rebuild and redeploy after code changes:

```bash
docker compose -f docker-compose.prod.yml up -d --build
```

### Dockerfile

The production image uses:

- **Multi-stage build** — Maven + Eclipse Temurin 21 JDK for compile, Temurin 21 JRE Alpine for runtime
- **Non-root user** — runs as `copelandos` (UID 10001)
- **Minimal footprint** — Alpine JRE, dependency layer caching, `.dockerignore`
- **HEALTHCHECK** — polls `GET /actuator/health`

### First OWNER account

For the initial deployment when no OWNER exists:

1. Set `OWNER_BOOTSTRAP_ENABLED=true` in `.env` along with `OWNER_USERNAME`, `OWNER_EMAIL`, `OWNER_DISPLAY_NAME`, and a policy-compliant `OWNER_PASSWORD`.
2. Start the stack and log in via `POST /api/auth/login`.
3. Set `OWNER_BOOTSTRAP_ENABLED=false` in `.env` and redeploy.

OpenAPI spec: `openapi.json`. Security hardening: [docs/SECURITY.md](docs/SECURITY.md).

### AWS ECS Fargate + RDS

For cloud beta deployment on AWS (ECS Fargate, private RDS, Application Load Balancer, Vercel frontend), follow [docs/aws-deployment.md](docs/aws-deployment.md).

### Home server: branches and automatic deploys

- `main` and `test` are protected: changes only land through a pull request (no direct or force pushes, no exceptions).
- Every pull request runs the [UI tests](https://github.com/CJcrispy/copelandos-ui-tests) ([pr-tests.yml](.github/workflows/pr-tests.yml)), which must pass before it can merge. It also needs approval from a code owner ([CODEOWNERS](.github/CODEOWNERS)); repo admins can merge their own without it.
- Merging a PR into `test` deploys the test API (behind https://test.copelandos.app); merging a PR into `main` deploys prod (behind https://copelandos.app).
- [.github/workflows/deploy.yml](.github/workflows/deploy.yml) asks the private `homelab-infra` repo to deploy the pushed commit: its runner on the server resets the environment's checkout to that commit and runs `docker compose up -d --build --wait` (the env's `.env` sets `COMPOSE_FILE=docker-compose.prod.yml`), failing if the API or database don't become healthy. A failed deploy alerts Discord and ntfy and shows in `homelab-infra`'s Actions tab. Flyway migrations run on API startup.
- DB access (e.g. DBeaver): SSH tunnel to the server, then `localhost:5432` (prod) or `localhost:5433` (test); credentials are in that environment's `api/.env`.

## Local development vs production

| | Local | Production |
|---|-------|------------|
| Compose file | `docker-compose.yml` | `docker-compose.prod.yml` |
| Database | `db` service, port 5432 exposed | `postgres` service, internal network only |
| API | `.\mvnw.cmd spring-boot:run` (dev profile) | `api` container (prod profile) |
| Secrets | Dev defaults in `application-dev.yml` | Required in `.env` |

```bash
# Local: database only
docker compose up -d
.\mvnw.cmd spring-boot:run
```

## Monitoring

Spring Boot Actuator endpoints (public, no JWT required):

| Endpoint | Description |
|----------|-------------|
| `GET /actuator/health` | Application, database, and disk space health |
| `GET /actuator/info` | Application name, version, build time, Java and Spring Boot versions |

In the **prod** profile, only `health` and `info` are enabled; all other actuator endpoints are disabled.

### Structured operational logs

Security and lifecycle events are logged via SLF4J in a structured `event=...` format:

- `application_startup` / `application_shutdown`
- `authentication_success` / `authentication_failure`
- `password_change` / `role_change` / `owner_action`
- `user_creation` / `user_deletion`
- `book_creation` / `recipe_creation` / `project_creation`
- `unhandled_exception` (full stack trace logged server-side only)

Passwords and JWTs are never logged.

## Production security

See [docs/SECURITY.md](docs/SECURITY.md) for HTTPS, reverse proxy, JWT secret rotation, bootstrap disable, and database hardening recommendations.

Built-in controls include short-lived access tokens (15 min default), refresh token rotation, token versioning, login rate limiting, password complexity policy, and security response headers (CSP, HSTS in prod, etc.).

## Tests

```bash
.\mvnw.cmd test
```

Requires Docker (Testcontainers).
