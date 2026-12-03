# Local Development Setup

## Prerequisites

| Tool | Version | Check |
|------|---------|-------|
| Java | 21 | `java -version` |
| Maven | 3.9+ | `mvn -version` |
| Docker | any | `docker --version` |
| Node.js | 18+ | `node --version` |

---

## Step 1 — Start Infrastructure (Docker)

Run each container once. If already created, use `docker start <name>`.

```bash
# PostgreSQL for profile-service (port 5432)
docker run -d --name postgres-profile \
  -e POSTGRES_DB=profile_db \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres123 \
  -p 5432:5432 postgres:15-alpine

# PostgreSQL for provisioning-service (port 5433)
docker run -d --name postgres-provision \
  -e POSTGRES_DB=provision_db \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres123 \
  -p 5433:5432 postgres:15-alpine

# MongoDB for checklist-service (port 27017)
docker run -d --name mongo-checklist \
  -p 27017:27017 mongo:7

# MongoDB for notification-service (port 27018)
docker run -d --name mongo-notification \
  -p 27018:27017 mongo:7

# RabbitMQ with management UI (port 5672, UI at 15672)
docker run -d --name rabbitmq \
  -e RABBITMQ_DEFAULT_USER=admin \
  -e RABBITMQ_DEFAULT_PASS=admin123 \
  -p 5672:5672 -p 15672:15672 \
  rabbitmq:3-management-alpine
```

Verify all 5 are running:
```bash
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
```

---

## Step 2 — Start API Gateway (nginx)

```bash
docker run -d --name api-gateway \
  -p 80:80 \
  -v $(pwd)/api-gateway/nginx-local.conf:/etc/nginx/nginx.conf:ro \
  nginx:alpine
```

> Uses `nginx-local.conf` which routes to `host.docker.internal` — works on Mac/Windows.
> On Linux replace `host.docker.internal` with `172.17.0.1` in that file.

---

## Step 3 — Start Backend Services

Open a **separate terminal tab** for each service. Each service watches its own logs there.

### mini-ldap-service (port 3005) — start this first
```bash
cd mini-ldap-service
mvn spring-boot:run
```

### profile-service (port 3001)
```bash
cd profile-service
mvn spring-boot:run
```

### checklist-service (port 3002)
```bash
cd checklist-service
mvn spring-boot:run
```

### provisioning-service (port 3003)
```bash
cd provisioning-service
mvn spring-boot:run
```

### notification-service (port 3004)
```bash
cd notification-service
export MONGO_URI=mongodb://localhost:27018/notification_db
export GMAIL_USER=vamshiappconfigure@gmail.com
export "GMAIL_APP_PASSWORD=your-16-char-app-password"
export HR_EMAIL=kallemvamshikrishna28@gmail.com
export IT_EMAIL=21r01a0593@cmritonline.ac.in
mvn spring-boot:run
```

> All other services use their default values from `application.yml` and need no extra env vars for local dev.

---

## Step 4 — Start Frontend

```bash
cd frontend
npm install        # first time only
npm run dev
```

Frontend runs at **http://localhost:5173** (proxied through nginx on port 80 via Vite config).

---

## Step 5 — Verify Everything Is Up

```bash
curl http://localhost:3001/health   # profile-service
curl http://localhost:3002/health   # checklist-service
curl http://localhost:3003/health   # provisioning-service
curl http://localhost:3004/health   # notification-service
curl http://localhost:3005/health   # mini-ldap-service
```

All should return `{"status":"UP"}` or similar.

RabbitMQ management UI: http://localhost:15672 (admin / admin123)

---

## Step 6 — Happy Path Test

1. Open http://localhost:5173
2. **HR Admin** → Add Employee (name, email, department=Engineering, start date, assign manager)
3. **New Joiner** → enter the employee's email → complete checklist tasks
4. **Manager** → enter manager's email → view team, set 30/60/90 day goals
5. **IT Admin** → check My Tasks (mark IT tasks done) → Provisioning (all tools PROVISIONED)

---

## Stopping Everything

```bash
# Stop services: Ctrl+C in each terminal tab

# Stop Docker containers
docker stop api-gateway postgres-profile postgres-provision \
            mongo-checklist mongo-notification rabbitmq

# To remove containers entirely (data is lost)
docker rm api-gateway postgres-profile postgres-provision \
          mongo-checklist mongo-notification rabbitmq
```

---

## Port Reference

| Service | Port |
|---------|------|
| Frontend (Vite) | 5173 |
| API Gateway (nginx) | 80 |
| profile-service | 3001 |
| checklist-service | 3002 |
| provisioning-service | 3003 |
| notification-service | 3004 |
| mini-ldap-service | 3005 |
| PostgreSQL (profile) | 5432 |
| PostgreSQL (provision) | 5433 |
| MongoDB (checklist) | 27017 |
| MongoDB (notification) | 27018 |
| RabbitMQ AMQP | 5672 |
| RabbitMQ UI | 15672 |
