# Finance Data Processing and Access Control Backend

A production-grade RESTful API built with **Spring Boot 3**, featuring JWT authentication, role-based access control, financial record management, and dashboard analytics.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.4.4 |
| Language | Java 25 (Standard LTS/Core) |
| Security | Spring Security + JWT (jjwt 0.12.6) |
| Database | H2 (file-based — persists between restarts) |
| ORM | Spring Data JPA / Hibernate |
| Validation | Jakarta Bean Validation |
| Build | Maven |

---

## Getting Started

### Prerequisites
- **Java 25** installed (Required for latest language features)
- Maven 3.8+ on your PATH (or use the Maven wrapper: `mvnw`)

### Run the Application

```bash
# Clone / navigate to project root
cd finance-backend

# Build and run
mvn spring-boot:run

# Or if using the Maven wrapper (Windows)
.\mvnw.cmd spring-boot:run
```

> The app starts on **http://localhost:8080**

### H2 Database Console
Access the embedded database at: **http://localhost:8080/h2-console**
- JDBC URL: `jdbc:h2:file:./data/financedb`
- Username: `sa`
- Password: *(leave blank)*

---

## Developer's Perspective (Why I built this)

I wanted to build a finance tracker that wasn't just a simple Todo-list clone. Most tutorials skip the "business logic" side, so I focused on:
1. **Real-world RBAC**: Differentiating between someone who just looks at data (Viewer) and someone who analyzes trends (Analyst).
2. **Modern Java**: I chose to skip Lombok for this project to keep the dependency tree light and leverage native Java 25 Records—it's cleaner and feels more robust.
3. **Data Integrity**: Implementing soft-deletes early on because in finance, you never actually want to "lose" a record forever.

---

## Core Assumptions & Logic

1. **H2 Persistence**: I chose file-based H2 (`./data/financedb`) instead of in-memory. This means you can stop the app, come back later, and your data is still there. 
2. **Stateless Auth**: JWT was non-negotiable for scalability. No session management makes the backend much easier to maintain.
3. **Scalable Dashboard**: Instead of fetching 1000 records and calculating totals in Java, the dashboard uses SQL-level `SUM()` and `GROUP BY`, which is way faster.

---

## Future Roadmap (Planned Enhancements)
- [ ] **CSV/PDF Export**: Let users download their reports.
- [ ] **Email Alerts**: Notify admins when a large expense is logged.
- [ ] **Recurring Transactions**: Automatically log rent or subscriptions every month.
- [ ] **Frontend Integration**: Planning to build a Next.js dashboard next.

---

## Demo Credentials

The app auto-seeds 3 users and 15 financial records on first startup:

| Role | Email | Password |
|---|---|---|
| Admin | `admin@zorvyn.com` | `Admin@System32` |
| Analyst | `analyst@zorvyn.com` | `Analyze!Me` |
| Viewer | `viewer@zorvyn.com` | `Viewer123` |

---

## Role Permissions

| Endpoint | Viewer | Analyst | Admin |
|---|---|---|---|
| Login / Register | ✅ | ✅ | ✅ |
| GET /api/records | ✅ | ✅ | ✅ |
| POST/PATCH/DELETE /api/records | ❌ | ❌ | ✅ |
| GET /api/dashboard/summary | ✅ | ✅ | ✅ |
| GET /api/dashboard/recent | ✅ | ✅ | ✅ |
| GET /api/dashboard/by-category | ❌ | ✅ | ✅ |
| GET /api/dashboard/trends | ❌ | ✅ | ✅ |
| GET/PATCH /api/users/** | ❌ | ❌ | ✅ |

---

## API Reference

All protected endpoints require:
```
Authorization: Bearer <token>
```

---

### Auth

#### POST `/api/auth/login`
```json
Request:
{ "email": "admin@zorvyn.com", "password": "Admin@System32" }

Response 200:
{ "token": "eyJ...", "email": "admin@zorvyn.com", "role": "ADMIN", "name": "Aryan - Root Admin" }
```

#### POST `/api/auth/register`
```json
Request:
{ "name": "John Doe", "email": "john@example.com", "password": "Secret@123" }

Response 201:
{ "token": "eyJ...", "email": "john@example.com", "role": "VIEWER", "name": "John Doe" }
```

---

### Financial Records

#### POST `/api/records` — Admin only
```json
Request:
{
  "amount": 50000.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2026-04-01",
  "notes": "April salary"
}
```

#### GET `/api/records` — All authenticated users

Supports query parameters:
| Param | Description | Example |
|---|---|---|
| `type` | Filter by `INCOME` or `EXPENSE` | `?type=INCOME` |
| `category` | Filter by category (case-insensitive) | `?category=Salary` |
| `dateFrom` | Start date (ISO 8601) | `?dateFrom=2026-01-01` |
| `dateTo` | End date (ISO 8601) | `?dateTo=2026-03-31` |
| `search` | Full-text search on category & notes | `?search=rent` |
| `page` | Page number (0-indexed, default: 0) | `?page=1` |
| `size` | Items per page (default: 10) | `?size=5` |

#### PATCH `/api/records/{id}` — Admin only
All fields optional (partial update):
```json
{ "amount": 55000.00, "category": "Bonus" }
```

#### DELETE `/api/records/{id}` — Admin only
Soft delete — record is hidden but not permanently removed.
```json
Response 200: { "message": "Record deleted successfully" }
```

---

### Users — Admin only

#### GET `/api/users`
Returns list of all users.

#### GET `/api/users/{id}`
Returns single user by ID.

#### PATCH `/api/users/{id}/role`
```json
{ "role": "ANALYST" }
```

#### PATCH `/api/users/{id}/status`
```json
{ "status": "INACTIVE" }
```

---

### Dashboard

#### GET `/api/dashboard/summary` — All roles
```json
{
  "totalIncome": 170000.00,
  "totalExpenses": 58600.00,
  "netBalance": 111400.00
}
```

#### GET `/api/dashboard/by-category` — Analyst + Admin
```json
[
  { "category": "Freelance", "type": "INCOME", "total": 13000.00 },
  { "category": "Groceries", "type": "EXPENSE", "total": 12500.00 }
]
```

#### GET `/api/dashboard/trends` — Analyst + Admin
```json
[
  { "month": "2026-01", "type": "INCOME", "total": 60000.00 },
  { "month": "2026-01", "type": "EXPENSE", "total": 17500.00 }
]
```

#### GET `/api/dashboard/recent` — All roles
Returns the last 10 transactions sorted by date.

---

## Error Responses

All errors return a consistent JSON structure:
```json
{
  "timestamp": "2026-04-03T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "details": {
    "amount": "Amount must be greater than 0",
    "type": "Type is required (INCOME or EXPENSE)"
  }
}
```

| Status | Meaning |
|---|---|
| 400 | Validation error or bad input |
| 401 | Missing or invalid token |
| 403 | Authenticated but insufficient role |
| 404 | Resource not found |
| 409 | Conflict (e.g. email already registered) |
| 500 | Unexpected server error |

---

## Project Structure

```
src/main/java/com/zorvyn/finance/
├── config/           SecurityConfig, DataSeeder
├── controller/       AuthController, UserController, RecordController, DashboardController
├── dto/              AuthDto, UserDto, RecordDto
├── exception/        AppException, GlobalExceptionHandler
├── model/            User, FinancialRecord, Role, UserStatus, RecordType
├── repository/       UserRepository, FinancialRecordRepository
├── security/         JwtUtil, JwtAuthFilter, CustomUserDetailsService
└── service/          AuthService, UserService, RecordService, DashboardService
```

---

## Assumptions & Design Decisions

1. **H2 file-based DB**: Chosen for zero-configuration setup. Data persists across restarts. Can be swapped to PostgreSQL/MySQL by changing `application.properties` and adding the driver dependency.

2. **Soft delete**: Records are never permanently deleted. The `deletedAt` field marks deletion, and all queries filter out soft-deleted records. This preserves historical data integrity.

3. **Role VIEWER defaults on register**: Public registration always creates a VIEWER. Elevated roles must be granted by an Admin via `PATCH /api/users/{id}/role`.

4. **Stateless JWT**: No sessions or server-side token storage. Tokens expire in 24 hours (configurable via `app.jwt.expiration-ms`).

5. **Analyst vs Viewer**: Both can view records and basic summary. Analyst additionally gets category breakdowns and monthly trend analytics — reflecting a "business intelligence" tier.

6. **Partial updates via PATCH**: Record updates accept any subset of fields; only provided fields are updated.

7. **Dashboard uses server-side aggregation**: SQL-level aggregation (SUM, GROUP BY) rather than loading all records into memory — scalable by design.
