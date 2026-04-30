# Clean Code Architecture — Spring WebFlux

> A production-grade reactive API built on **Hexagonal (Ports & Adapters) Architecture**, fully aligned with Robert C. Martin's Clean Architecture principles. Zero framework leakage into the domain layer.

---

## Architecture Principles

### The Dependency Rule
> *"Source code dependencies must always point inward — never outward."*

Every layer depends only on layers closer to the center. The domain knows nothing about Spring, R2DBC, or HTTP.

```
┌─────────────────────────────────────────────────────────────┐
│              Adapters (in: HTTP / out: DB)                  │
│  ┌───────────────────────────────────────────────────────┐  │
│  │                 Use Cases (Application)               │  │
│  │  ┌─────────────────────────────────────────────────┐  │  │
│  │  │               Ports (Interfaces)                │  │  │
│  │  │  ┌───────────────────────────────────────────┐  │  │  │
│  │  │  │          Domain (Entities)                │  │  │  │
│  │  │  │   Pure Java · Zero Framework Dependency   │  │  │  │
│  │  │  └───────────────────────────────────────────┘  │  │  │
│  │  └─────────────────────────────────────────────────┘  │  │
│  └───────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

---

## Tech Stack

| Concern | Technology |
|---------|-----------|
| Runtime | Java 21 · Spring Boot 3.2 |
| Web | Spring WebFlux (reactive, non-blocking) |
| Security | Spring Security Reactive · JWT HS256 |
| Database | PostgreSQL · R2DBC (reactive driver) |
| Migrations | Liquibase |
| Validation | Jakarta Bean Validation · custom annotations |
| Build | Maven |

---

## Project Structure

```
src/main/java/com/clean/code/architecture/
│
├── CleanCodeArchitectureApplication.java
│
├── common/                              # Shared cross-cutting concerns
│   ├── enums/
│   │   ├── Role.java                    # ROLE_ADMIN · ROLE_MODERATOR · ROLE_USER · ROLE_GUEST
│   │   ├── UserStatus.java              # ACTIVE · LOCKED · DISABLED · DELETED
│   │   └── AuditAction.java             # All loggable security events
│   ├── exception/
│   │   ├── ErrorCode.java               # Centralized error code registry
│   │   ├── AppException.java            # Base domain exception
│   │   └── GlobalExceptionHandler.java  # Reactive @Order(-2) — never leaks stack traces
│   ├── filter/
│   │   ├── SecurityHeadersFilter.java   # CSP · HSTS · X-Frame-Options · Referrer-Policy
│   │   ├── RequestSanitizationFilter.java # XSS · SQLi · SSRF · path traversal detection
│   │   └── RateLimitFilter.java         # Token-bucket rate limiter (per-IP)
│   ├── response/
│   │   └── ApiResponse.java             # Unified { success, data, errorCode } envelope
│   └── validation/
│       ├── StrongPassword.java          # @StrongPassword — enforces complexity rules
│       └── SafeInput.java              # @SafeInput — blocks XSS in text fields
│
├── config/
│   ├── AppProperties.java              # Type-safe @ConfigurationProperties
│   ├── SecurityConfig.java             # Stateless JWT · CORS · route-level RBAC
│   └── R2dbcConfig.java               # Enum ↔ String converters for R2DBC
│
├── security/
│   ├── JwtService.java                 # Token generation · validation · claims
│   ├── JwtAuthenticationFilter.java    # Reactive filter: extract Bearer → SecurityContext
│   └── UserPrincipal.java             # Authenticated principal (@AuthenticationPrincipal)
│
└── module/
    │
    ├── user/                           # User bounded context
    │   ├── domain/
    │   │   └── User.java              # 🏛️ DOMAIN ENTITY — pure Java, zero framework
    │   ├── dto/
    │   │   └── UserDtos.java          # Request / Response data transfer objects
    │   ├── port/
    │   │   ├── in/                    # 🔌 INPUT PORTS (Use Case interfaces)
    │   │   │   ├── GetUserProfileUseCase.java
    │   │   │   ├── UpdateUserProfileUseCase.java
    │   │   │   ├── GetAllUsersUseCase.java
    │   │   │   ├── GetUserByIdUseCase.java
    │   │   │   ├── ChangeUserRoleUseCase.java
    │   │   │   ├── ChangeUserStatusUseCase.java
    │   │   │   └── DeleteUserUseCase.java
    │   │   └── out/                   # 🔌 OUTPUT PORTS (Repository interfaces)
    │   │       └── UserRepositoryPort.java
    │   ├── usecase/                   # ⚙️ USE CASE IMPLEMENTATIONS
    │   │   ├── GetUserProfileUseCaseImpl.java
    │   │   ├── UpdateUserProfileUseCaseImpl.java
    │   │   ├── GetAllUsersUseCaseImpl.java
    │   │   ├── GetUserByIdUseCaseImpl.java
    │   │   ├── ChangeUserRoleUseCaseImpl.java
    │   │   ├── ChangeUserStatusUseCaseImpl.java
    │   │   └── DeleteUserUseCaseImpl.java
    │   └── adapter/
    │       ├── in/web/                # 🌐 HTTP ADAPTERS (Controllers)
    │       │   ├── UserController.java
    │       │   └── AdminUserController.java
    │       └── out/persistence/       # 🗄️ PERSISTENCE ADAPTERS
    │           ├── UserEntity.java            # R2DBC @Table entity
    │           ├── UserR2dbcRepository.java   # Spring Data interface
    │           ├── UserEntityMapper.java      # Domain ↔ Entity mapper
    │           └── UserRepositoryAdapter.java # implements UserRepositoryPort + AuthUserQueryPort
    │
    ├── auth/                          # Authentication bounded context
    │   ├── domain/
    │   │   └── RefreshToken.java      # 🏛️ DOMAIN ENTITY — pure Java
    │   ├── dto/
    │   │   └── AuthDtos.java
    │   ├── port/
    │   │   ├── in/
    │   │   │   ├── LoginUseCase.java
    │   │   │   ├── RegisterUseCase.java
    │   │   │   ├── RefreshTokenUseCase.java
    │   │   │   ├── LogoutUseCase.java
    │   │   │   └── LogoutAllDevicesUseCase.java
    │   │   └── out/
    │   │       ├── AuthUserQueryPort.java           # Auth's view of User persistence
    │   │       └── RefreshTokenRepositoryPort.java
    │   ├── usecase/
    │   │   ├── LoginUseCaseImpl.java
    │   │   ├── RegisterUseCaseImpl.java
    │   │   ├── RefreshTokenUseCaseImpl.java
    │   │   └── LogoutUseCaseImpl.java  (handles both Logout + LogoutAllDevices)
    │   ├── adapter/
    │   │   ├── in/web/
    │   │   │   └── AuthController.java
    │   │   └── out/persistence/
    │   │       ├── RefreshTokenEntity.java
    │   │       ├── RefreshTokenR2dbcRepository.java
    │   │       ├── RefreshTokenEntityMapper.java
    │   │       └── RefreshTokenRepositoryAdapter.java
    │   └── scheduler/
    │       └── TokenCleanupScheduler.java  # Hourly cleanup of expired tokens
    │
    └── audit/                         # Audit bounded context
        ├── port/
        │   ├── in/
        │   │   └── LogAuditEventUseCase.java
        │   └── out/
        │       └── AuditRepositoryPort.java
        ├── usecase/
        │   └── LogAuditEventUseCaseImpl.java
        └── adapter/out/persistence/
            └── AuditRepositoryAdapter.java
```

---

## Layer Responsibilities

### 1. Domain (`domain/`)
- Pure Java objects — **no Spring, no R2DBC, no JPA**
- Owns all business invariants (account locking, login tracking, token validity)
- Completely testable without any container or database

### 2. Port IN (`port/in/`)
- One interface per use case — explicit, discoverable API surface
- Implemented by use case classes
- Called by HTTP adapters (controllers)

### 3. Port OUT (`port/out/`)
- Interfaces that use cases depend on for external operations (DB, mail, cache)
- Implemented by infrastructure adapters
- Enables full mock-based unit testing of use cases

### 4. Use Case (`usecase/`)
- One class per use case — single responsibility
- Depends only on Port OUT interfaces (never on Spring Data or R2DBC directly)
- Contains all application business logic (orchestration, validation, audit)

### 5. Adapter IN — `adapter/in/web/`
- Spring `@RestController` classes
- Thin layer: parse request → call use case → wrap response
- Zero business logic

### 6. Adapter OUT — `adapter/out/persistence/`
- Spring Data `R2dbcRepository` interfaces (operate on `*Entity` classes)
- `*RepositoryAdapter` classes implement Port OUT interfaces
- `*EntityMapper` classes translate between domain objects and DB entities

---

## API Reference

### Auth Endpoints (public)
| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/v1/auth/login` | Authenticate with email + password |
| `POST` | `/api/v1/auth/register` | Create a new account |
| `POST` | `/api/v1/auth/refresh` | Rotate refresh token |
| `POST` | `/api/v1/auth/logout` | Revoke current session |
| `POST` | `/api/v1/auth/logout-all` | Revoke all sessions |

### User Endpoints (authenticated)
| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/v1/users/me` | Get own profile |
| `PATCH` | `/api/v1/users/me` | Update own profile |

### Admin Endpoints (`ROLE_ADMIN` only)
| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/v1/admin/users` | Paginated user list |
| `GET` | `/api/v1/admin/users/{id}` | Get user by ID |
| `PATCH` | `/api/v1/admin/users/{id}/role` | Change user role |
| `PATCH` | `/api/v1/admin/users/{id}/status` | Change user status |
| `DELETE` | `/api/v1/admin/users/{id}` | Soft-delete user |

---

## Security Defenses

| Attack Vector | Defense Mechanism |
|--------------|------------------|
| SQL Injection | R2DBC parameterized queries + `RequestSanitizationFilter` regex detection |
| XSS | `@SafeInput` validator + OWASP Encoder + Content-Security-Policy header |
| Brute Force | Account lock after 5 failures + `RateLimitFilter` (5 login attempts / 60s per IP) |
| JWT Tampering | HS256 signed tokens; `type` claim distinguishes ACCESS from REFRESH |
| Token Replay | Refresh token rotation — old token revoked on each use; SHA-256 hashed in DB |
| Clickjacking | `X-Frame-Options: DENY` + `frame-ancestors 'none'` in CSP |
| MIME Sniffing | `X-Content-Type-Options: nosniff` |
| Downgrade Attack | `Strict-Transport-Security` with `includeSubDomains; preload` |
| SSRF | Internal IP range detection in query parameters |
| Path Traversal | `../` and all URL-encoded variants blocked at filter level |
| Command Injection | Shell metacharacter pattern detection |
| Null Byte Injection | `%00` / `\x00` blocked globally |
| Privilege Escalation | Defense-in-depth: `SecurityConfig` route rules + `@PreAuthorize` on each controller |
| Info Leakage | Stack traces never serialized; `Server` and `X-Powered-By` headers stripped |
| DoS (large payloads) | URL (2KB), header (8KB), and query param (1KB) length limits enforced |
| Session Fixation | Stateless JWT — no server-side session state |

---

## Quick Start

### Requirements
- Java 21+
- Maven 3.8+
- Docker (for PostgreSQL)

### 1 — Start Database
```bash
docker-compose up -d
```

### 2 — Build
```bash
mvn clean package -DskipTests
```

### 3 — Run
```bash
mvn spring-boot:run
```

Liquibase runs migrations automatically on startup, including seeding the default admin.

App available at: **http://localhost:8080**

---

## Default Admin
```
Email:    admin@example.com
Password: Admin@1234
```
> ⚠️ Change immediately in production. Set `JWT_SECRET` to a random 64-character string.

---

## Environment Variables

| Variable | Default | Notes |
|----------|---------|-------|
| `DB_USERNAME` | `postgres` | PostgreSQL user |
| `DB_PASSWORD` | `postgres` | PostgreSQL password |
| `JWT_SECRET` | (built-in) | **Must be changed in production** — min 32 chars |
| `SERVER_PORT` | `8080` | HTTP port |

---

## Example Requests

**Login**
```bash
curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"Admin@1234"}' | jq
```

**Register**
```bash
curl -s -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"johndoe","email":"john@example.com","password":"MyPass@123"}' | jq
```

**Get profile**
```bash
curl -s http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer <access_token>" | jq
```

**Admin: list users**
```bash
curl -s "http://localhost:8080/api/v1/admin/users?page=0&size=10" \
  -H "Authorization: Bearer <admin_token>" | jq
```

---

## Roles

| Role | Authority Level | Access |
|------|----------------|--------|
| `ROLE_ADMIN` | 100 | Full access including user management |
| `ROLE_MODERATOR` | 50 | Moderate-level endpoints |
| `ROLE_USER` | 10 | Own profile only |
| `ROLE_GUEST` | 1 | Read-only public resources |
