# FlowOps — State Machine Driven Approval Workflow Engine

FlowOps is a production-grade, multi-tenant SaaS backend for managing approval-based business processes. It models workflows as state machines — every transition is validated, every action is audited, and every endpoint is role-protected.

**Typical use cases:** Leave approvals, expense requests, purchase orders, contract sign-offs, or any process that requires a defined sequence of approvals.

---

## Table of Contents

- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [How It Works](#how-it-works)
- [Workflow State Machine](#workflow-state-machine)
- [User Roles & Permissions](#user-roles--permissions)
- [Multi-Tenancy](#multi-tenancy)
- [Getting Started](#getting-started)
  - [Option 1 — Docker (Recommended)](#option-1--docker-recommended)
  - [Option 2 — Local Development](#option-2--local-development)
- [Environment Variables](#environment-variables)
- [API Reference](#api-reference)
- [Authentication Flow](#authentication-flow)
- [Database Schema](#database-schema)
- [Frontend Pages](#frontend-pages)
- [Running Tests](#running-tests)
- [Common Workflows (Step-by-Step)](#common-workflows-step-by-step)

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.2 |
| Security | Spring Security + JWT |
| Persistence | Spring Data JPA + PostgreSQL 16 |
| State Machine | Spring State Machine 4 |
| Migrations | Flyway |
| API Docs | SpringDoc OpenAPI / Swagger UI |
| Build | Maven |
| Containerization | Docker + Docker Compose |
| Utilities | Lombok |
| Frontend | Next.js 15 + TypeScript + Tailwind CSS |

---

## Project Structure

```
flowOps-java/
│
├── backend/                                  # Spring Boot application
│   ├── src/main/java/com/flowops/
│   │   ├── FlowOpsApplication.java           # Entry point
│   │   │
│   │   ├── config/
│   │   │   ├── StateMachineConfig.java       # State machine states & transitions
│   │   │   ├── SecurityConfig.java           # RBAC, JWT filter, route rules
│   │   │   └── OpenApiConfig.java            # Swagger/OpenAPI setup
│   │   │
│   │   ├── domain/
│   │   │   ├── entity/                       # JPA entities (tables)
│   │   │   │   ├── User.java
│   │   │   │   ├── Workflow.java
│   │   │   │   ├── WorkflowInstance.java
│   │   │   │   ├── WorkflowAction.java
│   │   │   │   ├── AuditLog.java
│   │   │   │   ├── Notification.java
│   │   │   │   └── RefreshToken.java
│   │   │   ├── enums/
│   │   │   │   ├── WorkflowState.java        # DRAFT, PENDING, MANAGER_APPROVED…
│   │   │   │   ├── WorkflowEvent.java        # SUBMIT, MANAGER_APPROVE, REJECT…
│   │   │   │   ├── Role.java                 # ADMIN, MANAGER, EMPLOYEE
│   │   │   │   └── InstanceStatus.java       # ACTIVE, COMPLETED, REJECTED
│   │   │   └── repository/                   # Spring Data JPA repositories
│   │   │       ├── UserRepository.java
│   │   │       ├── WorkflowRepository.java
│   │   │       ├── WorkflowInstanceRepository.java
│   │   │       ├── WorkflowActionRepository.java
│   │   │       ├── AuditLogRepository.java
│   │   │       ├── NotificationRepository.java
│   │   │       └── RefreshTokenRepository.java
│   │   │
│   │   ├── dto/
│   │   │   ├── request/                      # Validated inbound request bodies
│   │   │   │   ├── AuthRequests.java
│   │   │   │   ├── UserRequests.java
│   │   │   │   └── WorkflowRequests.java
│   │   │   └── response/                     # Outbound response shapes
│   │   │       └── Responses.java
│   │   │
│   │   ├── security/
│   │   │   ├── JwtService.java               # Token generation & validation
│   │   │   ├── JwtAuthFilter.java            # Bearer token extraction per request
│   │   │   ├── UserPrincipal.java            # Authenticated user context (id, tenantId, role)
│   │   │   └── UserDetailsServiceImpl.java   # Loads user from DB by email
│   │   │
│   │   ├── service/
│   │   │   ├── AuthService.java              # Register, login, refresh token
│   │   │   ├── UserService.java              # CRUD users, assign roles
│   │   │   ├── WorkflowService.java          # Create & query workflow templates
│   │   │   ├── WorkflowInstanceService.java  # Drive state machine transitions
│   │   │   ├── AuditService.java             # Record & query all audit events
│   │   │   └── NotificationService.java      # Create, list, mark-read notifications
│   │   │
│   │   ├── controller/
│   │   │   ├── AuthController.java
│   │   │   ├── UserController.java
│   │   │   ├── WorkflowController.java
│   │   │   ├── WorkflowInstanceController.java
│   │   │   ├── AuditController.java
│   │   │   └── NotificationController.java
│   │   │
│   │   └── exception/
│   │       ├── GlobalExceptionHandler.java   # @ControllerAdvice, structured JSON errors
│   │       ├── ResourceNotFoundException.java
│   │       ├── InvalidTransitionException.java
│   │       └── ConflictException.java
│   │
│   ├── src/main/resources/
│   │   ├── application.yml                   # All app configuration
│   │   └── db/migration/
│   │       └── V1__init_schema.sql           # Flyway schema migration
│   │
│   ├── src/test/java/com/flowops/service/
│   │   ├── AuthServiceTest.java
│   │   ├── WorkflowServiceTest.java
│   │   └── NotificationServiceTest.java
│   │
│   ├── Dockerfile                            # Multi-stage Docker build
│   └── pom.xml                               # Maven dependencies
│
├── frontend/                                 # Next.js 15 dashboard
│   ├── src/
│   │   ├── app/                              # App Router pages
│   │   │   ├── page.tsx                      # Login page
│   │   │   ├── dashboard/page.tsx            # Overview with stat cards
│   │   │   ├── workflows/page.tsx            # Workflow templates
│   │   │   ├── instances/page.tsx            # Approve/reject/complete instances
│   │   │   ├── audit/page.tsx                # Full audit log table
│   │   │   ├── notifications/page.tsx        # Notification center
│   │   │   ├── users/page.tsx                # User list + role management
│   │   │   └── settings/page.tsx             # App settings panel
│   │   │
│   │   ├── components/
│   │   │   ├── layout/
│   │   │   │   ├── AppShell.tsx              # Main authenticated wrapper
│   │   │   │   ├── Sidebar.tsx               # Navigation sidebar
│   │   │   │   └── TopBar.tsx                # Page header bar
│   │   │   └── ui/
│   │   │       ├── Button.tsx
│   │   │       ├── Card.tsx
│   │   │       ├── Input.tsx
│   │   │       ├── Badge.tsx
│   │   │       └── Table.tsx
│   │   │
│   │   ├── lib/
│   │   │   ├── api.ts                        # Typed API client (all endpoints)
│   │   │   └── utils.ts                      # cn(), formatDate(), stateColor()
│   │   │
│   │   └── types/index.ts                    # All TypeScript domain types
│   │
│   ├── tailwind.config.ts
│   ├── next.config.mjs                       # Proxy /api/* → localhost:8080
│   └── package.json
│
└── docker-compose.yml                        # Postgres + App services
```

---

## How It Works

1. An **EMPLOYEE** registers and logs in — receives a JWT access token and a refresh token.
2. The EMPLOYEE creates a **Workflow Instance** from an existing workflow template.
3. Starting an instance automatically fires the `SUBMIT` event, moving state from `DRAFT` → `PENDING`.
4. A **MANAGER** approves the pending instance (`MANAGER_APPROVE`), moving it to `MANAGER_APPROVED`.
5. A second approval (`HR_APPROVE`) moves it to `HR_APPROVED`.
6. A final `COMPLETE` event closes the instance as `COMPLETED`.
7. At any `PENDING` or `MANAGER_APPROVED` stage, a MANAGER can `REJECT` the instance.
8. Every state transition writes a **WorkflowAction** record, an **AuditLog** entry, and fires a **Notification** to the initiator.

---

## Workflow State Machine

```
                    ┌─────────┐
                    │  DRAFT  │  ← initial state (on instance creation)
                    └────┬────┘
                         │ SUBMIT
                         ▼
                    ┌─────────┐
               ┌────│ PENDING │────┐
               │    └────┬────┘    │
               │         │         │ REJECT
               │  MANAGER│_APPROVE │
               │         ▼         ▼
               │  ┌──────────────┐  ┌──────────┐
               │  │MANAGER_APPRO │  │ REJECTED │ ← terminal
               │  └──────┬───────┘  └──────────┘
               │         │         ▲
               │  HR_APPROVE       │ REJECT
               │         ▼         │
               │  ┌─────────────┐──┘
               │  │ HR_APPROVED │
               │  └──────┬──────┘
               │         │ COMPLETE
               │         ▼
               │  ┌───────────┐
               └─►│ COMPLETED │ ← terminal
                  └───────────┘
```

| Event | From State | To State | Who Can Trigger |
|---|---|---|---|
| `SUBMIT` | `DRAFT` | `PENDING` | Auto on instance start |
| `MANAGER_APPROVE` | `PENDING` | `MANAGER_APPROVED` | MANAGER, ADMIN |
| `HR_APPROVE` | `MANAGER_APPROVED` | `HR_APPROVED` | MANAGER, ADMIN |
| `COMPLETE` | `HR_APPROVED` | `COMPLETED` | MANAGER, ADMIN |
| `REJECT` | `PENDING` | `REJECTED` | MANAGER, ADMIN |
| `REJECT` | `MANAGER_APPROVED` | `REJECTED` | MANAGER, ADMIN |

Attempting an invalid transition (e.g. `COMPLETE` from `PENDING`) returns:

```json
{
  "timestamp": "2024-01-01T10:00:00Z",
  "status": 422,
  "error": "Unprocessable Entity",
  "message": "Event COMPLETE is not valid from state PENDING"
}
```

---

## User Roles & Permissions

| Endpoint | EMPLOYEE | MANAGER | ADMIN |
|---|---|---|---|
| `POST /auth/register` | ✅ | ✅ | ✅ |
| `POST /auth/login` | ✅ | ✅ | ✅ |
| `GET /workflows` | ✅ | ✅ | ✅ |
| `POST /workflows` | ✅ | ✅ | ✅ |
| `POST /instances/start` | ✅ | ✅ | ✅ |
| `POST /instances/{id}/approve` | ❌ | ✅ | ✅ |
| `POST /instances/{id}/reject` | ❌ | ✅ | ✅ |
| `POST /instances/{id}/complete` | ❌ | ✅ | ✅ |
| `GET /users` | ❌ | ❌ | ✅ |
| `PATCH /users/role` | ❌ | ❌ | ✅ |
| `GET /audit` | ✅ | ✅ | ✅ |
| `GET /notifications` | ✅ | ✅ | ✅ |

---

## Multi-Tenancy

Every core entity (`User`, `Workflow`, `AuditLog`, `Notification`) carries a `tenantId` (UUID). All repository queries filter by `tenantId` extracted from the authenticated user's JWT claims. A user from Tenant A can never read, write, or affect data belonging to Tenant B — even if they know the UUID.

To run multiple organizations: register users with different `tenantId` values. Each tenant is fully isolated.

---

## Getting Started

### Prerequisites

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) (for Option 1)
- Java 21 + Maven 3.9+ (for Option 2 backend)
- Node.js 20+ (for Option 2 frontend)
- PostgreSQL 16 (for Option 2 backend without Docker)

---

### Option 1 — Docker (Recommended)

The fastest way to run the full stack. Starts PostgreSQL and the Spring Boot app together.

```bash
# Clone the repo
git clone <repo-url>
cd flowOps-java

# Build and start all services
docker-compose up --build
```

Services started:

| Service | URL |
|---|---|
| Spring Boot API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| PostgreSQL | localhost:5432 |

To stop:

```bash
docker-compose down
```

To stop and remove all data volumes:

```bash
docker-compose down -v
```

---

### Option 2 — Local Development

#### Step 1 — Start PostgreSQL

```bash
# Using Docker for just the database
docker run --name flowops-pg \
  -e POSTGRES_DB=flowops \
  -e POSTGRES_USER=flowops \
  -e POSTGRES_PASSWORD=flowops \
  -p 5432:5432 \
  -d postgres:16-alpine
```

Or configure an existing local PostgreSQL instance with:

```
Database: flowops
Username: flowops
Password: flowops
Port:     5432
```

#### Step 2 — Run the Backend

```bash
cd backend
mvn spring-boot:run
```

Flyway will automatically run `V1__init_schema.sql` on first start and create all tables.

#### Step 3 — Run the Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend runs at http://localhost:3000 and proxies all `/api/*` calls to `http://localhost:8080`.

---

## Environment Variables

The backend reads from `application.yml`. You can override any property via environment variables.

| Property | Env Variable Override | Default | Description |
|---|---|---|---|
| `spring.datasource.url` | `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/flowops` | PostgreSQL JDBC URL |
| `spring.datasource.username` | `SPRING_DATASOURCE_USERNAME` | `flowops` | DB username |
| `spring.datasource.password` | `SPRING_DATASOURCE_PASSWORD` | `flowops` | DB password |
| `app.jwt.secret` | `APP_JWT_SECRET` | *(set in yml)* | HMAC-SHA secret key (min 32 chars) |
| `app.jwt.expiry-ms` | `APP_JWT_EXPIRY_MS` | `3600000` | Access token TTL (1 hour) |
| `app.refresh-token.expiry-ms` | `APP_REFRESH_TOKEN_EXPIRY_MS` | `604800000` | Refresh token TTL (7 days) |
| `server.port` | `SERVER_PORT` | `8080` | HTTP port |

> **Important for production:** Replace the JWT secret in `application.yml` with a strong random string of at least 256 bits.

---

## API Reference

The full interactive API is available at **http://localhost:8080/swagger-ui.html** once the app is running.

### Authentication

```
POST /auth/register     Register a new user
POST /auth/login        Login and receive token pair
POST /auth/refresh      Exchange refresh token for new access token
```

**Register body:**
```json
{
  "tenantId": "550e8400-e29b-41d4-a716-446655440000",
  "firstName": "Jane",
  "lastName": "Doe",
  "email": "jane@acme.com",
  "password": "securepass",
  "role": "EMPLOYEE"
}
```

**Login response:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "d290f1ee-6c54-4b01-90e6-d701748f0851"
}
```

All subsequent requests require the header:
```
Authorization: Bearer <accessToken>
```

### Workflows

```
GET  /workflows          List all workflows for your tenant
POST /workflows          Create a new workflow template
GET  /workflows/{id}     Get workflow by ID
```

### Workflow Instances

```
POST /instances/start          Start a new instance (auto-submits to PENDING)
GET  /instances                List all instances for your tenant
POST /instances/{id}/approve   Approve — moves PENDING→MANAGER_APPROVED or MANAGER_APPROVED→HR_APPROVED
POST /instances/{id}/reject    Reject — moves to REJECTED
POST /instances/{id}/complete  Complete — moves HR_APPROVED→COMPLETED
```

### Users (ADMIN only)

```
GET   /users           List all users in tenant
PATCH /users/role      Assign a new role to a user
```

### Audit Logs

```
GET /audit    Full audit history for your tenant (newest first)
```

### Notifications

```
GET   /notifications          List notifications for the current user
PATCH /notifications/{id}/read  Mark a notification as read
```

### Error Response Format

All errors return the same structured JSON:

```json
{
  "timestamp": "2024-01-15T09:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "email: must be a well-formed email address"
}
```

---

## Authentication Flow

```
1. POST /auth/register  →  returns { accessToken, refreshToken }
2. Store both tokens client-side (localStorage or secure cookie)
3. Attach accessToken as Bearer header on every request
4. When accessToken expires (1hr), call POST /auth/refresh with the refreshToken
5. Receive a new { accessToken, refreshToken } pair
6. Old refresh token is deleted — rotation prevents reuse
```

---

## Database Schema

All primary keys are UUIDs. All timestamps are `TIMESTAMPTZ` (UTC).

```
users
  id, tenant_id, first_name, last_name, email, password, role, created_at

workflows
  id, tenant_id, name, description, created_by → users(id), created_at

workflow_instances
  id, workflow_id → workflows(id), initiated_by → users(id),
  current_state, status, created_at

workflow_actions
  id, workflow_instance_id → workflow_instances(id),
  action, from_state, to_state, performed_by → users(id), timestamp

audit_logs
  id, tenant_id, entity_type, entity_id, action, actor, timestamp

notifications
  id, tenant_id, recipient_id → users(id),
  title, message, read_status, created_at

refresh_tokens
  id, token, user_id → users(id), expires_at
```

Indexes are created on all foreign keys and tenant_id columns for query performance.

---

## Frontend Pages

| Route | Page | Description |
|---|---|---|
| `/` | Login | Email/password sign-in form |
| `/dashboard` | Dashboard | Stat cards: workflows, active instances, completed, unread notifications |
| `/workflows` | Workflows | List workflow templates, create new ones |
| `/instances` | Instances | Table of all instances with approve/reject/complete action buttons |
| `/audit` | Audit Logs | Full chronological audit event table |
| `/notifications` | Notifications | Notification center with mark-as-read |
| `/users` | Users | User list with inline role assignment (ADMIN only) |
| `/settings` | Settings | App info and state machine reference |

The frontend supports dark mode via CSS custom properties and Tailwind's `dark` class variant.

---

## Running Tests

```bash
cd backend

# Run all tests
mvn test

# Run a specific test class
mvn test -Dtest=AuthServiceTest

# Run with verbose output
mvn test -Dsurefire.useFile=false
```

Tests use:
- **JUnit 5** for test runner
- **Mockito** for mocking dependencies
- **AssertJ** for fluent assertions
- **H2 in-memory database** (PostgreSQL-compatible mode) for repository tests

Test classes:

| Class | Covers |
|---|---|
| `AuthServiceTest` | Register (success + duplicate email), Login |
| `WorkflowServiceTest` | Create, list, get by ID (not found) |
| `NotificationServiceTest` | Create, list, mark read (wrong tenant guard) |

---

## Common Workflows (Step-by-Step)

### 1. Onboard a new organization

```bash
# Register admin user for a new tenant
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "tenantId": "00000000-0000-0000-0000-000000000001",
    "firstName": "Alice",
    "lastName": "Admin",
    "email": "alice@acme.com",
    "password": "password123",
    "role": "ADMIN"
  }'
```

### 2. Create a workflow template

```bash
# Login first to get the token
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@acme.com","password":"password123"}' \
  | jq -r '.accessToken')

# Create a workflow
curl -X POST http://localhost:8080/workflows \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name": "Annual Leave Request", "description": "Standard leave approval process"}'
```

### 3. Submit an approval request (as EMPLOYEE)

```bash
# Register employee
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "tenantId": "00000000-0000-0000-0000-000000000001",
    "firstName": "Bob",
    "lastName": "Employee",
    "email": "bob@acme.com",
    "password": "password123",
    "role": "EMPLOYEE"
  }'

# Login as employee
EMP_TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"bob@acme.com","password":"password123"}' \
  | jq -r '.accessToken')

# Start an instance — automatically moves to PENDING
curl -X POST http://localhost:8080/instances/start \
  -H "Authorization: Bearer $EMP_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"workflowId": "<workflow-id-from-step-2>"}'
```

### 4. Approve through the pipeline (as MANAGER)

```bash
MGR_TOKEN="<manager-token>"
INSTANCE_ID="<instance-id>"

# PENDING → MANAGER_APPROVED
curl -X POST http://localhost:8080/instances/$INSTANCE_ID/approve \
  -H "Authorization: Bearer $MGR_TOKEN"

# MANAGER_APPROVED → HR_APPROVED
curl -X POST http://localhost:8080/instances/$INSTANCE_ID/approve \
  -H "Authorization: Bearer $MGR_TOKEN"

# HR_APPROVED → COMPLETED
curl -X POST http://localhost:8080/instances/$INSTANCE_ID/complete \
  -H "Authorization: Bearer $MGR_TOKEN"
```

### 5. Check the audit trail

```bash
curl http://localhost:8080/audit \
  -H "Authorization: Bearer $TOKEN"
```

Each approval step produces an audit entry. You will see entries like:
`CREATED → SUBMIT → MANAGER_APPROVE → HR_APPROVE → COMPLETE`

---

## Notes

- The JWT secret in `application.yml` is for development only. **Replace it in production** with a cryptographically random value.
- Flyway migrations are append-only. Never edit `V1__init_schema.sql` after the first run — add new `V2__...sql` files instead.
- The frontend `next.config.mjs` proxies `/api/*` to `http://localhost:8080` — this works for local dev. For production deployment, configure your reverse proxy (nginx, ALB, etc.) instead.
- All timestamps are stored in UTC (`TIMESTAMPTZ`). The frontend formats them using the browser's locale via `Intl.DateTimeFormat`.
