# How to Run

## Requirements
- Java 21+
- Maven 3.8+
- Docker (for PostgreSQL) OR PostgreSQL 15+ installed locally

---

## Step 1 — Start PostgreSQL

### Option A: Docker (recommended)
```bash
docker-compose up -d
```

### Option B: Local PostgreSQL
```sql
CREATE DATABASE securedb;
```

---

## Step 2 — Build
```bash
mvn clean package -DskipTests
```

---

## Step 3 — Run
```bash
mvn spring-boot:run
```

Or with the JAR:
```bash
java -jar target/com-clean-code-architecture-1.0.0.jar
```

The app starts on **http://localhost:8080**  
Liquibase runs migrations automatically, including seeding the admin user.

---

## Default Admin Credentials
```
email:    admin@example.com
password: Admin@1234
```
> Change these immediately in production!

---

## Test the API

### Login as Admin
```bash
curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"Admin@1234"}' | jq
```

### Register a new user
```bash
curl -s -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"johndoe","email":"john@example.com","password":"MyPass@123"}' | jq
```

### Get your profile (replace TOKEN)
```bash
curl -s http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer TOKEN" | jq
```

### Admin: list all users
```bash
curl -s http://localhost:8080/api/v1/admin/users \
  -H "Authorization: Bearer ADMIN_TOKEN" | jq
```

### Logout
```bash
curl -s -X POST http://localhost:8080/api/v1/auth/logout \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"YOUR_REFRESH_TOKEN"}' | jq
```

---

## Environment Variables (optional override)

| Variable | Default | Description |
|----------|---------|-------------|
| `DB_USERNAME` | postgres | PostgreSQL username |
| `DB_PASSWORD` | postgres | PostgreSQL password |
| `JWT_SECRET` | (built-in) | JWT signing secret — change in production! |
| `SERVER_PORT` | 8080 | HTTP port |
