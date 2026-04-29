# Secure Reactive API

> Production-grade Spring Boot WebFlux project with Clean Architecture, multi-role JWT security, and full cyber-attack protection.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Runtime | Java 21, Spring Boot 3.2 |
| Web | Spring WebFlux (reactive, non-blocking) |
| Security | Spring Security Reactive + JWT (HS256) |
| Database | PostgreSQL + R2DBC (reactive) |
| Migrations | Liquibase |
| Validation | Jakarta Bean Validation + Custom |
| Build | Maven |

---

## Project Structure

```
src/main/java/com/clean/code/architecture/
│
├── CleanCodeArchitectureApplication.java
│
├── config/                          # Spring config beans
│   ├── AppProperties.java           # Type-safe @ConfigurationProperties
│   ├── SecurityConfig.java          # WebFlux security chain + CORS
│   └── R2dbcConfig.java             # Enum converters for R2DBC
│
├── security/                        # JWT + Auth layer
│   ├── JwtService.java              # Token generation & validation
│   ├── JwtAuthenticationFilter.java # Reactive filter: extract & verify JWT
│   └── UserPrincipal.java           # Authenticated user in SecurityContext
│
├── common/
│   ├── enums/
│   │   ├── Role.java                # ROLE_ADMIN, ROLE_MODERATOR, ROLE_USER, ROLE_GUEST
│   │   ├── UserStatus.java          # ACTIVE, LOCKED, DISABLED, DELETED
│   │   └── AuditAction.java         # All loggable security events
│   ├── exception/
│   │   ├── ErrorCode.java           # Centralized error code registry
│   │   ├── AppException.java        # Base domain exception
│   │   └── GlobalExceptionHandler.java  # Reactive @Order(-2) handler
│   ├── filter/
│   │   ├── SecurityHeadersFilter.java   # OWASP headers (CSP, HSTS, etc.)
│   │   ├── RequestSanitizationFilter.java # XSS, SQLi, path traversal detection
│   │   └── RateLimitFilter.java         # Token-bucket rate limiter
│   ├── validation/
│   │   ├── StrongPassword.java      # @StrongPassword custom annotation
│   │   └── SafeInput.java           # @SafeInput XSS-safe text validator
│   └── response/
│       └── ApiResponse.java         # Unified API envelope { success, data, errorCode }
│
└── module/
    ├── auth/
    │   ├── controller/AuthController.java    # login, register, refresh, logout
    │   ├── service/AuthService.java          # Interface
    │   ├── service/impl/AuthServiceImpl.java # Reactive implementation
    │   ├── dto/AuthDtos.java                 # Request/Response DTOs
    │   ├── entity/RefreshToken.java          # Refresh token R2DBC entity
    │   ├── repository/RefreshTokenRepository.java
    │   └── TokenCleanupScheduler.java        # Hourly cleanup job
    ├── user/
    │   ├── controller/UserController.java    # /me endpoints
    │   ├── service/UserService.java          # Interface
    │   ├── service/impl/UserServiceImpl.java
    │   ├── dto/UserDtos.java
    │   ├── entity/User.java                  # R2DBC entity with domain logic
    │   └── repository/UserRepository.java
    ├── admin/
    │   └── controller/AdminController.java   # Admin-only user management
    └── audit/
        └── AuditService.java                 # Async security event logging
```

---

## API Endpoints

### Auth (public)
```
POST /api/v1/auth/login          Login with email/password
POST /api/v1/auth/register       Register new account
POST /api/v1/auth/refresh        Rotate tokens
POST /api/v1/auth/logout         Revoke current session  [AUTH]
POST /api/v1/auth/logout-all     Revoke all sessions     [AUTH]
```

### User (authenticated)
```
GET  /api/v1/users/me            Get own profile         [AUTH]
PATCH /api/v1/users/me           Update own profile      [AUTH]
```

### Admin (ROLE_ADMIN only)
```
GET    /api/v1/admin/users              List all users   [ADMIN]
GET    /api/v1/admin/users/{id}         Get user         [ADMIN]
PATCH  /api/v1/admin/users/{id}/role    Change role      [ADMIN]
PATCH  /api/v1/admin/users/{id}/status  Change status    [ADMIN]
DELETE /api/v1/admin/users/{id}         Soft delete      [ADMIN]
```

---

## Security Defenses

| Attack | Defense |
|--------|---------|
| **SQL Injection** | R2DBC parameterized queries + regex detection filter |
| **XSS** | OWASP Encoder validation + CSP headers + SafeInput validator |
| **Brute Force** | Account lockout after 5 failures + rate limit on /login |
| **JWT Tampering** | HS256 signed, expiry checked, access/refresh types separated |
| **Token Replay** | Refresh token rotation + SHA-256 hashed storage |
| **Clickjacking** | X-Frame-Options: DENY + frame-ancestors 'none' in CSP |
| **MIME Sniffing** | X-Content-Type-Options: nosniff |
| **Downgrade** | HSTS: max-age=31536000; includeSubDomains |
| **SSRF** | Internal IP regex detection in request params |
| **Path Traversal** | `../` and URL-encoded variants blocked at filter |
| **Command Injection** | Shell metacharacter detection |
| **Null Byte Injection** | `%00` / `\x00` blocked in all inputs |
| **Privilege Escalation** | Defense-in-depth: SecurityConfig + @PreAuthorize |
| **Info Leakage** | Stack traces never returned; Server/X-Powered-By headers removed |
| **DoS via large payloads** | URL, header, and query param length limits |
| **Session Fixation** | Stateless JWT — no sessions |
| **CSRF** | Not applicable (stateless JWT in Authorization header) |

---

## Quick Start

### Prerequisites
- Java 21+
- PostgreSQL running on localhost:5432

### 1. Create database
```sql
CREATE DATABASE securedb;
```

### 2. Set environment variables
```bash
export DB_USERNAME=postgres
export DB_PASSWORD=yourpassword
export JWT_SECRET=your-very-long-secret-key-at-least-32-characters
```

### 3. Run
```bash
./mvnw spring-boot:run
```
Liquibase auto-runs migrations on startup, including seeding the admin user.

### Default Admin Credentials
```
email:    admin@example.com
password: Admin@1234
```
**Change these immediately in production.**

---

## Login Example

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"Admin@1234"}'
```

Response:
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJ...",
    "refreshToken": "eyJ...",
    "accessTokenExpiresIn": 900,
    "tokenType": "Bearer",
    "user": { "id": "...", "username": "admin", "role": "ROLE_ADMIN" }
  }
}
```

---

## Roles

| Role | Access |
|------|--------|
| `ROLE_ADMIN` | Everything — user management, role changes |
| `ROLE_MODERATOR` | `/api/v1/moderate/**` and user endpoints |
| `ROLE_USER` | Own profile only |
| `ROLE_GUEST` | Read-only public resources |
