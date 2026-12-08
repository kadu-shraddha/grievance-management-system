# Citizen Grievance Management System

A role-based REST API where citizens report civic problems (potholes, water supply, street lights and so on), admins assign them to field officers, and officers work them through to resolution. Every status change is recorded, and admins get a dashboard of complaint counts.

Built with **Java 17, Spring Boot, Spring Security (JWT), Spring Data JPA and MySQL**.

## Features

- **Authentication and authorization**: stateless JWT login, BCrypt password hashing, three roles (`CITIZEN`, `OFFICER`, `ADMIN`).
- **Complaint management**: citizens submit complaints with a category, optional area, priority and address, and can view their own complaints (paginated).
- **Assignment and workflow**: admins assign complaints to officers. Officers move complaints through a validated status workflow.
- **Audit trail**: every status change is stored with the old status, new status, who changed it and when.
- **Comments**: citizens, assigned officers and admins can discuss a complaint, with per-complaint access checks.
- **Admin tools**: list all complaints with filters (status, category) and pagination, manage areas and categories.
- **Dashboard APIs**: totals by status, and complaint counts by category and by area, calculated in the database.
- **Centralized error handling**: consistent JSON errors for 400, 401, 403, 404 and 409.
- **API documentation**: interactive Swagger UI with JWT support.

## Tech stack

| Area | Technology |
|---|---|
| Language / framework | Java 17, Spring Boot 4 |
| Security | Spring Security, JWT (jjwt), BCrypt |
| Persistence | Spring Data JPA, Hibernate, MySQL 8 |
| Validation | Jakarta Bean Validation |
| API docs | springdoc-openapi (Swagger UI) |
| Testing | JUnit 5, Mockito |
| Build | Maven (wrapper included) |
| Containers | Docker, Docker Compose |
## Architecture

The code follows a layered structure. A request flows like this:

```
Client
  -> JwtAuthFilter        (reads the Bearer token, identifies the user and role)
  -> SecurityConfig rules (URL and role checks: 401 / 403)
  -> Controller           (HTTP, validation)
  -> Service              (business rules, ownership checks, transactions)
  -> Repository           (Spring Data JPA)
  -> MySQL
```

Errors thrown in any layer are converted into JSON responses by a global `@RestControllerAdvice`.

```
com.shraddha.grievance
├── config        SecurityConfig, OpenApiConfig
├── controller    REST endpoints
├── dto           request / response records
├── entity        JPA entities
├── enums         Role, Status, Priority
├── exception     custom exceptions + GlobalExceptionHandler
├── repository    Spring Data repositories
├── security      JwtUtil, JwtAuthFilter
└── service       business logic
```

## Roles and permissions

| Action | Citizen | Officer | Admin |
|---|:---:|:---:|:---:|
| Register / log in | yes | yes | yes |
| View areas and categories | yes | yes | yes |
| Create / update / delete areas and categories | no | no | yes |
| Submit a complaint | yes | yes | yes |
| View own complaints (`/my`) | yes | yes | yes |
| View all complaints, filter, paginate | no | no | yes |
| Assign a complaint to an officer | no | no | yes |
| Change complaint status | no | only complaints assigned to them | any complaint |
| View history and comments of a complaint | own complaint only | assigned complaint only | any |
| Add comments | own complaint only | assigned complaint only | any |
| Dashboard | no | no | yes |

Registration always creates a `CITIZEN`. The role cannot be chosen by the client, which prevents privilege escalation.

## Complaint lifecycle

```
OPEN ──> IN_PROGRESS ──> RESOLVED
  │            │
  └────────────┴──────> REJECTED
```

| From | Allowed next status |
|---|---|
| `OPEN` | `IN_PROGRESS`, `REJECTED` |
| `IN_PROGRESS` | `RESOLVED`, `REJECTED` |
| `RESOLVED` | none (final) |
| `REJECTED` | none (final) |

An invalid transition returns `400`. When a complaint becomes `RESOLVED`, `resolvedAt` is recorded. Updating the status and writing the history row happen in one transaction.

## Database design

```mermaid
erDiagram
    USERS ||--o{ COMPLAINTS : "submits (citizen)"
    USERS ||--o{ COMPLAINTS : "is assigned (officer)"
    CATEGORIES ||--o{ COMPLAINTS : classifies
    AREAS ||--o{ COMPLAINTS : located_in
    AREAS ||--o{ USERS : lives_in
    COMPLAINTS ||--o{ COMPLAINT_STATUS_HISTORY : tracks
    COMPLAINTS ||--o{ COMPLAINT_COMMENTS : has
    USERS ||--o{ COMPLAINT_STATUS_HISTORY : changed_by
    USERS ||--o{ COMPLAINT_COMMENTS : writes
```

Tables: `users`, `areas`, `categories`, `complaints`, `complaint_status_history`, `complaint_comments`.

## API overview

Interactive documentation is available at `http://localhost:8080/swagger-ui.html` once the app is running.

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | public | Register a new citizen |
| POST | `/api/auth/login` | public | Log in and receive a JWT |
| GET | `/api/areas`, `/api/areas/{id}` | authenticated | List / get areas |
| POST, PUT, DELETE | `/api/areas`, `/api/areas/{id}` | admin | Manage areas |
| GET | `/api/categories`, `/api/categories/{id}` | authenticated | List / get categories |
| POST, PUT, DELETE | `/api/categories`, `/api/categories/{id}` | admin | Manage categories |
| POST | `/api/complaints` | authenticated | Submit a complaint (the citizen is taken from the token) |
| GET | `/api/complaints/my` | authenticated | Own complaints, paginated, newest first |
| GET | `/api/complaints?status=&categoryId=&page=&size=` | admin | All complaints with optional filters |
| PUT | `/api/complaints/{id}/assign` | admin | Assign a complaint to an officer |
| PATCH | `/api/complaints/{id}/status` | admin, officer | Change status (validated workflow) |
| GET | `/api/complaints/{id}/history` | owner, assigned officer, admin | Status change history |
| POST, GET | `/api/complaints/{id}/comments` | owner, assigned officer, admin | Add / list comments |
| GET | `/api/dashboard/summary` | admin | Totals by status |
| GET | `/api/dashboard/by-category` | admin | Complaint count per category |
| GET | `/api/dashboard/by-area` | admin | Complaint count per area |

Pagination parameters: `page` (starts at 0) and `size` (default 10).

## Error handling

Application errors return a consistent JSON body:

```json
{
  "status": 404,
  "message": "Complaint not found with id: 99",
  "timestamp": "2026-11-18T10:15:30.123"
}
```

| Status | When |
|---|---|
| 400 | Validation failure, or an invalid action (for example an illegal status transition) |
| 401 | Wrong credentials, or a missing / invalid / expired token |
| 403 | Authenticated but not allowed (wrong role, or not your complaint) |
| 404 | Resource not found |
| 409 | Duplicate resource (email already registered) |

## Getting started

### Prerequisites

- JDK 17
- MySQL 8
- Maven (or the included Maven wrapper)

### 1. Create the database

```sql
CREATE DATABASE grievance_db;
```

### 2. Configure

The app reads secrets from environment variables, so no password is stored in the repository. The relevant settings in `src/main/resources/application.yaml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/grievance_db
    username: root
    password: ${DB_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: update
jwt:
  secret: ${JWT_SECRET}
  expiration: 86400000   # 24 hours, in milliseconds
```

Set the two variables before running. `JWT_SECRET` must be at least 32 characters.

Windows (PowerShell):

```powershell
$env:DB_PASSWORD="your-mysql-password"
$env:JWT_SECRET="a-long-random-secret-of-at-least-32-characters"
```

Linux / macOS:

```bash
export DB_PASSWORD="your-mysql-password"
export JWT_SECRET="a-long-random-secret-of-at-least-32-characters"
```

If your MySQL user is not `root`, change `username` in `application.yaml`.

### 3. Run

```bash
./mvnw spring-boot:run
```

On Windows: `mvnw.cmd spring-boot:run`. The tables are created automatically on first start.

Open Swagger UI at `http://localhost:8080/swagger-ui.html`.

### 4. Create an admin and an officer

Registration always creates a citizen. To get an admin and an officer, register two users through the API and then promote them in MySQL:

```sql
SELECT id, email, role FROM users;
UPDATE users SET role = 'ADMIN'   WHERE id = 1;
UPDATE users SET role = 'OFFICER' WHERE id = 2;
```

Log in again afterwards. The role is stored inside the JWT, so an old token keeps the old role.

### 5. Try the full flow

1. `POST /api/auth/register` and `POST /api/auth/login` as a citizen, then copy the token.
2. As admin: `POST /api/categories` (for example `{"name": "Road", "department": "Public Works"}`).
3. As citizen: `POST /api/complaints` with the category id.
4. As admin: `PUT /api/complaints/{id}/assign` with the officer's user id.
5. As officer: `PATCH /api/complaints/{id}/status` with `{"status": "IN_PROGRESS"}`, then `RESOLVED`.
6. `GET /api/complaints/{id}/history` to see the audit trail.
7. As admin: `GET /api/dashboard/summary`.

In Swagger UI, click **Authorize** and paste the token (without the `Bearer ` prefix).

### Run with Docker

This starts the app and a MySQL container together, so Java and MySQL do not need to be installed.

1. Copy `.env.example` to `.env` and set your own values (`JWT_SECRET` must be at least 32 characters):

```
DB_PASSWORD=your-password
JWT_SECRET=a-long-random-secret-of-at-least-32-characters
```

2. Build and start:

```bash
docker compose up --build
```

3. Open Swagger UI at `http://localhost:8080/swagger-ui.html`.

The Docker database starts empty. Register a user through the API, then promote it to admin:

```bash
docker exec -it grievance-db mysql -uroot -p grievance_db
```

```sql
UPDATE users SET role = 'ADMIN' WHERE id = 1;
```

MySQL is also exposed on host port `3307` for tools like MySQL Workbench. Stop with `docker compose down` (add `-v` to delete the data).

## Running the tests

```bash
./mvnw -Dtest=AuthServiceTest test
```

The unit tests use JUnit 5 and Mockito to check that:

- registration stores a hashed password and always creates a `CITIZEN`
- a duplicate email is rejected and nothing is saved
- login returns a token for valid credentials
- a wrong password or unknown email throws `InvalidCredentialsException` and no token is issued

## Design decisions

- **Stateless JWT**: the server keeps no session. The token carries the email and role and is signed with a secret.
- **BCrypt**: passwords are hashed with a per-password salt, never stored in plain text, and checked with `matches`.
- **DTOs everywhere**: entities are never returned directly, so password hashes and internal fields stay private.
- **Identity from the token**: the citizen of a complaint comes from the JWT, never from the request body.
- **Two layers of access control**: `SecurityConfig` handles URL and role rules, and the service layer handles ownership rules (for example an officer can only touch complaints assigned to them).
- **One generic login error**: a wrong email and a wrong password return the same message, so attackers cannot discover which emails are registered.
- **Database-side aggregation**: dashboard counts use `GROUP BY` queries instead of loading all complaints into memory.
- **Transactions**: a status change and its history record succeed or fail together.

## Known limitations and next steps

- Admin and officer accounts are created with SQL. An admin-only endpoint to create officers is the natural next step.
- Unit tests currently cover the authentication service. Tests for the complaint workflow and integration tests are planned.
- `ddl-auto: update` is convenient for development. A migration tool such as Flyway should be used for production.
- Complaint lists can trigger extra queries from lazy loading; fetch joins or entity graphs would optimize them.
- Category names are not yet unique, and the access check is duplicated in the history and comments services.
- Email notifications and cloud deployment are not done yet.
## Author

**Shraddha**, Java backend developer.

- GitHub: https://github.com/kadu-shraddha
- LinkedIn: https://www.linkedin.com/in/Shraddha-kadu