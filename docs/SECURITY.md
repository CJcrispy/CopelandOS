# Production Security

Recommendations for deploying CopelandOS securely. These complement built-in controls (JWT lifecycle, security headers, rate limiting, password policy, and audit logging).

## HTTPS

- Terminate TLS at a reverse proxy or load balancer; do not expose the Spring Boot app directly to the public internet on plain HTTP.
- Use valid certificates (Let's Encrypt, ACM, or your CA) and redirect HTTP to HTTPS.
- Set `HSTS_ENABLED=true` in production so the API sends `Strict-Transport-Security` (enabled by default in `application-prod.yml` when using the prod profile).
- Ensure your frontend also loads over HTTPS to avoid mixed-content blocking from Content Security Policy.

## Reverse Proxy

Place nginx, Caddy, Traefik, or an **AWS Application Load Balancer** in front of the application. Step-by-step AWS setup: [aws-deployment.md](aws-deployment.md).

- Terminate TLS and forward `X-Forwarded-For` / `X-Forwarded-Proto` so client IP logging and rate limiting work correctly behind the proxy.
- Limit request body size and idle timeouts at the edge.
- Restrict direct access to the JVM port (8080) to the proxy subnet only.
- Optionally add WAF rules for common attack patterns.

Example nginx location block (illustrative):

```nginx
location / {
    proxy_pass http://127.0.0.1:8080;
    proxy_set_header Host $host;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $scheme;
}
```

## JWT Secret Rotation

CopelandOS signs access tokens with HMAC-SHA256 using `JWT_SECRET`.

**Rotation procedure (no denylist):**

1. Generate a new secret (at least 32 bytes).
2. Deploy with the new secret — all existing access and refresh tokens become invalid immediately.
3. Users re-authenticate via login.

**Token versioning (`users.token_version`):**

- Each access token carries a `tv` claim matching the user's current version.
- Password changes (self-service or OWNER-initiated) increment `token_version` and revoke refresh tokens, invalidating outstanding sessions without maintaining a denylist.
- Future rotation workflows can bump `token_version` per user or globally via admin tooling.

**Recommended settings:**

| Variable | Default | Purpose |
|----------|---------|---------|
| `JWT_ACCESS_TOKEN_EXPIRATION_SECONDS` | 900 (15 min) | Short-lived access tokens |
| `JWT_REFRESH_TOKEN_EXPIRATION_SECONDS` | 604800 (7 days) | Refresh token lifetime |

Refresh tokens are stored hashed (SHA-256) and rotated on each use.

## Bootstrap Disable

The OWNER bootstrap creates the first admin from environment variables. **Disable it after initial setup:**

```bash
OWNER_BOOTSTRAP_ENABLED=false
```

Production startup validation (`ProductionConfigurationValidator`) requires explicit values when bootstrap is enabled, including a password that meets the configured policy.

Never leave bootstrap enabled on a running production deployment once an OWNER account exists.

## Database Security

- Run PostgreSQL on a private network; do not expose port 5432 to the internet.
- Use strong, unique credentials via `DATABASE_USERNAME` and `DATABASE_PASSWORD`.
- Prefer TLS for database connections when the DB is not on localhost (configure JDBC URL with `sslmode=require` as needed).
- Apply least-privilege: the application user needs DML/DDL for Flyway migrations only during deploy; consider separate migration and runtime roles in hardened environments.
- Enable automated backups and test restores.
- Keep PostgreSQL patched and monitor for failed login attempts at the DB layer.

## Additional Built-in Controls

| Control | Configuration |
|---------|---------------|
| Login rate limiting | `LOGIN_RATE_LIMIT_*` under `copelandos.security.login-rate-limit` |
| Account lockout | `AUTH_MAX_FAILED_ATTEMPTS`, `AUTH_LOCKOUT_MINUTES` |
| Password policy | `copelandos.security.password-policy` (min length, complexity) |
| Security headers | `copelandos.security.headers` (CSP, X-Frame-Options, etc.) |
| CORS | `CORS_ALLOWED_ORIGINS` (required in prod) |
| Actuator | Only `/actuator/health` and `/actuator/info` exposed in prod |

## Audit Logging

Security events are written as structured SLF4J logs (`event=...` key-value pairs):

- Authentication success/failure
- Password changes
- Role changes (permissions follow roles)
- OWNER actions (user CRUD)
- Resource creation events

Forward application logs to your SIEM or log aggregator in production. Logs never include passwords or tokens.

## Environment Checklist

Before going live, verify:

- [ ] `SPRING_PROFILES_ACTIVE=prod`
- [ ] `JWT_SECRET` is at least 32 bytes and stored in a secrets manager
- [ ] `DATABASE_*` credentials are strong and network-restricted
- [ ] `CORS_ALLOWED_ORIGINS` lists only trusted frontend origins
- [ ] `OWNER_BOOTSTRAP_ENABLED=false` after first OWNER exists
- [ ] HTTPS and HSTS enabled at the edge
- [ ] `.env` is not committed to version control
