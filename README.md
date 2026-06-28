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
├── books         # Sample owned-entity module (pattern for future modules)
└── project       # Projects, tasks, and labels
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

All other routes require a valid JWT (including `/api/projects/**` — guests cannot access projects).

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

Public GET for guests. **Create with title only** — defaults: `PRIVATE`, empty ingredients/steps/categories. Enrich via PATCH and child endpoints.

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/recipes` | List recipes |
| GET | `/api/recipes/{id}` | Get recipe |
| POST | `/api/recipes` | Create recipe (**title** required) |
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
