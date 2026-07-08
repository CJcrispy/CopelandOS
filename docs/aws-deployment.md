# AWS Deployment Guide — CopelandOS Beta

Manual deployment steps for running CopelandOS on **ECS Fargate** with **Amazon RDS PostgreSQL** and an **Application Load Balancer**. The Vercel frontend connects over HTTPS to the ALB.

This guide does **not** create AWS resources automatically. Use it as a checklist for a controlled cloud beta.

## Architecture

```
Vercel frontend (HTTPS)
        |
        v
Application Load Balancer (HTTPS termination)
        |
        v
ECS Fargate tasks (HTTP, stateless Spring Boot)
        |
        v
Amazon RDS PostgreSQL (private subnet, no public access)
```

## Prerequisites

- AWS account with permissions for VPC, RDS, ECS, ECR, ALB, IAM, and Secrets Manager or SSM
- AWS CLI configured locally
- Docker installed locally
- CopelandOS repository cloned

## Secrets management

Store production secrets in **AWS Secrets Manager** or **SSM Parameter Store** (SecureString). Do **not** commit secrets to git or embed them in task definition JSON in source control.

Recommended secrets:

| Secret | Environment variable |
|--------|---------------------|
| Database password | `DATABASE_PASSWORD` |
| JWT signing key | `JWT_SECRET` |
| OWNER bootstrap password | `OWNER_PASSWORD` |

Reference secrets in the ECS task definition `secrets` block (see step 13).

---

## Deployment steps

### 1. Create or select a VPC

Use an existing VPC or create one with at least two Availability Zones. ECS Fargate and RDS require subnets in multiple AZs for high availability.

### 2. Create public subnets for the Application Load Balancer

Create public subnets (one per AZ) with routes to an Internet Gateway. The ALB must be internet-facing for the Vercel frontend to reach the API.

### 3. Create private subnets for ECS tasks and RDS

Create private subnets (one per AZ) for:

- ECS Fargate tasks (no public IP required when using a NAT Gateway for outbound traffic, or use VPC endpoints)
- RDS PostgreSQL (no public access)

Ensure private subnets have outbound connectivity (NAT Gateway or VPC endpoints for ECR, CloudWatch Logs, Secrets Manager).

### 4. Create an RDS PostgreSQL instance

- Engine: **PostgreSQL 16** (or compatible with Flyway migrations)
- **Public access: No**
- Deploy in **private subnets** via a DB subnet group
- Note the endpoint hostname, port, and database name

Example JDBC URL format (set as `DATABASE_URL`):

```
jdbc:postgresql://your-rds-endpoint.region.rds.amazonaws.com:5432/copelandos
```

For encrypted connections, append `?sslmode=require` if your RDS instance enforces SSL.

### 5. Create an RDS security group

Create a security group for RDS (`copelandos-rds-sg`).

### 6. Create an ECS task security group

Create a security group for Fargate tasks (`copelandos-ecs-sg`):

- **Inbound:** TCP port 8080 (or your `PORT` value) from the ALB security group only
- **Outbound:** All traffic (or restrict to RDS, ECR, CloudWatch as needed)

### 7. Allow PostgreSQL from ECS tasks only

Add an **inbound rule** to `copelandos-rds-sg`:

| Type | Port | Source |
|------|------|--------|
| PostgreSQL | 5432 | `copelandos-ecs-sg` |

### 8. Do not expose PostgreSQL publicly

Do **not** add a rule allowing `0.0.0.0/0` on port 5432. RDS must remain reachable only from ECS tasks inside the VPC.

### 9. Create an ECR repository

```bash
aws ecr create-repository --repository-name copelandos-api --region your-region
```

Note the repository URI.

### 10. Build the Docker image

From the repository root:

```bash
docker build -t copelandos-api:latest .
```

The image uses a multi-stage build (Maven + Temurin 21 JDK → Temurin 21 JRE Alpine), runs as a non-root user, and includes a container health check on `/actuator/health`.

### 11. Push the image to ECR

```bash
aws ecr get-login-password --region your-region | docker login --username AWS --password-stdin your-account.dkr.ecr.your-region.amazonaws.com

docker tag copelandos-api:latest your-account.dkr.ecr.your-region.amazonaws.com/copelandos-api:latest

docker push your-account.dkr.ecr.your-region.amazonaws.com/copelandos-api:latest
```

### 12. Create an ECS Fargate cluster

```bash
aws ecs create-cluster --cluster-name copelandos-beta --region your-region
```

### 13. Create an ECS task definition

Register a Fargate task definition with:

- **Launch type:** FARGATE
- **CPU / memory:** e.g. 512 CPU (0.5 vCPU), 1024 MiB for beta
- **Container port:** `8080` (must match `PORT`)
- **Image:** ECR URI from step 11
- **Health check:** `CMD-SHELL` curling `http://localhost:8080/actuator/health` (or use ALB health check only)

**Required environment variables:**

| Variable | Example / notes |
|----------|-----------------|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `PORT` | `8080` |
| `DATABASE_URL` | JDBC URL to RDS (private endpoint) |
| `DATABASE_USERNAME` | RDS master or app user |
| `DATABASE_PASSWORD` | From Secrets Manager |
| `JWT_SECRET` | From Secrets Manager (min 32 bytes) |
| `JWT_EXPIRATION_SECONDS` | `900` (optional; access token TTL) |
| `CORS_ALLOWED_ORIGINS` | `https://copelandos.app` (exact origin, no wildcards) |
| `OWNER_BOOTSTRAP_ENABLED` | `true` for first deploy only, then `false` |
| `OWNER_USERNAME` | Required when bootstrap enabled |
| `OWNER_EMAIL` | Required when bootstrap enabled |
| `OWNER_DISPLAY_NAME` | Required when bootstrap enabled |
| `OWNER_PASSWORD` | From Secrets Manager when bootstrap enabled |

Optional: `HSTS_ENABLED=true`, `HIKARI_MAX_POOL_SIZE=5`, rate-limit settings.

The application **fails fast** at startup if required production values are missing.

**Flyway** runs automatically on startup and applies migrations from `classpath:db/migration`.

### 14. Configure environment variables and secrets

In the task definition:

- Plain environment variables for non-secret config (`SPRING_PROFILES_ACTIVE`, `PORT`, `DATABASE_URL`, `CORS_ALLOWED_ORIGINS`, etc.)
- `secrets` entries referencing Secrets Manager ARNs for `DATABASE_PASSWORD`, `JWT_SECRET`, and `OWNER_PASSWORD`

Example secrets block shape (replace ARNs):

```json
"secrets": [
  { "name": "DATABASE_PASSWORD", "valueFrom": "arn:aws:secretsmanager:region:account:secret:copelandos/db-password" },
  { "name": "JWT_SECRET", "valueFrom": "arn:aws:secretsmanager:region:account:secret:copelandos/jwt-secret" }
]
```

### 15. Create an ECS service

- Cluster: `copelandos-beta`
- Task definition: from step 13
- Desired count: `1` (increase for HA after beta validation)
- Launch type: FARGATE
- Network: **private subnets**, security group `copelandos-ecs-sg`
- Load balancer: attach to ALB target group (step 16)

Enable **graceful deployment** (minimum healthy 100%, maximum 200%) so Spring Boot can shut down cleanly (`server.shutdown=graceful`, 30s timeout).

### 16. Create an Application Load Balancer

- Scheme: **internet-facing**
- Subnets: public subnets from step 2
- Security group: allow inbound 443 (HTTPS) from the internet; allow outbound to ECS tasks

Create a **target group**:

- Target type: IP (Fargate)
- Protocol: HTTP
- Port: 8080
- VPC: same as ECS tasks

### 17. Configure target group health check

| Setting | Value |
|---------|-------|
| Path | `/actuator/health` |
| Protocol | HTTP |
| Port | traffic port (8080) |
| Healthy threshold | 2 |
| Unhealthy threshold | 3 |
| Interval | 30 seconds |
| Success codes | 200 |

The health endpoint is **public** (no JWT). Only `health` and `info` actuator endpoints are exposed in production.

### 18. Configure HTTPS on the Application Load Balancer

- Create or import an ACM certificate for your API domain (e.g. `api.yourdomain.com`)
- Add an HTTPS listener (443) forwarding to the target group
- Optionally redirect HTTP (80) to HTTPS

The ALB terminates TLS. Containers receive HTTP with `X-Forwarded-Proto: https`. Spring Boot is configured with `server.forward-headers-strategy: framework` to honor forwarded headers without terminating TLS in the container.

### 19. Configure production frontend origin in CORS

Set `CORS_ALLOWED_ORIGINS` to your exact frontend URL:

```
https://copelandos.app
```

For additional environments (e.g. preview deployments), add each exact origin as a comma-separated list. Wildcards (`*`) are rejected in production.

Point the frontend API base URL at the production API (`https://api.copelandos.app`).

### 20. Deploy and verify the API

1. Update the ECS service to use the new task definition revision.
2. Wait for tasks to pass health checks.
3. Verify:

```bash
curl -s https://api.yourdomain.com/actuator/health
# Expected: {"status":"UP"}

curl -s -X POST https://api.yourdomain.com/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"your-owner","password":"your-password"}'
```

4. Confirm public GET endpoints work without JWT:

```bash
curl -s https://api.yourdomain.com/api/books
```

5. Confirm protected endpoints return 401 without a token.

---

## OWNER bootstrap deployment flow

1. **Initial deployment:** set `OWNER_BOOTSTRAP_ENABLED=true` and provide `OWNER_USERNAME`, `OWNER_EMAIL`, `OWNER_DISPLAY_NAME`, and `OWNER_PASSWORD` (via Secrets Manager).
2. **Confirm OWNER creation:** log in via `POST /api/auth/login` and verify OWNER access.
3. **Change password:** if `mustChangePassword` is set, call `POST /api/auth/change-password`.
4. **Disable bootstrap:** set `OWNER_BOOTSTRAP_ENABLED=false`.
5. **Redeploy** the ECS service with the updated task definition.

Bootstrap logs never include the OWNER username or password.

---

## Operational notes

### Stateless containers

- JWT authentication (no HTTP sessions)
- Refresh tokens stored in PostgreSQL (not local filesystem)
- Logs written to stdout/stderr (CloudWatch Logs via ECS log driver)
- No local file persistence required

### Database migrations

Flyway runs on every container start. New migrations apply automatically on deploy. Ensure only one task runs migrations during rolling deploys, or use a single desired count until migration strategy is validated.

### HikariCP defaults (production)

Conservative pool settings for a small RDS instance:

- `maximum-pool-size`: 5 (override with `HIKARI_MAX_POOL_SIZE`)
- `minimum-idle`: 1

### Scaling

For beta, a single Fargate task is sufficient. Increase `desiredCount` and consider RDS read replicas only after load testing.

### Related documentation

- [SECURITY.md](SECURITY.md) — HTTPS, JWT rotation, database hardening
- [.env.example](../.env.example) — environment variable names
- [README.md](../README.md) — local development and Docker Compose
