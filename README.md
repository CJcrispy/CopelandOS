# CopelandOS

A modular monolith backend for family management — DDD, feature-based packages, IAM-style security.

## Tech stack

- Java 21 · Spring Boot 3.4 · PostgreSQL · Flyway · JWT Bearer auth

## Package layout

```
com.copelandos
├── auth          # Login, password change, OWNER bootstrap
├── users         # User, Role, Permission entities
├── security      # JWT filter, authorization, ownership checks
├── common        # BaseEntity, OwnedEntity, Visibility, audit, exceptions
└── books         # Sample owned-entity module (pattern for future modules)
```

## Run locally

```bash
docker compose up db -d
.\mvnw.cmd spring-boot:run
```

## Authentication

**`POST /api/auth/login`** (public)

```json
{ "username": "chris", "password": "changeMeImmediately" }
```

**Response:**

```json
{
  "accessToken": "...",
  "tokenType": "Bearer",
  "expiresIn": 3600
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
| GET | `/api/hobbies/**` |

All other routes require a valid JWT.

## Roles

| Role | Access |
|------|--------|
| **OWNER** | Full system access (`*:*`) |
| **MEMBER** | Create/edit/delete own content |
| **GUEST** | Public read only (anonymous GET) |

## Ownership pattern

Content entities extend `OwnedEntity` (has `owner`). Services call `OwnershipAuthorizationService.assertCanModify()` before update/delete. Visibility (`PUBLIC`, `FAMILY`, `PRIVATE`) controls read access via `VisibilityAuthorizationService`.

## Bootstrap (`application.yml`)

```yaml
copelandos:
  owner:
    username: chris
    password: changeMeImmediately
```

Creates one OWNER on first startup if none exists. Password must be changed on first login.

## Authorization in code

```java
@PreAuthorize("@authz.hasPermission(authentication, 'users:create')")
@PreAuthorize("@authz.hasRole(authentication, 'OWNER')")
```

## Tests

```bash
.\mvnw.cmd test
```

Requires Docker (Testcontainers).
